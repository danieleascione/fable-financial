package io.golden.finance.domain.report

import io.golden.finance.GBP
import io.golden.finance.domain.Account
import io.golden.finance.domain.AccountType
import io.golden.finance.domain.AssetClass
import io.golden.finance.domain.Holding
import io.golden.finance.gbp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class AssetAllocationCalculatorTest {

    private val calculator = AssetAllocationCalculator(GBP)

    @Test
    fun `groups cash accounts and holdings by asset class, largest first`() {
        val slices = calculator.calculate(
            listOf(
                Account("current", "Current", AccountType.CURRENT, gbp("2000.00")),
                Account("savings", "Savings", AccountType.SAVINGS, gbp("8000.00")),
            ),
            listOf(
                Holding("Index Fund", AssetClass.EQUITIES, gbp("40000.00")),
                Holding("Flat", AssetClass.PROPERTY, gbp("150000.00")),
            ),
        )
        assertThat(slices.map { it.assetClass })
            .containsExactly(AssetClass.PROPERTY, AssetClass.EQUITIES, AssetClass.CASH)
        assertThat(slices.map { it.percentage })
            .containsExactly(BigDecimal("75.0"), BigDecimal("20.0"), BigDecimal("5.0"))
    }

    @Test
    fun `debt is not an asset`() {
        val slices = calculator.calculate(
            listOf(
                Account("current", "Current", AccountType.CURRENT, gbp("2000.00")),
                Account("mortgage", "Mortgage", AccountType.MORTGAGE, gbp("120000.00")),
            ),
            emptyList(),
        )
        assertThat(slices).hasSize(1)
        assertThat(slices.single().assetClass).isEqualTo(AssetClass.CASH)
        assertThat(slices.single().percentage).isEqualTo(BigDecimal("100.0"))
    }

    @Test
    fun `no assets means an empty allocation, not a division by zero`() {
        assertThat(calculator.calculate(emptyList(), emptyList())).isEmpty()
    }
}
