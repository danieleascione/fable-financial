package io.golden.finance.acceptance.driver

/**
 * Layer 3 of the acceptance-test architecture: the protocol driver contract.
 *
 * This is the only layer that knows how to talk to the system under test. The contract
 * is expressed in plain strings ("2026-05", "3200.00", "CURRENT") so the DSL and the
 * specifications above it stay decoupled from domain types and transport. Swapping
 * [HttpDriver] for a different driver (CLI, gRPC, ...) must not touch a single spec.
 *
 * Amounts are signed decimals in the base currency (GBP); months are ISO yyyy-MM,
 * dates ISO yyyy-MM-dd.
 */
interface SystemDriver {

    // --- arranging the world ---

    fun bankHasAccount(accountId: String, name: String, type: String, balance: String)

    fun bankHasTransaction(accountId: String, date: String, description: String, amount: String)

    // --- driving the system ---

    fun connectBank()

    fun sync()

    fun recordHolding(name: String, assetClass: String, value: String)

    // --- observing the system ---

    fun ledgerAccounts(): List<AccountView>

    fun incomeStatement(month: String): IncomeStatementView

    fun cashflow(fromMonth: String, toMonth: String): List<CashflowView>

    fun netWorth(): NetWorthView

    fun assetAllocation(): List<AllocationView>

    data class AccountView(val name: String, val type: String, val balance: String)

    data class IncomeStatementView(val income: String, val expenses: String, val net: String)

    data class CashflowView(
        val month: String,
        val moneyIn: String,
        val moneyOut: String,
        val net: String,
        val cumulative: String,
    )

    data class NetWorthView(val assets: String, val liabilities: String, val netWorth: String)

    data class AllocationView(val assetClass: String, val value: String, val percentage: String)
}
