---
Status: done
---

# 05 — Phone number validation

Reject malformed phone numbers at the request boundary using Bean Validation.

## Rules

| Region | Prefix | Pattern                             | Example          |
|--------|--------|-------------------------------------|------------------|
| AU     | +61    | exactly 9 digits after prefix       | `+61491570156`   |
| NZ     | +64    | 8–9 digits after prefix             | `+6421234567`    |
| OTHER  | any    | E.164: `+` followed by 7–15 digits  | `+12025550123`   |

## Structure

Two files in `validation/`:
- `ValidPhoneNumber.java` — custom annotation, applied on the DTO field
- `PhoneNumberValidator.java` — implements `ConstraintValidator`, delegates to `PhoneRegion`

One file in `model/`:
- `PhoneRegion.java` — enum with `AU`, `NZ`, `OTHER`. Each value holds its prefix and compiled regex pattern. Exposes `matches(String)` and static `detect(String)`. Adding a new region is a single new enum value here — no changes needed in the validator or DTO.

## Implementation notes

- `PhoneNumberValidator.isValid()` calls `PhoneRegion.detectRegion(value)` then `region.matches(value)`.
- `CarrierRoutingService` also uses `PhoneRegion.detect()` for routing — no duplicated prefix logic.
- Regex approach chosen over libphonenumber for simplicity; document this assumption in the README.

## Acceptance criteria

- `+61491570156` passes validation.
- `+6421234567` passes validation.
- `0491570156` (missing +) → 400.
- `+` alone → 400.
- `+61abc` → 400.
- Empty/blank destination_number → 400 (covered by `@NotBlank`).

## Comments
