# Personal Finance

A reference personal-finance application: connect a bank account and see **income vs
expenses**, **monthly cashflow**, **net worth**, and **asset allocation**.

It is built as a worked example of disciplined engineering — outside-in TDD, ATDD with
a four-layer acceptance DSL, hexagonal architecture, and security-by-default. The *how*
and *why* of every significant choice is recorded in [ADRs](docs/adr/).

- **Backend** — Kotlin + Ktor, pure-domain financial calculations behind ports.
- **Frontend** — React + TypeScript (Vite), a typed API port with component tests.

> **Scope honesty.** Out of the box this runs as a single local user with in-memory
> data and CSV bank import. Authentication, encrypted persistence and live Open Banking
> are deliberately deferred and documented — see [ADR-0006](docs/adr/0006-security-posture.md).

## Table of contents

- [Requirements](#requirements)
- [Quick start](#quick-start)
- [Connecting your own bank data](#connecting-your-own-bank-data)
- [Configuration](#configuration)
- [The reports](#the-reports)
- [HTTP API](#http-api)
- [Testing](#testing)
- [Architecture](#architecture)
- [Project layout](#project-layout)
- [Security](#security)

## Requirements

- **JDK 21** (the Gradle toolchain pins language level 21; any JDK ≥ 21 can launch the wrapper).
- **Node.js 20+** and npm (for the frontend).
- No network access needed after the first dependency download.

## Quick start

Two terminals — backend, then frontend.

**1. Backend** (serves demo data on <http://127.0.0.1:8080>):

```bash
./gradlew :backend:run
```

**2. Frontend** (dev server on <http://localhost:5173>, proxies `/api` to the backend):

```bash
cd frontend
npm install
npm run dev
```

Open <http://localhost:5173>. You will see net worth, asset allocation, this month's
income vs expenses, a six-month cashflow table, and your synced accounts. Use the month
picker to move between months.

The demo dataset is a salaried user with rent, groceries, utilities and transport, a
savings pot, a mortgage, and an investment portfolio — enough to make every report
meaningful.

## Connecting your own bank data

Every bank can export a statement as CSV, so that is the zero-integration path. Export
a statement and shape it as:

```csv
date,description,amount
2026-05-25,ACME LTD SALARY,3200.00
2026-05-01,RENT - MAYFAIR LETTINGS,-1400.00
2026-05-07,TESCO STORES 2041,-85.50
```

- `date` is ISO `yyyy-MM-dd`.
- `amount` is signed: **positive = money in, negative = money out**.
- A sample lives at [`samples/statement.csv`](samples/statement.csv).

Point the backend at it:

```bash
BANK_STATEMENT_CSV=/absolute/path/to/statement.csv ./gradlew :backend:run
```

Transactions are auto-categorised by keyword (salary, rent, groceries, …); anything
unrecognised falls back to "other income/expense" by sign. Transfers between your own
accounts are detected and excluded from income, expenses and cashflow.

Connecting a **live Open Banking** provider (TrueLayer, GoCardless, Plaid) is one new
adapter against the `BankConnector` port — no change to the calculations. See
[ADR-0005](docs/adr/0005-bank-connector-extensibility.md) for the design and what
production integration still requires.

## Configuration

All configuration is via environment variables; there are no secrets in the repo.
See [`backend/.env.example`](backend/.env.example).

| Variable | Default | Meaning |
|----------|---------|---------|
| `HOST` | `127.0.0.1` | Interface to bind. Localhost-only by default. |
| `PORT` | `8080` | HTTP port. |
| `BASE_CURRENCY` | `GBP` | ISO 4217 currency for all reports. |
| `CORS_ALLOWED_HOST` | `localhost:5173` | Single allowed cross-origin host. Deny-by-default. |
| `BANK_STATEMENT_CSV` | _(unset)_ | Import this CSV instead of demo data. |

## The reports

| Report | Question it answers | Key rule |
|--------|--------------------|----------|
| **Income statement** | How much did I earn vs spend this month? | Income/expense by category *kind*, so a refund reduces expenses; transfers excluded. |
| **Cashflow** | How did money move, month by month? | Money in/out by sign, with a running cumulative; empty months kept so the line is continuous; transfers excluded. |
| **Net worth** | What am I worth right now? | (cash + holdings) − liabilities; debt counts whichever sign the bank reports. |
| **Asset allocation** | How are my assets spread? | Grouped by asset class, largest first, as a percentage of total assets; debt is not an asset. |

## HTTP API

Base path `/api`. Amounts are exact decimal strings (`"3200.00"`) in the base currency.

| Method | Path | Purpose |
|--------|------|---------|
| `POST` | `/sync` | Pull accounts + transactions from the connected bank. |
| `GET` | `/accounts` | Synced accounts and balances. |
| `POST` | `/holdings` | Record a non-cash holding `{name, assetClass, value}`. |
| `GET` | `/reports/income-statement?month=yyyy-MM` | Income vs expenses for a month. |
| `GET` | `/reports/cashflow?from=yyyy-MM&to=yyyy-MM` | Monthly cashflow over a range. |
| `GET` | `/reports/net-worth` | Net worth snapshot. |
| `GET` | `/reports/asset-allocation` | Allocation by asset class. |

Invalid input returns `400` (or `409`) with a JSON body `{"error": "..."}` — never a
stack trace. Example:

```bash
curl -s 'http://127.0.0.1:8080/api/reports/net-worth'
# {"assets":"212350.00","liabilities":"120000.00","netWorth":"92350.00"}
```

## Testing

The suite is layered fast-to-slow.

```bash
# Backend: 39 unit/adapter tests, then 10 acceptance specs over real HTTP
./gradlew :backend:check

# Frontend: 9 component/unit tests through the rendered DOM
cd frontend && npm test
```

- **Unit / adapter** (`backend/src/test`) — pure-domain calculators and adapters,
  no I/O.
- **Acceptance** (`backend/src/acceptanceTest`) — executable specifications in business
  language, driven through the real API. See [ADR-0002](docs/adr/0002-outside-in-tdd-with-acceptance-dsl.md).
- **Frontend** (`frontend/src/*.test.tsx`) — render the dashboard against a stubbed API
  port and assert on what the user sees.

Both suites, plus the frontend type-check and production build, run on every push and
pull request via [GitHub Actions](.github/workflows/ci.yml).

A spec reads like this (`backend/src/acceptanceTest/.../NetWorthSpec.kt`):

```kotlin
bank.hasAccount("Everyday Current", "CURRENT", "2000.00")
bank.hasAccount("Rainy Day Saver", "SAVINGS", "8000.00")
bank.hasAccount("Home Mortgage", "MORTGAGE", "120000.00")
user.connectsTheirBank()
user.owns("Global Index Fund", "EQUITIES", "40000.00")
user.owns("Flat in Milan", "PROPERTY", "150000.00")

reports.netWorth()
    .showsAssets("200000.00")
    .showsLiabilities("120000.00")
    .showsNetWorth("80000.00")
```

## Architecture

Hexagonal (ports and adapters) — dependencies point inward; the domain knows nothing of
HTTP, JSON, or where bank data comes from. See [ADR-0001](docs/adr/0001-hexagonal-architecture.md).

```
 HTTP / Browser           Driving adapter        Application core            Driven adapters
┌──────────────┐  /api   ┌────────────────┐    ┌───────────────────┐       ┌──────────────────┐
│ React + TS   │ ──────▶ │ Ktor API       │ ──▶│ FinanceTracker    │ ──┬──▶│ BankConnector     │
│ (Vite)       │ ◀────── │ (DTOs, validn) │    │  + domain reports │   │   │  Csv / Fake / OB  │
└──────────────┘  JSON   └────────────────┘    └───────────────────┘   └──▶│ Ledger (InMemory) │
                                                                            └──────────────────┘
```

## Project layout

```
backend/
  src/main/kotlin/io/golden/finance/
    domain/            Money, Transaction, Categoriser, report calculators (pure)
    application/       FinanceTracker facade + ports (BankConnector, Ledger)
    adapter/           CsvBankConnector, FakeBank, InMemoryLedger
    api/               Ktor routes, DTOs, validation, CORS
    Main.kt            Demo / CSV-import server entrypoint
  src/test/            Unit + adapter tests (TDD)
  src/acceptanceTest/  spec / dsl / driver  (ATDD, four layers)
frontend/
  src/                 api port, format helpers, components, App
  src/test/dsl.tsx     frontend test DSL (stubbed API port)
docs/adr/              Architecture Decision Records
samples/               Example bank statement CSV
```

## Security

Secure by default: localhost-only binding, deny-by-default CORS, same-origin browser
calls, no secrets in the repo, validated inputs, exact decimal money. The controls a
networked or multi-user deployment must add first (auth, encrypted persistence, Open
Banking consent, TLS) are enumerated in [ADR-0006](docs/adr/0006-security-posture.md).
