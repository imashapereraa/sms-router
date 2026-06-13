# SMS Router

A Spring Boot REST service that handles outbound SMS routing, opt-out management, and message status tracking.

---

## Setup

### Prerequisites
- Java 21
- Maven (or use the included `./mvnw` wrapper)

### Run the app
```bash
./mvnw spring-boot:run
```

### Run the tests
```bash
./mvnw test
```

The service starts on `http://localhost:8080`.

---

## API

### Send a message
```bash
curl -X POST http://localhost:8080/messages \
  -H "Content-Type: application/json" \
  -d '{"destination_number": "+61491570156", "content": "Hello world", "format": "SMS"}'
```

Response `200 OK`:
```json
{ "id": "f47ac10b-58cc-4372-a567-0e02b2c3d479", "status": "DELIVERED" }
```

---

### Get message status
```bash
curl http://localhost:8080/messages/f47ac10b-58cc-4372-a567-0e02b2c3d479
```

Response `200 OK`:
```
"DELIVERED"
```

Response `404 Not Found` if the ID does not exist.

---

### Register an opt-out
```bash
curl -X POST "http://localhost:8080/optout/%2B61491570156"
```

Note: `+` must be URL-encoded as `%2B` in the path.

Response `200 OK`:
```
"OPTED_OUT"
```

or if already registered:
```
"ALREADY_OPTED_OUT"
```

---

## Routing rules

| Region | Prefix | Carrier           |
|--------|--------|-------------------|
| AU     | +61    | Telstra or Optus (alternating) |
| NZ     | +64    | Spark             |
| Other  | any    | Global            |

---

## Message lifecycle

```
PENDING → SENT → DELIVERED
PENDING → BLOCKED (opted-out number)
```

---

## Assumptions

### Phone number validation
- AU numbers: `+61` followed by exactly 9 digits (e.g. `+61491570156`)
- NZ numbers: `+64` followed by 8–9 digits (e.g. `+6421234567`)
- All other numbers: standard E.164 format (`+` followed by 7–15 digits)
- A missing `+` prefix is normalised automatically — `61491570156` becomes `+61491570156`
- Phone validation uses regex rather than libphonenumber for simplicity. Production use should use libphonenumber for full accuracy.

### Carrier alternation (AU)
- AU numbers alternate between Telstra and Optus per request using an in-memory atomic counter.
- The counter is per-instance and resets on restart. In a multi-server deployment, strict alternation across instances would require a shared counter (e.g. Redis) or load balancer round-robin.

### Storage
- All messages and opt-out registrations are stored in memory using `ConcurrentHashMap`.
- All data is lost on restart — no database is used.
- Memory grows unbounded with message volume; production would require a database with appropriate eviction.

### Opt-out
- Once a number is opted out it stays opted out for the lifetime of the process.
- Re-opt-in is not implemented — no mechanism exists to reverse an opt-out.

### Message delivery
- This service handles routing and opt-out only — no real carrier API calls are made.
- `DELIVERED` is set immediately after `SENT` to simulate carrier confirmation.
- In production, `DELIVERED` would be set via a carrier webhook callback after the carrier confirms delivery.
- `PENDING` is the initial state when a message is first accepted.

### Code style
- Lombok is intentionally not used — getters and constructors are written by hand for readability.
- `Message` is implemented as an immutable class rather than a Java record for familiarity; records would be the preferred choice in production.

---

## Architecture decisions

Full architectural decisions are documented in [`docs/adr/`](docs/adr/).

| ADR | Decision |
|-----|----------|
| [0001](docs/adr/0001-message-immutable-class-over-record.md) | Immutable class over Java record |
| [0002](docs/adr/0002-no-lombok.md) | No Lombok |
| [0003](docs/adr/0003-phone-prefix-matching.md) | Phone prefix matching strategy |
| [0004](docs/adr/0004-au-carrier-alternation.md) | AU carrier alternation |
| [0005](docs/adr/0005-in-memory-storage-concurrenthashmap.md) | ConcurrentHashMap for storage |
| [0006](docs/adr/0006-reopt-in-out-of-scope.md) | Re-opt-in out of scope |
| [0007](docs/adr/0007-reserved-message-statuses.md) | Reserved message statuses |
| [0008](docs/adr/0008-simulated-carrier-delivery.md) | Simulated carrier delivery |
| [0009](docs/adr/0009-phone-number-normalisation.md) | Phone number normalisation at all API entry points |
