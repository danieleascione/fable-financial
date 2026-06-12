package io.golden.finance.domain.report

import io.golden.finance.domain.Money
import io.golden.finance.domain.Transaction
import java.time.YearMonth
import java.util.Currency

/**
 * Cash movement for one month. Unlike the income statement, cashflow looks at the sign
 * of each transaction (cash perspective), still excluding transfers between own accounts.
 * [cumulative] is the running net across the reported range.
 */
data class MonthlyCashflow(
    val month: YearMonth,
    val moneyIn: Money,
    val moneyOut: Money,
    val net: Money,
    val cumulative: Money,
)

/**
 * Builds a month-by-month cashflow over an inclusive range. Months with no transactions
 * are included with zero flows so the cumulative line is continuous.
 */
class CashflowCalculator(private val currency: Currency) {

    fun calculate(from: YearMonth, to: YearMonth, transactions: List<Transaction>): List<MonthlyCashflow> {
        val report = mutableListOf<MonthlyCashflow>()
        var cumulative = Money.zero(currency)
        var month = from
        while (!month.isAfter(to)) {
            val inMonth = transactions.filter { !it.isTransfer && it.month == month }
            val moneyIn = inMonth.filter { it.amount.isPositive }.sumOfAmounts(currency)
            val moneyOut = -inMonth.filter { it.amount.isNegative }.sumOfAmounts(currency)
            val net = moneyIn - moneyOut
            cumulative += net
            report += MonthlyCashflow(month, moneyIn, moneyOut, net, cumulative)
            month = month.plusMonths(1)
        }
        return report
    }
}
