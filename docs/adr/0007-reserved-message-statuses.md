# ADR-0007: Reserved message statuses — PENDING and DELIVERED

## Status
Accepted

## Decision
`MessageStatus` includes `PENDING` and `DELIVERED` but neither is set by this service in its current implementation.

## Context

**PENDING**
Reserved for a future async send model where a message is accepted and queued before being dispatched to a carrier. In the current synchronous flow a message is either routed immediately (`SENT`) or blocked (`BLOCKED`) — there is no queuing step where `PENDING` would apply.

**DELIVERED**
Reserved for future carrier callbacks. A real carrier integration would send a delivery receipt back to the service, at which point the status would transition from `SENT` to `DELIVERED`. This service makes no outbound carrier calls, so `DELIVERED` is never reached.

## Why include them now

Defining them upfront documents the intended lifecycle and makes the enum self-explanatory. Leaving them out would require a schema change later and could break existing clients that depend on the enum contract.

## Consequences

- `PENDING` and `DELIVERED` exist in the enum but are never assigned in the current codebase.
- Any switch statement on `MessageStatus` must handle all four values — the compiler will warn if a case is missing.
- Future developers extending this service have a clear signal of where these statuses fit in the lifecycle.
