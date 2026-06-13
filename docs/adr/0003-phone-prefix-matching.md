# ADR-0003: Phone number prefix matching strategy

## Status
Accepted

## Decision
`PhoneRegion.detect()` matches phone number prefixes using `String.startsWith()` sorted by prefix length descending (longest first).

## Context
When routing or validating a phone number, the service needs to identify which region it belongs to by its country code prefix. A naive loop over enum values in declaration order risks matching a shorter prefix before a longer one if two country codes overlap (e.g. +6 matching before +61).

## Why longest-first is the standard
ITU-T E.164 guarantees that no assigned country code is a prefix of another — so overlap is architecturally eliminated in the current numbering plan. However, sorting by prefix length descending is the industry defensive standard for phone number prefix matching. It ensures correctness regardless of enum declaration order and remains safe if country codes are added in future.

## Why not regex for prefix detection
`String.startsWith()` is simpler, faster, and unambiguous for prefix matching. Regex is reserved for full format validation in `PhoneRegion.matches()`, keeping the two concerns separate.

## Consequences
- Adding a new region is a single new enum value — the sort handles ordering automatically.
- No reliance on enum declaration order for correctness.
- Slightly more complex than a plain loop, but the intent is self-documenting.
