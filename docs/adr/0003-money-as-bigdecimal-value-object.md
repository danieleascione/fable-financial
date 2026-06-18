# 3. Money as a currency-safe BigDecimal value object

Date: 2026-06-12

## Status

Accepted

## Context

This is a financial application; monetary errors are the least acceptable kind of
bug. Two classic mistakes must be impossible by construction:

1. **Binary floating point.** `0.1 + 0.2 != 0.3` in `Double`. Summing thousands of
   transactions in `Double` drifts by pennies.
2. **Mixing currencies.** Adding £10 to €10 silently produces a meaningless 20.

## Decision

Model money as an immutable `Money` value object (`domain/Money.kt`):

- Amount stored as `BigDecimal`, normalised to scale 2 with `HALF_UP` rounding at
  construction. No `Double` anywhere in the money path.
- Currency carried alongside the amount. `plus`/`minus`/`compareTo` require matching
  currencies and throw `IllegalArgumentException` otherwise.
- Crosses the API boundary as a **plain decimal string** (`"3200.00"`), never a JSON
  number, so no float reconversion happens on the wire or in the browser. The
  frontend formats for display only (`Intl.NumberFormat`).

## Consequences

- Currency mismatches fail fast and loudly, in the domain, with a clear message.
- Totals are exact to the penny regardless of transaction count.
- Percentages (allocation) use `BigDecimal` division with explicit scale and rounding.
- Multi-currency conversion is explicitly **out of scope**: the system assumes one
  base currency. Supporting FX would mean adding a rates port and a conversion step;
  the `Money` design leaves room for it but does not implement it.
- Slightly more verbose than using a raw number type — the safety is worth it.
