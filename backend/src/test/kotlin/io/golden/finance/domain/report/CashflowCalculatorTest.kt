package io.golden.finance.domain.report

import io.golden.finance.GBP
import io.golden.finance.domain.Category
import io.golden.finance.gbp
import io.golden.finance.transaction
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.YearMonth

class CashflowCalculatorTest {

    private val calculator = CashflowCalculator(GBP)

    @Test
    fun `splits each month into money in and money out by sign`() {
        val report = calculator.calculate(
            YearMonth.parse("2026-05"), YearMonth.parse("2026-05"),
            listOf(
                transaction("2026-05-25", "SALARY", "3200.00", Category.SALARY),
                transaction("2026-05-01", "RENT", "-1400.00", Category.RENT),
            ),
        )
        assertThat(report).hasSize(1)
        with(report.single()) {
            assertThat(moneyIn).isEqualTo(gbp("3200.00"))
            assertThat(moneyOut).isEqualTo(gbp("1400.00"))
            assertThat(net).isEqualTo(gbp("1800.00"))
            assertThat(cumulative).isEqualTo(gbp("1800.00"))
        }
    }

    @Test
    fun `months without transactions keep the cumulative line continuous`() {
        val report = calculator.calculate(
            YearMonth.parse("2026-03"), YearMonth.parse("2026-05"),
            listOf(
                transaction("2026-03-25", "SALARY", "1000.00", Category.SALARY),
                transaction("2026-05-25", "SALARY", "500.00", Category.SALARY),
            ),
        )
        assertThat(report.map { it.month.toString() })
            .containsExactly("2026-03", "2026-04", "2026-05")
        assertThat(report[1].net).isEqualTo(gbp("0.00"))
        assertThat(report[1].cumulative).isEqualTo(gbp("1000.00"))
        assertThat(report[2].cumulative).isEqualTo(gbp("1500.00"))
    }

    @Test
    fun `transfers between own accounts are not cashflow`() {
        val report = calculator.calculate(
            YearMonth.parse("2026-05"), YearMonth.parse("2026-05"),
            listOf(
                transaction("2026-05-02", "TRANSFER TO POT", "-400.00", Category.TRANSFER),
            ),
        )
        assertThat(report.single().moneyOut).isEqualTo(gbp("0.00"))
    }
}
