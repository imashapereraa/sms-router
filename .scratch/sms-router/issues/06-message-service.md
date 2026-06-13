---
Status: done
---

# 06 — Message Service

Orchestrates the full send flow and message lookup.

## Interface

```
Message send(SendMessageRequest request)
Message getById(String id)   // throws if not found
```

## Send flow

1. Construct `Message` with `status = PENDING` — message exists in storage immediately.
2. Call `MessageStore.save(message)`.
3. Check `OptOutRegistry.isOptedOut(destinationNumber)`.
4. If opted out: call `message.setStatus(BLOCKED)`, `carrier = null`.
5. If not opted out: call `CarrierRouter.route(destinationNumber)` → `message.setStatus(SENT)`, assign carrier.
6. Call `MessageStore.save(message)` again to persist the updated status.
7. Return the message.

Note: `DELIVERED` requires a carrier callback and is out of scope — see ADR-0007.

## `getById` flow

1. Call `MessageStore.findById(id)`.
2. If present, return it.
3. If absent, throw a `MessageNotFoundException` (or equivalent) that the error handler maps to 404.

## Implementation notes

- Register as a Spring `@Service`.
- Inject `OptOutRegistry`, `CarrierRouter`, and `MessageStore` via constructor injection.
- Blocked messages must be persisted (step 5 always runs) so they are retrievable by ID.

## Acceptance criteria

- Send to a non-opted-out number → returned message has `status = SENT` and a non-null carrier.
- Send to an opted-out number → returned message has `status = BLOCKED` and `carrier = null`.
- After a blocked send, `getById` with the returned ID finds the message.
- `getById` with an unknown ID throws (resulting in 404 from the controller layer).

## Comments
