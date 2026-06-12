package io.golden.finance.acceptance.driver

import io.golden.finance.adapter.fakebank.FakeBank
import io.golden.finance.adapter.inmemory.InMemoryLedger
import io.golden.finance.api.AccountDto
import io.golden.finance.api.AllocationSliceDto
import io.golden.finance.api.IncomeStatementDto
import io.golden.finance.api.MonthlyCashflowDto
import io.golden.finance.api.NetWorthDto
import io.golden.finance.api.NewHoldingDto
import io.golden.finance.api.financeApi
import io.golden.finance.application.FinanceTracker
import io.golden.finance.domain.AccountType
import io.golden.finance.domain.Categoriser
import io.golden.finance.domain.Money
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.testing.TestApplication
import kotlinx.coroutines.runBlocking
import java.time.LocalDate
import java.util.Currency

/**
 * Drives the system over real HTTP against an embedded instance of the application,
 * with a [FakeBank] standing in for the external provider at the BankConnector port.
 * Each driver instance is a fully isolated system: fresh bank, fresh ledger, fresh API.
 *
 * Arranging bank state goes through the back door (the port), exactly where a real
 * provider would sit; everything the user does goes through the API.
 */
class HttpDriver : SystemDriver, AutoCloseable {

    private val currency = Currency.getInstance("GBP")
    private val bank = FakeBank()
    private val tracker = FinanceTracker(InMemoryLedger(), Categoriser.withDefaultRules(), currency)

    private val app = TestApplication {
        application { financeApi(tracker) }
    }
    private val client = app.createClient {
        install(ContentNegotiation) { json() }
    }

    override fun bankHasAccount(accountId: String, name: String, type: String, balance: String) {
        bank.withAccount(accountId, name, AccountType.valueOf(type), money(balance))
    }

    override fun bankHasTransaction(accountId: String, date: String, description: String, amount: String) {
        bank.withTransaction(accountId, LocalDate.parse(date), description, money(amount))
    }

    override fun connectBank() {
        tracker.connect(bank)
    }

    override fun sync(): Unit = runBlocking {
        val response = client.post("/api/sync")
        check(response.status == HttpStatusCode.NoContent) { "Sync failed: ${response.status}" }
    }

    override fun recordHolding(name: String, assetClass: String, value: String): Unit = runBlocking {
        val response = client.post("/api/holdings") {
            contentType(ContentType.Application.Json)
            setBody(NewHoldingDto(name, assetClass, value))
        }
        check(response.status == HttpStatusCode.Created) { "Recording holding failed: ${response.status}" }
    }

    override fun ledgerAccounts(): List<SystemDriver.AccountView> = runBlocking {
        client.get("/api/accounts").body<List<AccountDto>>()
            .map { SystemDriver.AccountView(it.name, it.type, it.balance) }
    }

    override fun incomeStatement(month: String): SystemDriver.IncomeStatementView = runBlocking {
        val dto = client.get("/api/reports/income-statement?month=$month").body<IncomeStatementDto>()
        SystemDriver.IncomeStatementView(dto.income, dto.expenses, dto.net)
    }

    override fun cashflow(fromMonth: String, toMonth: String): List<SystemDriver.CashflowView> = runBlocking {
        client.get("/api/reports/cashflow?from=$fromMonth&to=$toMonth").body<List<MonthlyCashflowDto>>()
            .map { SystemDriver.CashflowView(it.month, it.moneyIn, it.moneyOut, it.net, it.cumulative) }
    }

    override fun netWorth(): SystemDriver.NetWorthView = runBlocking {
        val dto = client.get("/api/reports/net-worth").body<NetWorthDto>()
        SystemDriver.NetWorthView(dto.assets, dto.liabilities, dto.netWorth)
    }

    override fun assetAllocation(): List<SystemDriver.AllocationView> = runBlocking {
        client.get("/api/reports/asset-allocation").body<List<AllocationSliceDto>>()
            .map { SystemDriver.AllocationView(it.assetClass, it.value, it.percentage) }
    }

    override fun close(): Unit = runBlocking {
        app.stop()
    }

    private fun money(amount: String) = Money.of(amount, currency)
}
