package io.golden.finance.domain.report

import io.golden.finance.GBP
import io.golden.finance.domain.Category
import io.golden.finance.gbp
import io.golden.finance.transaction
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.YearMonth

class IncomeStatementCalculatorTest {

    private val calculator = IncomeStatementCalculator(GBP)
    private val may = YearMonth.parse("2026-05")

    @Test
    fun `sums income and expenses by category kind`() {
        val statement = calculator.calculate(
            may,
            listOf(
                transaction("2026-05-25", "SALARY", "3200.00", Category.SALARY),
                transaction("2026-05-01", "RENT", "-1400.00", Category.RENT),
                transaction("2026-05-07", "TESCO", "-85.50", Category.GROCERIES),
            ),
        )
        assertThat(statement.income).isEqualTo(gbp("3200.00"))
        assertThat(statement.expenses).isEqualTo(gbp("1485.50"))
        assertThat(statement.net).isEqualTo(gbp("1714.50"))
    }

    @Test
    fun `only counts the requested month`() {
        val statement = calculator.calculate(
            may,
            listOf(
                transaction("2026-04-25", "SALARY", "3200.00", Category.SALARY),
                transaction("2026-05-25", "SALARY", "3300.00", Category.SALARY),
            ),
        )
        assertThat(statement.income).isEqualTo(gbp("3300.00"))
    }

    @Test
    fun `transfers are neither income nor expense`() {
        val statement = calculator.calculate(
            may,
            listOf(
                transaction("2026-05-02", "TRANSFER TO POT", "-400.00", Category.TRANSFER),
            ),
        )
        assertThat(statement.income).isEqualTo(gbp("0.00"))
        assertThat(statement.expenses).isEqualTo(gbp("0.00"))
    }

    @Test
    fun `a refund in an expense category reduces expenses`() {
        val statement = calculator.calculate(
            may,
            listOf(
                transaction("2026-05-07", "TESCO", "-100.00", Category.GROCERIES),
                transaction("2026-05-09", "TESCO REFUND", "20.00", Category.GROCERIES),
            ),
        )
        assertThat(statement.expenses).isEqualTo(gbp("80.00"))
    }

    @Test
    fun `an empty month reports zeros`() {
        val statement = calculator.calculate(may, emptyList())
        assertThat(statement.income).isEqualTo(gbp("0.00"))
        assertThat(statement.expenses).isEqualTo(gbp("0.00"))
        assertThat(statement.net).isEqualTo(gbp("0.00"))
    }
}
