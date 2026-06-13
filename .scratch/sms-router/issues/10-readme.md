---
Status: done
---

# 10 — README

Write a README covering setup, API usage, and assumptions.

## Sections to include

### Setup & run
- Prerequisites (Java 21, Maven or `./mvnw`)
- How to start: `./mvnw spring-boot:run`
- How to run tests: `./mvnw test`
- Default port: 8080

### API reference

For each endpoint include: method, path, request body (if any), response codes, and a `curl` example.

**POST /messages**
```bash
curl -X POST http://localhost:8080/messages \
  -H "Content-Type: application/json" \
  -d '{"destination_number": "+61491570156", "content": "Hello world", "format": "SMS"}'
```

**GET /messages/{id}**
```bash
curl http://localhost:8080/messages/<id>
```

**POST /optout/{phoneNumber}**
```bash
curl -X POST "http://localhost:8080/optout/%2B61491570156"
```

### Assumptions

Document any decisions made that were not explicitly specified:
- Phone number validation rules (E.164, AU/NZ digit counts)
- AU carrier alternation resets on restart
- Blocked messages are persisted and retrievable by ID
- `+` in opt-out URL path should be encoded as `%2B` in curl (Spring decodes it)
- `PENDING` and `DELIVERED` statuses exist in the enum but are not set by this service
- In-memory storage: all data is lost on restart

## Acceptance criteria

- README exists at repo root.
- All three curl examples work against a running local instance.
- Assumptions section is present.

## Comments
