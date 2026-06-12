package io.golden.finance.domain

import io.golden.finance.gbp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class CategoriserTest {

    private val categoriser = Categoriser.withDefaultRules()

    @Test
    fun `matches keywords case-insensitively`() {
        assertThat(categoriser.categorise("Acme Ltd Salary", gbp("3200.00")))
            .isEqualTo(Category.SALARY)
    }

    @Test
    fun `recognises transfers between own accounts`() {
        assertThat(categoriser.categorise("TRANSFER TO SAVINGS POT", gbp("-400.00")))
            .isEqualTo(Category.TRANSFER)
    }

    @Test
    fun `unmatched debits fall back to other expense`() {
        assertThat(categoriser.categorise("MYSTERIOUS SHOP 42", gbp("-9.99")))
            .isEqualTo(Category.OTHER_EXPENSE)
    }

    @Test
    fun `unmatched credits fall back to other income`() {
        assertThat(categoriser.categorise("REFUND XYZ", gbp("9.99")))
            .isEqualTo(Category.OTHER_INCOME)
    }

    @Test
    fun `the first matching rule wins`() {
        val custom = Categoriser(
            linkedMapOf(
                "POT" to Category.TRANSFER,
                "RENT" to Category.RENT,
            )
        )
        assertThat(custom.categorise("RENT POT", gbp("-100.00"))).isEqualTo(Category.TRANSFER)
    }
}
