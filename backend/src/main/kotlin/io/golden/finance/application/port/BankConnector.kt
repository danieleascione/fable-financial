package io.golden.finance.application.port

import io.golden.finance.domain.AccountType
import io.golden.finance.domain.Money
import java.time.LocalDate

/**
 * Driven port: how the application reaches a bank. Implement this to connect a real
 * provider (GoCardless, Plaid, TrueLayer, a CSV statement export, ...). The application
 * core never knows which one it is talking to.
 */
interface BankConnector {

    fun accounts(): List<BankAccount>

    fun transactions(accountId: String): List<BankTransaction>

    data class BankAccount(
        val id: String,
        val name: String,
        val type: AccountType,
        val balance: Money,
    )

    data class BankTransaction(
        val date: LocalDate,
        val description: String,
        val amount: Money,
    )
}
