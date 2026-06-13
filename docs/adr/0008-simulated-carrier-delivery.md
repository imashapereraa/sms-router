# ADR-0008: Simulated carrier delivery confirmation

## Status
Accepted

## Decision
The `DELIVERED` status is set synchronously within the send flow immediately after `SENT`, simulating a carrier delivery confirmation.

## Context
The requirements specify the full message lifecycle: `PENDING → SENT → DELIVERED/BLOCKED`. In a real SMS routing service, `DELIVERED` would be set asynchronously via a carrier webhook callback after the carrier confirms delivery. This service makes no real carrier API calls, so there is no webhook to receive.

## Why simulate it
Leaving `DELIVERED` unset would not satisfy the lifecycle requirement. Simulating it synchronously demonstrates understanding of the full state machine without requiring a real carrier integration or webhook infrastructure.

## What production would look like
- Service calls carrier API → carrier returns acceptance → status set to `SENT`
- Carrier sends webhook callback on delivery → status updated to `DELIVERED`
- A separate webhook endpoint would handle the callback and update `MessageStorage`

## Consequences

- The full `PENDING → SENT → DELIVERED` or `PENDING → BLOCKED` lifecycle is demonstrated.
- `DELIVERED` is set immediately after `SENT` in the same request — there is no real async delay.
- This is clearly a simulation and should be documented in the README as an assumption.
