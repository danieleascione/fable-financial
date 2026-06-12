package io.golden.finance.adapter

import io.golden.finance.GBP
import io.golden.finance.adapter.csv.CsvBankConnector
import io.golden.finance.domain.AccountType
import io.golden.finance.gbp
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import java.time.LocalDate
import kotlin.io.path.writeText

class CsvBankConnectorTest {

    @TempDir
    lateinit var dir: Path

    private fun statement(content: String): Path =
        dir.resolve("statement.csv").also { it.writeText(content) }

    @Test
    fun `parses a statement into one account with derived balance`() {
        val connector = CsvBankConnector(
            statement(
                """
                date,description,amount
                2026-05-25,ACME LTD SALARY,3200.00
                2026-05-01,RENT - MAYFAIR LETTINGS,-1400.00
                """.trimIndent()
            ),
            "My Current Account", AccountType.CURRENT, GBP,
        )

        val account = connector.accounts().single()
        assertThat(account.name).isEqualTo("My Current Account")
        assertThat(account.balance).isEqualTo(gbp("1800.00"))

        val transactions = connector.transactions(account.id)
        assertThat(transactions).hasSize(2)
        assertThat(transactions.first().date).isEqualTo(LocalDate.parse("2026-05-25"))
        assertThat(transactions.first().description).isEqualTo("ACME LTD SALARY")
    }

    @Test
    fun `rejects a statement without the expected header`() {
        assertThatThrownBy {
            CsvBankConnector(statement("nope,nope,nope"), "X", AccountType.CURRENT, GBP)
        }.isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("date,description,amount")
    }

    @Test
    fun `points at the offending line when a row is malformed`() {
        assertThatThrownBy {
            CsvBankConnector(
                statement(
                    """
                    date,description,amount
                    2026-05-25,ACME LTD SALARY,3200.00
                    not-a-valid-row
                    """.trimIndent()
                ),
                "X", AccountType.CURRENT, GBP,
            )
        }.isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Line 3")
    }

    @Test
    fun `unknown account ids have no transactions`() {
        val connector = CsvBankConnector(
            statement("date,description,amount\n2026-05-25,SALARY,1.00"),
            "X", AccountType.CURRENT, GBP,
        )
        assertThat(connector.transactions("someone-else")).isEmpty()
    }
}
