# ADR-0005: In-memory storage using ConcurrentHashMap

## Status
Accepted

## Decision
All in-memory storage (message store and opt-out registry) uses `ConcurrentHashMap`.

## Options considered

**HashMap**
Rejected — not thread-safe. Concurrent reads and writes from multiple HTTP requests can corrupt the map without any error, leading to silent data loss or incorrect state.

**Collections.synchronizedMap()**
Rejected — thread-safe but locks the entire map on every operation. Under concurrent load this becomes a bottleneck as all threads queue up waiting for the lock.

**Caffeine / Guava Cache**
Rejected for this scope — these add eviction policies, size limits, and expiry which are useful in production but unnecessary overhead for an in-memory assessment project with no persistence requirements.

**ConcurrentHashMap**
Chosen — thread-safe without locking the entire map. Uses segment-level locking internally, allowing concurrent reads and non-conflicting writes to happen simultaneously. No extra dependencies required.

## Consequences

- Thread-safe reads and writes with no manual synchronisation needed.
- `null` keys and `null` values are not permitted — message IDs and message objects must always be non-null before storing. This is guaranteed by the service layer.
- All data is lost on restart — acceptable for this project, would need replacing with a database in production.
- No eviction or size limits — memory grows unbounded with message volume. Acceptable for this scope.
