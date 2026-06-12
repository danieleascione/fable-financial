package io.golden.finance.acceptance.dsl

import io.golden.finance.acceptance.driver.SystemDriver

/**
 * Layer 2: the test DSL. Specifications read as Given (the bank...), When (the user...),
 * Then (the reports...) — pure business language, no transport, no domain classes.
 */

/** The "Given" side: arranging what the user's bank knows. Account names double as identity. */
class BankDsl(private val driver: SystemDriver) {

    fun hasAccount(name: String, type: String, balance: String) {
        driver.bankHasAccount(idFor(name), name, type, balance)
    }

    /** Money in — amounts are positive, the verb carries the direction. */
    fun received(accountName: String, date: String, description: String, amount: String) {
        driver.bankHasTransaction(idFor(accountName), date, description, amount)
    }

    /** Money out — amounts are positive, the verb carries the direction. */
    fun paid(accountName: String, date: String, description: String, amount: String) {
        driver.bankHasTransaction(idFor(accountName), date, description, "-$amount")
    }

    private fun idFor(accountName: String) = accountName.lowercase().replace(' ', '-')
}

/** The "When" side: what the user does with the application. */
class UserDsl(private val driver: SystemDriver) {

    fun connectsTheirBank() {
        driver.connectBank()
        driver.sync()
    }

    fun syncsAgain() {
        driver.sync()
    }

    fun owns(holdingName: String, assetClass: String, value: String) {
        driver.recordHolding(holdingName, assetClass, value)
    }
}

/** The "Then" side: fluent assertions over what the reports show. */
class ReportsDsl(private val driver: SystemDriver) {

    fun ledger() = LedgerAssert(driver.ledgerAccounts())

    fun incomeStatementFor(month: String) = IncomeStatementAssert(driver.incomeStatement(month))

    fun cashflow(fromMonth: String, toMonth: String) = CashflowAssert(driver.cashflow(fromMonth, toMonth))

    fun netWorth() = NetWorthAssert(driver.netWorth())

    fun assetAllocation() = AllocationAssert(driver.assetAllocation())
}
