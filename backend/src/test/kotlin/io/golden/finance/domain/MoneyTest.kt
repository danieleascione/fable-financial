package io.golden.finance.domain

import io.golden.finance.EUR
import io.golden.finance.GBP
import io.golden.finance.gbp
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class MoneyTest {

    @Test
    fun `normalises to two decimal places`() {
        assertThat(Money.of("10", GBP).toString()).isEqualTo("10.00 GBP")
        assertThat(Money.of("10.005", GBP).toString()).isEqualTo("10.01 GBP")
    }

    @Test
    fun `adds and subtracts amounts of the same currency`() {
        assertThat(gbp("10.50") + gbp("2.25")).isEqualTo(gbp("12.75"))
        assertThat(gbp("10.50") - gbp("2.25")).isEqualTo(gbp("8.25"))
    }

    @Test
    fun `rejects arithmetic across currencies`() {
        assertThatThrownBy { gbp("1.00") + Money.of("1.00", EUR) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("GBP")
            .hasMessageContaining("EUR")
    }

    @Test
    fun `negates and takes absolute value`() {
        assertThat(-gbp("5.00")).isEqualTo(gbp("-5.00"))
        assertThat(gbp("-5.00").abs()).isEqualTo(gbp("5.00"))
    }

    @Test
    fun `knows its sign`() {
        assertThat(gbp("-0.01").isNegative).isTrue()
        assertThat(gbp("0.01").isPositive).isTrue()
        assertThat(gbp("0.00").isZero).isTrue()
    }

    @Test
    fun `percentage of a total rounds half-up to one decimal place`() {
        assertThat(gbp("2.00").percentageOf(gbp("3.00"))).isEqualTo(BigDecimal("66.7"))
        assertThat(gbp("50.00").percentageOf(gbp("200.00"))).isEqualTo(BigDecimal("25.0"))
    }

    @Test
    fun `compares by amount`() {
        assertThat(gbp("2.00")).isGreaterThan(gbp("1.99"))
        assertThat(gbp("2.00")).isEqualByComparingTo(gbp("2.00"))
    }
}
