# sms-router — CONTEXT.md

## Purpose

Accepts outbound SMS requests over HTTP, routes them to the correct carrier based on the destination phone number prefix, enforces opt-out rules, and tracks message status. All state is held in memory — no external database.

## Glossary

| Term | Definition |
|------|------------|
| Message | A single outbound SMS request: destination number, content, format, status, carrier, and timestamp |
| MessageStatus | Lifecycle state of a message: `SENT`, `BLOCKED`, `PENDING` (reserved), `DELIVERED` (reserved) |
| Carrier | The downstream network operator a message is routed to: Telstra, Optus, Spark, or Global |
| Carrier Router | The component that maps a destination phone number prefix to a carrier name |
| Opt-out Registry | The in-memory store of phone numbers that have opted out of receiving messages |
| Message Store | The in-memory store of all Message records, keyed by message ID |
| Message Service | The orchestrator: checks opt-out status, selects a carrier, persists the message, and returns the result |
| SENT | Status assigned when a message is accepted and a carrier is selected |
| BLOCKED | Status assigned when the destination number is in the Opt-out Registry; message is persisted but not delivered |
| AU number | A phone number starting with `+61` (Australia); routed to Telstra and Optus in alternation |
| NZ number | A phone number starting with `+64` (New Zealand); routed to Spark |
| Global | The fallback carrier for any number that is not AU or NZ |
| E.164 | The international phone number format used throughout: `+` followed by 7–15 digits |
| Phone normalisation | The automatic prepending of `+` to any inbound phone number that omits it; applied at all API entry points before validation and storage |

## Boundaries

### Owns
- Accepting and validating inbound send requests (`POST /messages`)
- Routing logic: prefix → carrier, including AU alternation
- Opt-out registration and enforcement (`POST /optout/{phoneNumber}`)
- Message status tracking and lookup (`GET /messages/{id}`)
- In-memory storage of messages and opt-out registrations

### Does NOT own
- Actual delivery to carrier networks (no outbound HTTP calls)
- Persistent storage — all state is lost on restart
- Authentication or authorisation
- Delivery confirmation or carrier callbacks
- Opt-out removal / re-opt-in
