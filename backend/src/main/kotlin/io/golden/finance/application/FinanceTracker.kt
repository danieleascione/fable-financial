package io.golden.finance.application

import io.golden.finance.application.port.BankConnector
import io.golden.finance.application.port.Ledger
import io.golden.finance.domain.Account
import io.golden.finance.domain.Categoriser
import io.golden.finance.domain.Holding
import io.golden.finance.domain.Transaction
import io.golden.finance.domain.report.AllocationSlice
import io.golden.finance.domain.report.AssetAllocationCalculator
import io.golden.finance.domain.report.CashflowCalculator
import io.golden.finance.domain.report.IncomeStatement
import io.golden.finance.domain.report.IncomeStatementCalculator
import io.golden.finance.domain.report.MonthlyCashflow
import io.golden.finance.domain.report.NetWorthCalculator
import io.golden.finance.domain.report.NetWorthStatement
import java.time.YearMonth
import java.util.Currency

/**
 * The application facade — the single entry point drivers (HTTP API, CLI, acceptance
 * tests) use. Orchestrates syncing from a connected bank into the ledger and answers
 * report queries; all calculation lives in the domain.
 */
class FinanceTracker(
    private val ledger: Ledger,
    private val categoriser: Categoriser,
    val baseCurrency: Currency,
) {
    private var bank: BankConnector? = null

    fun connect(bank: BankConnector) {
        this.bank = bank
    }

    /** Pulls accounts and transactions from the connected bank into the ledger. */
    fun sync() {
        val bank = checkNotNull(bank) { "No bank connected — call connect(...) first" }
        for (bankAccount in bank.accounts()) {
            ledger.saveAccount(
                Account(bankAccount.id, bankAccount.name, bankAccount.type, bankAccount.balance)
            )
            val categorised = bank.transactions(bankAccount.id).map {
                Transaction(it.date, it.description, it.amount, categoriser.categorise(it.description, it.amount))
            }
            ledger.saveTransactions(categorised)
        }
    }

    fun recordHolding(holding: Holding) {
        ledger.saveHolding(holding)
    }

    fun accounts(): List<Account> = ledger.accounts()

    fun transactions(): List<Transaction> = ledger.transactions()

    fun incomeStatement(month: YearMonth): IncomeStatement =
        IncomeStatementCalculator(baseCurrency).calculate(month, ledger.transactions())

    fun cashflow(from: YearMonth, to: YearMonth): List<MonthlyCashflow> =
        CashflowCalculator(baseCurrency).calculate(from, to, ledger.transactions())

    fun netWorth(): NetWorthStatement =
        NetWorthCalculator(baseCurrency).calculate(ledger.accounts(), ledger.holdings())

    fun assetAllocation(): List<AllocationSlice> =
        AssetAllocationCalculator(baseCurrency).calculate(ledger.accounts(), ledger.holdings())
}
