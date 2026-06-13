# ADR-0006: Re-opt-in out of scope

## Status
Accepted

## Decision
Re-opt-in (removing a number from the opt-out registry) is not implemented.

## Context
The original requirements only specify `POST /optout/{phoneNumber}` to register a number as opted out. No mechanism to reverse this was requested.

`OptOutResult` has been designed with two values — `OPTED_OUT` and `ALREADY_OPTED_OUT` — leaving room to add `RE_OPTED_IN` in future without breaking existing logic.

## Consequences

- Once a number is opted out it stays opted out for the lifetime of the process.
- Adding re-opt-in in future requires a new endpoint, a `removeOptedNumber()` method on `OptOutRegistry`, and a new `RE_OPTED_IN` value on `OptOutResult` — all low-risk, isolated changes.
