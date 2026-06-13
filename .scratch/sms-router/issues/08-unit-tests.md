---
Status: done
---

# 08 — Unit tests

Pure unit tests with no Spring context. Fast, no I/O.

## Carrier Router tests

- AU first call → "Telstra".
- AU second call → "Optus".
- AU third call → "Telstra" (wraps around).
- +64 number → "Spark".
- +1 (US) → "Global".
- +44 (UK) → "Global".

## Opt-out Registry tests

- Number not registered → `isOptedOut` returns `false`.
- After `register` → `isOptedOut` returns `true`.
- `register` same number twice → no exception thrown.
- Different number is not affected by another number's registration.

## Message Service tests

Use Mockito (or manual stubs) to isolate MessageService from its dependencies.

- Send to non-opted-out number: returned message has `status = SENT` and non-null `carrier`.
- Send to opted-out number: returned message has `status = BLOCKED` and `carrier = null`.
- Blocked message: after send, `getById` returns that message with `status = BLOCKED`.
- `getById` unknown ID → `MessageNotFoundException` (or equivalent) is thrown.
- Sent message is persisted: `MessageStore.save` is called exactly once per send.

## Notes

- Test only observable outputs — do not assert on internal counter values or map sizes.
- Use JUnit 5 (`@Test`, `@BeforeEach`).

## Acceptance criteria

- All tests pass with `./mvnw test`.
- No Spring context is loaded for these tests (they run in milliseconds).

## Comments
