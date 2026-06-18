# 2. Outside-in TDD with a four-layer acceptance DSL

Date: 2026-06-12

## Status

Accepted

## Context

We want tests that (a) describe behaviour in language a non-programmer can read,
(b) survive refactoring of the implementation, and (c) actually exercise the
wired-up system rather than a mock of it. Naive acceptance tests fail (b) and (c):
they call domain classes directly, so they break on every rename and never touch
the real HTTP boundary.

Dave Farley and Nat Pryce's "four-layer" model addresses this by separating *what*
is being tested from *how* it is driven.

## Decision

Adopt ATDD with the four-layer acceptance architecture (`backend/src/acceptanceTest`):

1. **Test cases / specifications** (`spec/`) — business language only: `bank.received(...)`,
   `user.connectsTheirBank()`, `reports.netWorth().showsNetWorth("80000.00")`. No
   domain types, no HTTP, no JSON.
2. **DSL** (`dsl/`) — `BankDsl`, `UserDsl`, `ReportsDsl` and fluent asserts. Expresses
   intent; hides mechanics. Verbs carry meaning (`paid` negates the amount).
3. **Protocol driver** (`driver/`) — `SystemDriver` interface + `HttpDriver`. The only
   layer that knows the transport. It speaks plain strings so swapping HTTP for
   another protocol never touches a specification.
4. **System under test** — the real application, started in-process over real HTTP
   via Ktor's `TestApplication`, with a `FakeBank` at the `BankConnector` port.

Drive development outside-in: a failing acceptance spec states the goal, then
inner-loop unit tests (TDD) build the domain pieces to satisfy it.

## Consequences

- Specifications read as documentation and do not change when internals are
  refactored — only the driver does.
- Tests exercise serialization, routing, validation and calculation together,
  catching wiring bugs a unit test cannot.
- A second driver (e.g. `CliDriver`) could re-run every existing specification
  against a different interface for free.
- The frontend uses the same idea at its scale: a `FinanceApi` port stubbed by a
  small DSL (`frontend/src/test/dsl.tsx`), so component tests state data and assert
  rendering without mocking `fetch`.
- Acceptance tests are slower than unit tests (real server start). They run in a
  separate `acceptanceTest` suite after the fast unit suite.
