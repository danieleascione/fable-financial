# 4. Kotlin/Ktor backend, React/TypeScript frontend

Date: 2026-06-12

## Status

Accepted

## Context

The brief asked for Kotlin on the backend and "the best language you know" for the
frontend. We need a JVM HTTP stack that stays out of the domain's way and a frontend
stack with a strong type system and a fast test loop.

## Decision

**Backend: Kotlin on Ktor (CIO engine), Gradle build.**

- Kotlin's `data class`, sealed types and null-safety express the domain crisply and
  make illegal states hard to represent.
- Ktor is unopinionated and lightweight — it adds routing and (de)serialization
  without imposing a framework structure on the domain, which suits the hexagon
  ([ADR-0001](0001-hexagonal-architecture.md)). Its `TestApplication` lets acceptance
  tests run the real server in-process over HTTP ([ADR-0002](0002-outside-in-tdd-with-acceptance-dsl.md)).
- `kotlinx.serialization` for JSON: compile-time, reflection-free, no annotations
  leaking into the domain (DTOs are separate types in `api/`).
- JVM toolchain pinned to 21 (LTS) via Gradle so the build is reproducible regardless
  of the developer's default JDK.

**Frontend: React + TypeScript on Vite, Vitest + Testing Library.**

- TypeScript gives the same type-driven-design discipline as Kotlin; the API port is
  a typed interface mirrored on both sides.
- Vite's dev server proxies `/api` to the backend so the browser only ever makes
  same-origin requests ([ADR-0006](0006-security-posture.md)).
- Vitest + Testing Library test behaviour through the rendered DOM, not internals.

## Consequences

- One language family discipline (statically typed, immutable-leaning) across the
  stack.
- Two build tools (Gradle, npm) and two test runners. Acceptable; each is idiomatic
  for its side.
- Ktor is less batteries-included than Spring Boot: things like persistence and auth
  are deliberate additions, not defaults. That matches the teaching intent here.
