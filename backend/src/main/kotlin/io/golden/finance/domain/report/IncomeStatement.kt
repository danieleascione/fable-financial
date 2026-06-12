package io.golden.finance.domain.report

import io.golden.finance.domain.Money
import io.golden.finance.domain.Transaction
import java.time.YearMonth
import java.util.Currency

/** Income vs expenses for one month. Expenses are reported as a positive magnitude. */
data class IncomeStatement(
    val month: YearMonth,
    val income: Money,
    val expenses: Money,
    val net: Money,
)

/**
 * Builds the income-vs-expenses view for a month. Income and expenses are decided by
 * category kind (see [Transaction]); transfers between the user's own accounts belong
 * to neither side. A refund in an expense category reduces expenses.
 */
class IncomeStatementCalculator(private val currency: Currency) {

    fun calculate(month: YearMonth, transactions: List<Transaction>): IncomeStatement {
        val inMonth = transactions.filter { it.month == month }
        val income = inMonth.filter { it.isIncome }.sumOfAmounts(currency)
        val expenses = -inMonth.filter { it.isExpense }.sumOfAmounts(currency)
        return IncomeStatement(month, income, expenses, income - expenses)
    }
}

internal fun List<Transaction>.sumOfAmounts(currency: Currency): Money =
    fold(Money.zero(currency)) { sum, transaction -> sum + transaction.amount }
