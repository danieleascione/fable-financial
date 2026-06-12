package io.golden.finance

import io.golden.finance.adapter.csv.CsvBankConnector
import io.golden.finance.adapter.fakebank.FakeBank
import io.golden.finance.adapter.inmemory.InMemoryLedger
import io.golden.finance.api.financeApi
import io.golden.finance.application.FinanceTracker
import io.golden.finance.application.port.BankConnector
import io.golden.finance.domain.AccountType
import io.golden.finance.domain.AssetClass
import io.golden.finance.domain.Categoriser
import io.golden.finance.domain.Holding
import io.golden.finance.domain.Money
import io.ktor.server.cio.CIO
import io.ktor.server.engine.embeddedServer
import java.nio.file.Path
import java.time.YearMonth
import java.util.Currency

/**
 * Demo server. Binds to localhost only by default — exposing it wider is a deliberate
 * decision via the HOST env var. Configuration comes from the environment; there are
 * no secrets in this repository.
 *
 * Env vars: HOST, PORT, BASE_CURRENCY, CORS_ALLOWED_HOST, BANK_STATEMENT_CSV.
 * With BANK_STATEMENT_CSV set, your real exported statement is served instead of demo data.
 */
fun main() {
    val currency = Currency.getInstance(System.getenv("BASE_CURRENCY") ?: "GBP")
    val tracker = FinanceTracker(InMemoryLedger(), Categoriser.withDefaultRules(), currency)

    val statementCsv = System.getenv("BANK_STATEMENT_CSV")
    val bank: BankConnector = if (statementCsv != null) {
        CsvBankConnector(Path.of(statementCsv), "Imported Statement", AccountType.CURRENT, currency)
    } else {
        demoBank(currency)
    }
    tracker.connect(bank)
    tracker.sync()
    if (statementCsv == null) {
        demoHoldings(currency).forEach(tracker::recordHolding)
    }

    val host = System.getenv("HOST") ?: "127.0.0.1"
    val port = (System.getenv("PORT") ?: "8080").toInt()
    val corsAllowedHost = System.getenv("CORS_ALLOWED_HOST") ?: "localhost:5173"

    embeddedServer(CIO, host = host, port = port) {
        financeApi(tracker, corsAllowedHost)
    }.start(wait = true)
}

private fun demoBank(currency: Currency): FakeBank {
    fun money(value: String) = Money.of(value, currency)
    val bank = FakeBank()
        .withAccount("current", "Everyday Current", AccountType.CURRENT, money("2350.00"))
        .withAccount("savings", "Rainy Day Saver", AccountType.SAVINGS, money("8000.00"))
        .withAccount("mortgage", "Home Mortgage", AccountType.MORTGAGE, money("120000.00"))

    val thisMonth = YearMonth.now()
    for (monthsAgo in 5 downTo 0) {
        val month = thisMonth.minusMonths(monthsAgo.toLong())
        bank.withTransaction("current", month.atDay(25), "ACME LTD SALARY", money("3200.00"))
            .withTransaction("current", month.atDay(1), "RENT - MAYFAIR LETTINGS", money("-1400.00"))
            .withTransaction("current", month.atDay(2), "TRANSFER TO SAVINGS POT", money("-400.00"))
            .withTransaction("current", month.atDay(7), "TESCO STORES 2041", money("-85.50"))
            .withTransaction("current", month.atDay(12), "OCTOPUS ENERGY", money("-95.00"))
            .withTransaction("current", month.atDay(15), "TFL TRAVEL CHARGE", money("-88.20"))
        if (monthsAgo % 2 == 0) {
            bank.withTransaction("current", month.atDay(20), "DELIVEROO LONDON", money("-32.40"))
        }
    }
    return bank
}

private fun demoHoldings(currency: Currency): List<Holding> = listOf(
    Holding("Global Index Fund", AssetClass.EQUITIES, Money.of("40000.00", currency)),
    Holding("UK Gilts Ladder", AssetClass.BONDS, Money.of("12000.00", currency)),
    Holding("Flat in Milan", AssetClass.PROPERTY, Money.of("150000.00", currency)),
)
