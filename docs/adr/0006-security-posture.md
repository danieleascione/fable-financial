# 6. Security posture for a personal-finance service

Date: 2026-06-12

## Status

Accepted

## Context

The application handles a person's bank transactions, balances and net worth — highly
sensitive data. Even a reference implementation must be secure by default and must not
teach insecure habits. At the same time, the full machinery of a production deployment
(user accounts, encrypted persistence, an Open Banking consent flow) is beyond this
scope. The honest position is: be safe by default now, and be explicit about what
production still requires.

## Decision

Apply defence-in-depth defaults and keep secrets out of the codebase:

1. **Bind to localhost by default.** The server listens on `127.0.0.1`, not `0.0.0.0`.
   Exposing it on a network is a deliberate act (`HOST` env var), not an accident.
2. **Deny-by-default CORS.** The API installs CORS only when an allowed host is
   configured, and then for a single explicit host (the dev frontend) — never `*`.
3. **Same-origin in the browser.** The frontend calls a relative `/api`; Vite proxies it
   to the backend, so the browser makes no cross-origin requests in normal use.
4. **No secrets in the repo.** All configuration is via environment variables
   (`HOST`, `PORT`, `BASE_CURRENCY`, `CORS_ALLOWED_HOST`, `BANK_STATEMENT_CSV`). `.env*`
   files are git-ignored; an `.env.example` documents the knobs without values.
5. **Input validation at the boundary.** All query/body input is validated in the API
   layer; bad input yields a `400`/`409` with a safe JSON message that never leaks
   internal types or stack traces (`StatusPages`).
6. **Exact money, no float.** Prevents a class of financial-correctness bugs
   ([ADR-0003](0003-money-as-bigdecimal-value-object.md)).

## Consequences

- Out of the box the app is not reachable from the network and leaks no secrets.
- **Explicitly deferred for production** (documented, not built):
  - Authentication/authorisation — there is no user model; the running instance trusts
    its local caller.
  - Encrypted, persistent storage — the ledger is in memory; transactions are not
    written to disk.
  - Open Banking consent, token storage and refresh ([ADR-0005](0005-bank-connector-extensibility.md)).
  - TLS termination, secret management (Vault/SSM), audit logging, rate limiting.
- These omissions are safe *because* of decision 1: the default deployment is a single
  local user. Any multi-user or networked deployment must add the deferred controls
  first.
