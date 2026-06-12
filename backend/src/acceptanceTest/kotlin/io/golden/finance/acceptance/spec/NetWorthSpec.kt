package io.golden.finance.acceptance.spec

import io.golden.finance.acceptance.AcceptanceSpec
import org.junit.jupiter.api.Test

class NetWorthSpec : AcceptanceSpec() {

    @Test
    fun `net worth is assets minus liabilities`() {
        bank.hasAccount("Everyday Current", "CURRENT", "2000.00")
        bank.hasAccount("Rainy Day Saver", "SAVINGS", "8000.00")
        bank.hasAccount("Home Mortgage", "MORTGAGE", "120000.00")

        user.connectsTheirBank()
        user.owns("Global Index Fund", "EQUITIES", "40000.00")
        user.owns("Flat in Milan", "PROPERTY", "150000.00")

        reports.netWorth()
            .showsAssets("200000.00")
            .showsLiabilities("120000.00")
            .showsNetWorth("80000.00")
    }

    @Test
    fun `a mortgage the bank reports as negative still counts as debt`() {
        bank.hasAccount("Everyday Current", "CURRENT", "2000.00")
        bank.hasAccount("Home Mortgage", "MORTGAGE", "-120000.00")

        user.connectsTheirBank()

        reports.netWorth()
            .showsLiabilities("120000.00")
            .showsNetWorth("-118000.00")
    }
}
