---
Status: done
---

# 07 — REST layer: controllers and error handler

Thin HTTP layer. No business logic — delegate everything to MessageService or OptOutRegistry.

## Endpoints

### POST /messages
- Accept `@Valid @RequestBody SendMessageRequest`.
- Call `MessageService.send(request)`.
- Return HTTP 200 with `SendMessageResponse { id, status }`.

### GET /messages/{id}
- Call `MessageService.getById(id)`.
- Return HTTP 200 with `MessageStatus` only — satisfies "Get Message Status" requirement.
- If `MessageNotFoundException` is thrown, the error handler returns 404.

### POST /optout/{phoneNumber}
- Call `OptOutRegistry.addOptedNumber(phoneNumber)`.
- Return HTTP 200 with `OptOutResult` in the response body — either `OPTED_OUT` or `ALREADY_OPTED_OUT`.
- Note: path parameter may arrive URL-encoded (`%2B` for `+`). Spring decodes path variables automatically — verify this works end-to-end.

## Error handler (`@ControllerAdvice`)

| Exception                         | HTTP status | Response body                          |
|-----------------------------------|-------------|----------------------------------------|
| `MethodArgumentNotValidException` | 400         | `{ "errors": { "<field>": "<msg>" } }` |
| `MessageNotFoundException`        | 404         | `{ "error": "Message not found" }`     |

## Acceptance criteria

- `POST /messages` with valid body → 200, body is `{ "id": "...", "status": "SENT" }`.
- `GET /messages/{id}` → 200, body is the `MessageStatus` value e.g. `"DELIVERED"`.
- `GET /messages/unknown` → 404.
- `POST /optout/+61491570156` → 200, body is `"OPTED_OUT"` or `"ALREADY_OPTED_OUT"`.
- `POST /messages` with missing `content` → 400, error mentions the field.

## Comments
