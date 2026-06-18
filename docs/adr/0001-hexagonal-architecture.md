# 1. Hexagonal architecture (ports and adapters)

Date: 2026-06-12

## Status

Accepted

## Context

The application has to talk to the outside world in several ways that will change
over its lifetime: bank data may arrive as a CSV export today and via an Open
Banking API tomorrow; the ledger is in memory now but will become a database;
the UI is HTTP today and could be a CLI or a mobile backend later. If those
concerns leak into the financial calculations — the part with the real business
value — every external change risks breaking the maths, and the maths becomes
hard to test without spinning up infrastructure.

## Decision

Structure the backend as a hexagon (ports and adapters):

- **Domain** (`domain/`) — pure calculation: `Money`, `Transaction`, and the four
  report calculators. No I/O, no framework types, no knowledge of how data
  arrives or leaves.
- **Application** (`application/`) — the `FinanceTracker` facade orchestrating use
  cases, depending only on **driven ports**: `BankConnector` (where data comes
  from) and `Ledger` (where it is kept).
- **Adapters** (`adapter/`, `api/`) — implementations of the ports and the driving
  HTTP layer: `FakeBank`, `CsvBankConnector`, `InMemoryLedger`, the Ktor API.

Dependencies point inward only. The domain depends on nothing; adapters depend on
the domain, never the reverse.

## Consequences

- The financial logic is tested with plain unit tests, no HTTP or files involved.
- Swapping a CSV import for an Open Banking client means writing one new
  `BankConnector` — no domain or application change. See [ADR-0005](0005-bank-connector-extensibility.md).
- The acceptance tests can substitute a `FakeBank` at the port boundary, exercising
  the entire system through its real API without a real bank. See [ADR-0002](0002-outside-in-tdd-with-acceptance-dsl.md).
- There is some up-front ceremony (interfaces, DTO mapping) that a small CRUD app
  would not need. We accept it because the external boundaries are the parts most
  certain to change.
