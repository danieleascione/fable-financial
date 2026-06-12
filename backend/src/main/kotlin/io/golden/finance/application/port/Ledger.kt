package io.golden.finance.application.port

import io.golden.finance.domain.Account
import io.golden.finance.domain.Holding
import io.golden.finance.domain.Transaction

/**
 * Driven port: where the application keeps what it has learned. Saving an account with
 * an existing id replaces it; saving transactions must be idempotent so that re-syncing
 * a bank never double-counts.
 */
interface Ledger {

    fun saveAccount(account: Account)

    fun saveTransactions(transactions: List<Transaction>)

    fun saveHolding(holding: Holding)

    fun accounts(): List<Account>

    fun transactions(): List<Transaction>

    fun holdings(): List<Holding>
}
