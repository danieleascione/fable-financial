package io.golden.finance.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Currency

/**
 * An immutable amount of money in a single currency, normalised to two decimal places.
 * Arithmetic across different currencies is rejected rather than silently converted.
 */
class Money private constructor(val amount: BigDecimal, val currency: Currency) : Comparable<Money> {

    companion object {
        fun of(amount: String, currency: Currency): Money = of(BigDecimal(amount), currency)

        fun of(amount: BigDecimal, currency: Currency): Money =
            Money(amount.setScale(2, RoundingMode.HALF_UP), currency)

        fun zero(currency: Currency): Money = of(BigDecimal.ZERO, currency)
    }

    operator fun plus(other: Money): Money = of(amount + sameCurrency(other).amount, currency)

    operator fun minus(other: Money): Money = of(amount - sameCurrency(other).amount, currency)

    operator fun unaryMinus(): Money = of(amount.negate(), currency)

    fun abs(): Money = of(amount.abs(), currency)

    val isNegative: Boolean get() = amount.signum() < 0
    val isPositive: Boolean get() = amount.signum() > 0
    val isZero: Boolean get() = amount.signum() == 0

    /** This amount as a percentage of [total], rounded half-up to one decimal place. */
    fun percentageOf(total: Money): BigDecimal {
        sameCurrency(total)
        return amount.multiply(BigDecimal.valueOf(100)).divide(total.amount, 1, RoundingMode.HALF_UP)
    }

    override fun compareTo(other: Money): Int = amount.compareTo(sameCurrency(other).amount)

    private fun sameCurrency(other: Money): Money {
        require(currency == other.currency) { "Cannot combine $currency with ${other.currency}" }
        return other
    }

    override fun equals(other: Any?): Boolean =
        other is Money && amount == other.amount && currency == other.currency

    override fun hashCode(): Int = 31 * amount.hashCode() + currency.hashCode()

    override fun toString(): String = "${amount.toPlainString()} $currency"
}
