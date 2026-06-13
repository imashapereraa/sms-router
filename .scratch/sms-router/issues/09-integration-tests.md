---
Status: done
---

# 09 — Integration tests (live embedded server)

Full-stack tests using `@SpringBootTest(webEnvironment = RANDOM_PORT)` and `TestRestTemplate`. These hit real HTTP, real Spring MVC, real service logic.

## Test scenarios

### Send flow
- POST valid AU number → 200, body has `id` and `status: SENT`.
- POST valid NZ number → 200, `status: SENT`.
- POST a number not starting with +61 or +64 → 200, `status: SENT`, carrier is "Global".

### Opt-out flow
- POST `/optout/{number}` → 204.
- POST `/messages` to that same number → 200, `status: BLOCKED`.
- GET `/messages/{id}` of the blocked message → 200, `status: BLOCKED`, `carrier` is absent/null.

### Status lookup
- GET `/messages/{id}` after a normal send → 200, full record matches sent data (`destination_number`, `content`, `format`, `carrier`, `created_at`).
- GET `/messages/does-not-exist` → 404.

### Carrier alternation
- POST two messages to AU numbers → first response carrier is "Telstra", second is "Optus".
- POST a message to a NZ number → carrier is "Spark".

### Validation
- POST with missing `content` → 400.
- POST with missing `destination_number` → 400.
- POST with `destination_number: "0491570156"` (no leading +) → 400.
- POST with `destination_number: "+61abc"` → 400.

## Notes

- Each test class or test that depends on carrier alternation state should be aware the counter is shared across the Spring context. Consider resetting state or ordering tests carefully, or use a fresh context per test class.
- `TestRestTemplate` is injected via `@Autowired` when using `@SpringBootTest(webEnvironment = RANDOM_PORT)`.

## Acceptance criteria

- All scenarios above pass with `./mvnw test`.
- No mocked HTTP — real embedded Tomcat handles every request.

## Comments
