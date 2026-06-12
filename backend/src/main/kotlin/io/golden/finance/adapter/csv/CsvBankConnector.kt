package io.golden.finance.adapter.csv

import io.golden.finance.application.port.BankConnector
import io.golden.finance.domain.AccountType
import io.golden.finance.domain.Money
import java.nio.file.Path
import java.time.LocalDate
import java.util.Currency
import kotlin.io.path.readLines

/**
 * Adapts a bank's CSV statement export to the [BankConnector] port. One statement file
 * is one account; the balance is derived by summing the transactions.
 *
 * Expected format (header required; deliberately minimal — no quoting or embedded
 * commas; a real-provider adapter would replace this):
 * ```
 * date,description,amount
 * 2026-05-25,ACME LTD SALARY,3200.00
 * ```
 */
class CsvBankConnector(
    statement: Path,
    accountName: String,
    type: AccountType,
    private val currency: Currency,
) : BankConnector {

    companion object {
        private const val EXPECTED_HEADER = "date,description,amount"
    }

    private val transactions: List<BankConnector.BankTransaction> = parse(statement)
    private val account: BankConnector.BankAccount

    init {
        val balance = transactions.fold(Money.zero(currency)) { sum, t -> sum + t.amount }
        account = BankConnector.BankAccount(
            id = accountName.lowercase().replace(' ', '-'),
            name = accountName,
            type = type,
            balance = balance,
        )
    }

    private fun parse(statement: Path): List<BankConnector.BankTransaction> {
        val lines = statement.readLines()
        require(lines.isNotEmpty() && lines.first().trim() == EXPECTED_HEADER) {
            "Expected header '$EXPECTED_HEADER' in $statement"
        }
        return lines.withIndex()
            .drop(1)
            .filter { (_, line) -> line.isNotBlank() }
            .map { (index, line) -> parseLine(line, lineNumber = index + 1) }
    }

    private fun parseLine(line: String, lineNumber: Int): BankConnector.BankTransaction {
        val fields = line.split(',')
        require(fields.size == 3) {
            "Line $lineNumber: expected 3 fields (date,description,amount), got ${fields.size}: '$line'"
        }
        return BankConnector.BankTransaction(
            date = LocalDate.parse(fields[0].trim()),
            description = fields[1].trim(),
            amount = Money.of(fields[2].trim(), currency),
        )
    }

    override fun accounts(): List<BankConnector.BankAccount> = listOf(account)

    override fun transactions(accountId: String): List<BankConnector.BankTransaction> =
        if (accountId == account.id) transactions else emptyList()
}
