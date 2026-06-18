# 5. Pluggable BankConnector port for real bank data

Date: 2026-06-12

## Status

Accepted

## Context

The application must connect to a real bank account, but bank-data access is a moving
target: Open Banking (UK/EU PSD2) via aggregators like TrueLayer, GoCardless or Plaid;
direct CSV/OFX statement exports; or screen-scraping legacy banks. Each has different
auth, rate limits and data shapes. We must not let any one of them dictate the domain,
and we must be able to add one without a rewrite.

## Decision

Define a single driven port, `BankConnector` (`application/port/BankConnector.kt`), with
two operations — `accounts()` and `transactions(accountId)` — returning neutral domain
shapes (`BankAccount`, `BankTransaction`). Every data source is an adapter implementing
this port:

- **`CsvBankConnector`** — parses a downloaded statement. The realistic zero-integration
  path: every bank can export CSV. Ships today.
- **`FakeBank`** — in-memory, configurable; used by acceptance tests and the demo server.
- *Future:* `OpenBankingConnector` wrapping an aggregator SDK. Implements the same port;
  domain and application code are untouched.

Categorisation of raw transactions into income/expense/transfer is a separate domain
concern (`Categoriser`), applied by the application after fetching, so it works
identically regardless of source.

## Consequences

- "Connect to my bank account" is satisfied today by CSV import (`BANK_STATEMENT_CSV`)
  and is one adapter away from live Open Banking.
- Adding a provider is a contained, testable unit of work: write the adapter, test it
  against the port contract, wire it in `Main`.
- The port is intentionally read-only (no payments). Initiating transactions would be a
  new port with a much higher security bar, out of scope here.
- Token storage, refresh and consent flows for a real aggregator are **not** built; they
  are noted as the main work remaining for production use, alongside [ADR-0006](0006-security-posture.md).
