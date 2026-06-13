# ADR-0004: AU carrier alternation strategy

## Status
Accepted

## Decision
AU numbers alternate between Telstra and Optus using `AtomicInteger.getAndUpdate(n -> (n + 1) % 2)`.

## Options considered

**AtomicBoolean toggle**
Rejected — `getAndSet(!sendToTelstra.get())` reads and sets in two separate operations, introducing a subtle race condition under concurrent calls.

**Consistent hashing on phone number**
Rejected — `Math.abs(phoneNumber.hashCode()) % 2` distributes across carriers but does not alternate. The same number always hits the same carrier, which does not satisfy the "alternate" requirement.

**AtomicInteger with getAndUpdate()**
Chosen — `getAndUpdate(n -> (n + 1) % 2)` atomically cycles the counter between 0 and 1, guaranteeing strict alternation with no race condition. Because the counter is capped at 1 by the modulo, it never increments beyond 1 and overflow is impossible regardless of call volume.

## Scalability tradeoff

The counter is in-memory and per-instance. In a multi-server deployment each instance maintains its own counter, so strict alternation is only guaranteed within a single instance. At scale the correct solution would be one of:
- Round-robin at the load balancer level
- Shared counter in Redis across all instances

This is acceptable for the current scope and should be documented in the README as an assumption.

## Consequences

- Strict Telstra → Optus → Telstra alternation within a single process.
- Counter resets on service restart.
- Does not scale across multiple instances without a shared state solution.
