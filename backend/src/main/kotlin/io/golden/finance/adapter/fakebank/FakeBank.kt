package io.golden.finance.adapter.fakebank

import io.golden.finance.application.port.BankConnector
import io.golden.finance.domain.AccountType
import io.golden.finance.domain.Money
import java.time.LocalDate

/**
 * A configurable in-memory bank. The acceptance tests use it to stand in for the real
 * provider at the [BankConnector] port boundary, and the demo server uses it for data.
 */
class FakeBank : BankConnector {

    private val accounts = linkedMapOf<String, BankConnector.BankAccount>()
    private val transactionsByAccount = linkedMapOf<String, MutableList<BankConnector.BankTransaction>>()

    fun withAccount(id: String, name: String, type: AccountType, balance: Money): FakeBank {
        accounts[id] = BankConnector.BankAccount(id, name, type, balance)
        transactionsByAccount.getOrPut(id) { mutableListOf() }
        return this
    }

    fun withTransaction(accountId: String, date: LocalDate, description: String, amount: Money): FakeBank {
        require(accountId in accounts) { "Unknown account: $accountId" }
        transactionsByAccount.getValue(accountId) += BankConnector.BankTransaction(date, description, amount)
        return this
    }

    override fun accounts(): List<BankConnector.BankAccount> = accounts.values.toList()

    override fun transactions(accountId: String): List<BankConnector.BankTransaction> =
        transactionsByAccount[accountId].orEmpty().toList()
}
