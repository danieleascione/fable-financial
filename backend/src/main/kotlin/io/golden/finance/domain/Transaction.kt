package io.golden.finance.domain

import java.time.LocalDate
import java.time.YearMonth

/**
 * A single bank transaction. The amount is signed: positive for money in, negative for
 * money out. Whether it counts as income or expense is decided by its category's kind,
 * not by the sign — so a supermarket refund (positive GROCERIES) correctly reduces
 * expenses instead of inflating income.
 */
data class Transaction(
    val date: LocalDate,
    val description: String,
    val amount: Money,
    val category: Category,
) {
    val isIncome: Boolean get() = category.kind == Category.Kind.INCOME
    val isExpense: Boolean get() = category.kind == Category.Kind.EXPENSE
    val isTransfer: Boolean get() = category.kind == Category.Kind.TRANSFER

    val month: YearMonth get() = YearMonth.from(date)
}
