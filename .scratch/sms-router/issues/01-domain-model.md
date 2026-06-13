---
Status: done
---

# 01 — Domain model: Message, MessageStatus, request/response DTOs

Define the core data types used across all layers.

## Types to create

**`MessageStatus` enum**
Values: `PENDING`, `SENT`, `DELIVERED`, `BLOCKED`

**`MessageFormat` enum**
Values: `SMS`

**`PhoneRegion` enum**
Values: `AU`, `NZ`, `OTHER`
Each value holds a country code string and a compiled regex pattern.
Exposes `matches(String number)` and static `detectRegion(String number)` methods.
Used by both `PhoneNumberValidator` and `CarrierRoutingService` — single source of truth for region rules.

**`Message` (immutable class)**
Fields:
- `id` — UUID, generated server-side
- `destinationNumber` — E.164 phone number
- `content` — message body
- `format` — MessageFormat
- `status` — MessageStatus (mutable — only field without `final`)
- `carrier` — carrier name, nullable (null when BLOCKED)
- `createdAt` — LocalDateTime, generated server-side

**`SendMessageRequest` (request DTO)**
Fields (Java camelCase — use `@JsonProperty` to accept snake_case from the API):
- `destinationNumber` / JSON: `destination_number` — `@NotBlank`, `@ValidPhoneNumber` (see issue 05)
- `content` — `@NotBlank`
- `format` — `@NotNull`, type `MessageFormat`
Has setters for Jackson deserialisation.

**`SendMessageResponse` (response DTO)**
Fields (POST /messages response only):
- `id` — UUID
- `status` — MessageStatus
Constructed via constructor, getters only — no setters needed as Jackson only serialises it out.
Full message details (carrier, createdAt etc.) are returned by GET /messages/{id} directly from Message.

## Notes

- Use `@JsonProperty` on `SendMessageRequest.destinationNumber` to map `destination_number` from JSON.
- `Message` is an immutable class with final fields (see ADR-0001 for why a record was not used).

## Acceptance criteria

- All types compile cleanly.
- Jackson serialises `SendMessageResponse` to `{ "id": "...", "status": "..." }`.
- Jackson deserialises `{ "destination_number": "...", "content": "...", "format": "..." }` into `SendMessageRequest`.

## Comments
