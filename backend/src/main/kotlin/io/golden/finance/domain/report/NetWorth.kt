package io.golden.finance.domain.report

import io.golden.finance.domain.Account
import io.golden.finance.domain.Holding
import io.golden.finance.domain.Money
import java.util.Currency

/** Net worth snapshot: total assets, total liabilities (positive magnitude), and the difference. */
data class NetWorthStatement(
    val assets: Money,
    val liabilities: Money,
    val netWorth: Money,
)

/**
 * Net worth = (cash account balances + holding values) - liability balances.
 * Liability balances are taken as absolute values, because banks disagree on whether
 * a debt is reported as a negative or a positive number.
 */
class NetWorthCalculator(private val currency: Currency) {

    fun calculate(accounts: List<Account>, holdings: List<Holding>): NetWorthStatement {
        val zero = Money.zero(currency)
        val cash = accounts.filterNot { it.type.isLiability }
            .fold(zero) { sum, account -> sum + account.balance }
        val invested = holdings.fold(zero) { sum, holding -> sum + holding.value }
        val liabilities = accounts.filter { it.type.isLiability }
            .fold(zero) { sum, account -> sum + account.balance.abs() }
        val assets = cash + invested
        return NetWorthStatement(assets, liabilities, assets - liabilities)
    }
}
