package io.golden.finance.acceptance.spec

import io.golden.finance.acceptance.AcceptanceSpec
import org.junit.jupiter.api.Test

class ConnectingABankSpec : AcceptanceSpec() {

    @Test
    fun `connecting a bank imports its accounts and balances`() {
        bank.hasAccount("Everyday Current", "CURRENT", "2350.00")
        bank.hasAccount("Rainy Day Saver", "SAVINGS", "8000.00")

        user.connectsTheirBank()

        reports.ledger()
            .showsAccount("Everyday Current", "CURRENT", "2350.00")
            .showsAccount("Rainy Day Saver", "SAVINGS", "8000.00")
    }

    @Test
    fun `syncing twice never double-counts`() {
        bank.hasAccount("Everyday Current", "CURRENT", "2350.00")
        bank.received("Everyday Current", "2026-05-25", "ACME LTD SALARY", "3200.00")

        user.connectsTheirBank()
        user.syncsAgain()

        reports.incomeStatementFor("2026-05").showsIncome("3200.00")
    }
}
