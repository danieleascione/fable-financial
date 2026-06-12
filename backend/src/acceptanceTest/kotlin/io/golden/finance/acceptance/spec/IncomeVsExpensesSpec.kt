package io.golden.finance.acceptance.spec

import io.golden.finance.acceptance.AcceptanceSpec
import org.junit.jupiter.api.Test

class IncomeVsExpensesSpec : AcceptanceSpec() {

    @Test
    fun `a month of salary, rent and groceries`() {
        bank.hasAccount("Everyday Current", "CURRENT", "2350.00")
        bank.received("Everyday Current", "2026-05-25", "ACME LTD SALARY", "3200.00")
        bank.paid("Everyday Current", "2026-05-01", "RENT - MAYFAIR LETTINGS", "1400.00")
        bank.paid("Everyday Current", "2026-05-07", "TESCO STORES 2041", "85.50")

        user.connectsTheirBank()

        reports.incomeStatementFor("2026-05")
            .showsIncome("3200.00")
            .showsExpenses("1485.50")
            .showsNet("1714.50")
    }

    @Test
    fun `transfers between own accounts are neither income nor expense`() {
        bank.hasAccount("Everyday Current", "CURRENT", "2350.00")
        bank.received("Everyday Current", "2026-05-25", "ACME LTD SALARY", "3200.00")
        bank.paid("Everyday Current", "2026-05-02", "TRANSFER TO SAVINGS POT", "500.00")

        user.connectsTheirBank()

        reports.incomeStatementFor("2026-05")
            .showsIncome("3200.00")
            .showsExpenses("0.00")
            .showsNet("3200.00")
    }

    @Test
    fun `the report covers exactly the requested month`() {
        bank.hasAccount("Everyday Current", "CURRENT", "2350.00")
        bank.received("Everyday Current", "2026-04-25", "ACME LTD SALARY", "3200.00")
        bank.received("Everyday Current", "2026-05-25", "ACME LTD SALARY", "3300.00")

        user.connectsTheirBank()

        reports.incomeStatementFor("2026-05").showsIncome("3300.00")
    }
}
