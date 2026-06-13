---
Status: done
---

# 02 — Carrier Router

Route a destination phone number to a carrier name.

## Routing rules

| Prefix | Carrier        | Notes                              |
|--------|----------------|------------------------------------|
| +61    | Telstra / Optus | Alternate on every call (0-indexed: even → Telstra, odd → Optus) |
| +64    | Spark          |                                    |
| other  | Global         |                                    |

## Interface

```
String route(String phoneNumber)
```

## Implementation notes

- Use `PhoneRegion.detect(phoneNumber)` to identify the region — do not duplicate prefix checks here.
- Use an `AtomicInteger` counter for AU alternation — thread-safe, no locking required.
- The counter increments on every AU call, regardless of which other numbers are sent.
- Register as a Spring `@Service`.

## Acceptance criteria

- First AU call → "Telstra", second → "Optus", third → "Telstra".
- Any +64 number → "Spark".
- Any other prefix (e.g. +1, +44) → "Global".
- Counter is not reset between calls within the same process.

## Comments
