package io.golden.finance.domain

/** The kind of bank account. Liability accounts (debt) subtract from net worth. */
enum class AccountType(val isLiability: Boolean) {
    CURRENT(false),
    SAVINGS(false),
    CREDIT_CARD(true),
    LOAN(true),
    MORTGAGE(true),
}

/**
 * A bank account known to the ledger. For liability accounts the balance is the amount
 * owed; it is treated as a positive debt regardless of the sign the bank reports it with.
 */
data class Account(
    val id: String,
    val name: String,
    val type: AccountType,
    val balance: Money,
)
