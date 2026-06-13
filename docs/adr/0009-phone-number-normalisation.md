# ADR-0009: Phone number normalisation at all API entry points

## Status
Accepted

## Decision
A shared `PhoneNumberValidator.normalise()` static method prepends `+` to any phone number that omits it. It is called at every API entry point — the `SendMessageRequest` DTO setter and the `OptOutController` path variable handler — before validation and storage.

## Context
E.164 requires a leading `+`, but callers sometimes omit it. Without normalisation, `61491570156` and `+61491570156` would be treated as different numbers, breaking opt-out enforcement (a number opted out as `+61491570156` would not block a message to `61491570156`).

## Why a shared static method rather than per-callsite logic
Duplicating the normalisation inline at each entry point risks the two copies drifting apart. A single canonical method ensures consistent behaviour regardless of which entry point is used. Placing it on `PhoneNumberValidator` keeps it adjacent to the validation logic it supports.

## Why at the entry point rather than inside storage
Normalising on write to `OptOutRegistry` or `MessageStorage` would hide the behaviour from callers and make it harder to reason about what value is actually stored. Entry-point normalisation means the value is canonical by the time it reaches any downstream component.

## Consequences
- `61491570156` and `+61491570156` are treated identically across both endpoints.
- The normalisation rule lives in one place; adding a new entry point requires one method call.
- The stored canonical form is always E.164 with `+`.
