package io.golden.finance.adapter

import io.golden.finance.adapter.inmemory.InMemoryLedger
import io.golden.finance.domain.Account
import io.golden.finance.domain.AccountType
import io.golden.finance.domain.AssetClass
import io.golden.finance.domain.Category
import io.golden.finance.domain.Holding
import io.golden.finance.gbp
import io.golden.finance.transaction
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class InMemoryLedgerTest {

    private val ledger = InMemoryLedger()

    @Test
    fun `re-saving an account replaces the previous snapshot`() {
        ledger.saveAccount(Account("current", "Current", AccountType.CURRENT, gbp("100.00")))
        ledger.saveAccount(Account("current", "Current", AccountType.CURRENT, gbp("250.00")))

        assertThat(ledger.accounts()).hasSize(1)
        assertThat(ledger.accounts().single().balance).isEqualTo(gbp("250.00"))
    }

    @Test
    fun `importing the same transactions twice keeps one copy`() {
        val statement = listOf(
            transaction("2026-05-25", "SALARY", "3200.00", Category.SALARY),
            transaction("2026-05-01", "RENT", "-1400.00", Category.RENT),
        )
        ledger.saveTransactions(statement)
        ledger.saveTransactions(statement)

        assertThat(ledger.transactions()).hasSize(2)
    }

    @Test
    fun `holdings accumulate`() {
        ledger.saveHolding(Holding("Fund", AssetClass.EQUITIES, gbp("100.00")))
        ledger.saveHolding(Holding("Flat", AssetClass.PROPERTY, gbp("200.00")))

        assertThat(ledger.holdings()).hasSize(2)
    }
}
