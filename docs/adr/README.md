# Architecture Decision Records

Each ADR captures one significant decision: its context, the choice, and the
consequences. They are immutable once accepted — a later decision supersedes an
earlier one rather than editing it.

Format: [Michael Nygard's template](https://github.com/joelparkerhenderson/architecture-decision-record/blob/main/locales/en/templates/decision-record-template-by-michael-nygard/index.md).

| ADR | Title | Status |
|-----|-------|--------|
| [0001](0001-hexagonal-architecture.md) | Hexagonal architecture (ports and adapters) | Accepted |
| [0002](0002-outside-in-tdd-with-acceptance-dsl.md) | Outside-in TDD with a four-layer acceptance DSL | Accepted |
| [0003](0003-money-as-bigdecimal-value-object.md) | Money as a currency-safe BigDecimal value object | Accepted |
| [0004](0004-technology-stack.md) | Kotlin/Ktor backend, React/TypeScript frontend | Accepted |
| [0005](0005-bank-connector-extensibility.md) | Pluggable BankConnector port for real bank data | Accepted |
| [0006](0006-security-posture.md) | Security posture for a personal-finance service | Accepted |
