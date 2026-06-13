# ADR-0002: Hand-written getters and constructors instead of Lombok

## Status
Accepted

## Decision
Lombok is not used in this project. Getters and constructors are written by hand (or IDE-generated).

## Why Lombok is the industry standard
Lombok is widely adopted in Java Spring Boot projects:
- `@Getter`, `@Setter`, `@AllArgsConstructor`, `@Builder` eliminate boilerplate that adds no value.
- Less code to read and maintain.
- `@Builder` is particularly useful for constructing objects with many fields cleanly.
- Most professional Spring Boot codebases you encounter in industry will be using it.

## Why we chose not to use it here
Explicitness for showcase purposes. Writing the constructor and getters by hand makes the code easier to follow for someone reading it without Lombok knowledge — every field and accessor is visible in the file with no annotation magic.

## Consequences
- More boilerplate in model classes.
- No `@Builder` — objects must be constructed via constructor directly.
- This decision should be revisited in a production codebase. Lombok is a safe, well-supported dependency and the right default choice for any real Spring Boot project.
