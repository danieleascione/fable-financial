package io.golden.finance.domain.report

import io.golden.finance.GBP
import io.golden.finance.domain.Account
import io.golden.finance.domain.AccountType
import io.golden.finance.domain.AssetClass
import io.golden.finance.domain.Holding
import io.golden.finance.gbp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class NetWorthCalculatorTest {

    private val calculator = NetWorthCalculator(GBP)

    @Test
    fun `net worth is cash plus holdings minus liabilities`() {
        val statement = calculator.calculate(
            listOf(
                Account("current", "Current", AccountType.CURRENT, gbp("2000.00")),
                Account("savings", "Savings", AccountType.SAVINGS, gbp("8000.00")),
                Account("mortgage", "Mortgage", AccountType.MORTGAGE, gbp("120000.00")),
            ),
            listOf(
                Holding("Index Fund", AssetClass.EQUITIES, gbp("40000.00")),
                Holding("Flat", AssetClass.PROPERTY, gbp("150000.00")),
            ),
        )
        assertThat(statement.assets).isEqualTo(gbp("200000.00"))
        assertThat(statement.liabilities).isEqualTo(gbp("120000.00"))
        assertThat(statement.netWorth).isEqualTo(gbp("80000.00"))
    }

    @Test
    fun `liability balances count as debt whichever sign the bank reports`() {
        val statement = calculator.calculate(
            listOf(
                Account("cc", "Credit Card", AccountType.CREDIT_CARD, gbp("-500.00")),
            ),
            emptyList(),
        )
        assertThat(statement.liabilities).isEqualTo(gbp("500.00"))
        assertThat(statement.netWorth).isEqualTo(gbp("-500.00"))
    }

    @Test
    fun `an empty ledger has zero net worth`() {
        val statement = calculator.calculate(emptyList(), emptyList())
        assertThat(statement.netWorth).isEqualTo(gbp("0.00"))
    }
}
