package io.golden.finance.acceptance.spec

import io.golden.finance.acceptance.AcceptanceSpec
import org.junit.jupiter.api.Test

class AssetAllocationSpec : AcceptanceSpec() {

    @Test
    fun `allocation groups assets by class, largest first`() {
        bank.hasAccount("Everyday Current", "CURRENT", "2000.00")
        bank.hasAccount("Rainy Day Saver", "SAVINGS", "8000.00")

        user.connectsTheirBank()
        user.owns("Global Index Fund", "EQUITIES", "40000.00")
        user.owns("Flat in Milan", "PROPERTY", "150000.00")

        reports.assetAllocation()
            .showsClassesLargestFirst("PROPERTY", "EQUITIES", "CASH")
            .shows("PROPERTY", "150000.00", "75.0")
            .shows("EQUITIES", "40000.00", "20.0")
            .shows("CASH", "10000.00", "5.0")
    }

    @Test
    fun `debt does not appear in the allocation`() {
        bank.hasAccount("Everyday Current", "CURRENT", "2000.00")
        bank.hasAccount("Home Mortgage", "MORTGAGE", "120000.00")

        user.connectsTheirBank()

        reports.assetAllocation()
            .showsClassesLargestFirst("CASH")
            .shows("CASH", "2000.00", "100.0")
    }
}
