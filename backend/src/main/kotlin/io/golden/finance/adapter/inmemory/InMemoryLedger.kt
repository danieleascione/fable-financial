package io.golden.finance.adapter.inmemory

import io.golden.finance.application.port.Ledger
import io.golden.finance.domain.Account
import io.golden.finance.domain.Holding
import io.golden.finance.domain.Transaction

/**
 * In-memory [Ledger]. Accounts are keyed by id (a re-sync replaces the snapshot);
 * transactions are kept in a set so re-importing the same statement is idempotent.
 */
class InMemoryLedger : Ledger {

    private val accounts = linkedMapOf<String, Account>()
    private val transactions = linkedSetOf<Transaction>()
    private val holdings = mutableListOf<Holding>()

    override fun saveAccount(account: Account) {
        accounts[account.id] = account
    }

    override fun saveTransactions(transactions: List<Transaction>) {
        this.transactions += transactions
    }

    override fun saveHolding(holding: Holding) {
        holdings += holding
    }

    override fun accounts(): List<Account> = accounts.values.toList()

    override fun transactions(): List<Transaction> = transactions.toList()

    override fun holdings(): List<Holding> = holdings.toList()
}
