package io.golden.finance.acceptance

import io.golden.finance.acceptance.driver.HttpDriver
import io.golden.finance.acceptance.dsl.BankDsl
import io.golden.finance.acceptance.dsl.ReportsDsl
import io.golden.finance.acceptance.dsl.UserDsl
import org.junit.jupiter.api.AfterEach

/**
 * Base class for executable specifications (layer 1). Each test gets a completely
 * isolated system instance, driven over real HTTP. Specifications speak only the
 * DSL — never domain types, never the driver directly.
 */
abstract class AcceptanceSpec {

    private val driver = HttpDriver()

    protected val bank = BankDsl(driver)
    protected val user = UserDsl(driver)
    protected val reports = ReportsDsl(driver)

    @AfterEach
    fun stopTheSystem() {
        driver.close()
    }
}
