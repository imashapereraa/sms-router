# ADR-0001: Use immutable class for Message instead of a Java record

## Status
Accepted

## Decision
`Message` is implemented as a plain immutable class (final fields, constructor, hand-written getters) rather than a Java record.

## Why a record would be preferred
Java records (introduced in Java 16) are the idiomatic choice for immutable data carriers:
- The constructor, getters, `equals`, `hashCode`, and `toString` are generated automatically — no boilerplate.
- The immutability contract is enforced by the language, not by discipline.
- They signal intent clearly: this type is pure data, not behaviour.
- Less code means less surface area for bugs.

## Why we chose an immutable class instead
Familiarity. Records are a newer language feature and the author has not yet had time to read into them. Using a plain class keeps the code in territory that is fully understood right now.

## Consequences
- More boilerplate to maintain (constructor, getters).
- Immutability is enforced by convention (final fields) rather than the compiler.
- This decision should be revisited and the class migrated to a record once the author is comfortable with the feature — the change is mechanical and low risk.
