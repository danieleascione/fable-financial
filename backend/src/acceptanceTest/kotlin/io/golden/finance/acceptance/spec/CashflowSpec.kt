package io.golden.finance.acceptance.spec

import io.golden.finance.acceptance.AcceptanceSpec
import org.junit.jupiter.api.Test

class CashflowSpec : AcceptanceSpec() {

    @Test
    fun `cashflow tracks monthly flows and a running total, transfers excluded`() {
        bank.hasAccount("Everyday Current", "CURRENT", "5000.00")
        // March: a normal month
        bank.received("Everyday Current", "2026-03-25", "ACME LTD SALARY", "3200.00")
        bank.paid("Everyday Current", "2026-03-01", "RENT - MAYFAIR LETTINGS", "1400.00")
        // April: only a transfer to a savings pot — not real cashflow
        bank.paid("Everyday Current", "2026-04-02", "TRANSFER TO SAVINGS POT", "500.00")
        // May: a heavier month
        bank.received("Everyday Current", "2026-05-25", "ACME LTD SALARY", "3200.00")
        bank.paid("Everyday Current", "2026-05-01", "RENT - MAYFAIR LETTINGS", "1400.00")
        bank.paid("Everyday Current", "2026-05-07", "TESCO STORES 2041", "300.00")

        user.connectsTheirBank()

        reports.cashflow("2026-03", "2026-05")
            .forMonth("2026-03")
            .showsMoneyIn("3200.00").showsMoneyOut("1400.00")
            .showsNet("1800.00").showsCumulative("1800.00")
            .and()
            .forMonth("2026-04")
            .showsMoneyIn("0.00").showsMoneyOut("0.00")
            .showsNet("0.00").showsCumulative("1800.00")
            .and()
            .forMonth("2026-05")
            .showsNet("1500.00").showsCumulative("3300.00")
    }
}
