---
Status: done
---

# 03 — Opt-out Registry

Track phone numbers that have opted out of receiving messages.

## Interface

```
OptOutResult addOptedNumber(String phoneNumber)
boolean isOptedOut(String phoneNumber)
```

## OptOutResult enum (dto/)

```
OPTED_OUT         — number successfully registered as opted out
ALREADY_OPTED_OUT — number was already in the registry
```

Re-opt-in is out of scope — see ADR-0006.

## Implementation notes

- Back with `ConcurrentHashMap.newKeySet()` — thread-safe, no external state.
- `Set.add()` returns `true` if added, `false` if already present — use this to determine the result.
- Store numbers exactly as provided (E.164 format). No normalisation needed.
- Register as a Spring `@Service` in the `storage/` package.

## Acceptance criteria

- `isOptedOut` returns `false` for a number that has not been registered.
- `isOptedOut` returns `true` after `addOptedNumber` is called for that number.
- Calling `addOptedNumber` twice for the same number returns `ALREADY_OPTED_OUT` and does not throw.
- State persists for the lifetime of the Spring context (singleton scope).

## Comments
