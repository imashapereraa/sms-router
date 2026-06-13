---
Status: done
---

# 04 — Message Storage

In-memory persistence for Message records.

## Interface

```
void save(Message message)
Optional<Message> findById(String id)
```

## Implementation notes

- Back with `ConcurrentHashMap<String, Message>` — thread-safe, no external state.
- `save` uses the message's own `id` as the map key.
- Register as a Spring `@Service` (singleton) in the `storage/` package.

## Acceptance criteria

- `findById` returns `Optional.empty()` for an unknown ID.
- `findById` returns the saved message after `save` is called.
- Saving a second message does not overwrite the first.

## Comments
