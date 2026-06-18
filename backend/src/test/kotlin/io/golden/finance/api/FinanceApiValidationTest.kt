package io.golden.finance.api

import io.golden.finance.GBP
import io.golden.finance.adapter.inmemory.InMemoryLedger
import io.golden.finance.application.FinanceTracker
import io.golden.finance.domain.Categoriser
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/**
 * Adapter-level tests for the HTTP API: bad input must produce helpful 400s with a JSON
 * error body, never a 500. Business behaviour is covered by the acceptance suite.
 */
class FinanceApiValidationTest {

    private fun api(block: suspend ApplicationTestBuilder.() -> Unit) = testApplication {
        application {
            financeApi(FinanceTracker(InMemoryLedger(), Categoriser.withDefaultRules(), GBP))
        }
        block()
    }

    @Test
    fun `a missing month parameter is a 400 that names the parameter`() = api {
        val response = client.get("/api/reports/income-statement")
        assertThat(response.status).isEqualTo(HttpStatusCode.BadRequest)
        assertThat(response.bodyAsText()).contains("month")
    }

    @Test
    fun `a malformed month is a 400 that shows the offending value`() = api {
        val response = client.get("/api/reports/income-statement?month=May-2026")
        assertThat(response.status).isEqualTo(HttpStatusCode.BadRequest)
        assertThat(response.bodyAsText()).contains("May-2026")
    }

    @Test
    fun `a cashflow range with from after to is a 400`() = api {
        val response = client.get("/api/reports/cashflow?from=2026-06&to=2026-01")
        assertThat(response.status).isEqualTo(HttpStatusCode.BadRequest)
    }

    @Test
    fun `an unknown asset class is a 400 that lists the valid classes without leaking internals`() = api {
        val response = client.post("/api/holdings") {
            contentType(ContentType.Application.Json)
            setBody("""{"name":"Beanie Babies","assetClass":"COLLECTIBLES","value":"10.00"}""")
        }
        assertThat(response.status).isEqualTo(HttpStatusCode.BadRequest)
        val body = response.bodyAsText()
        assertThat(body).contains("COLLECTIBLES").contains("EQUITIES")
        assertThat(body).doesNotContain("io.golden.finance")
    }

    @Test
    fun `a blank holding name is a 400`() = api {
        val response = client.post("/api/holdings") {
            contentType(ContentType.Application.Json)
            setBody("""{"name":"  ","assetClass":"CASH","value":"10.00"}""")
        }
        assertThat(response.status).isEqualTo(HttpStatusCode.BadRequest)
    }

    @Test
    fun `syncing before connecting a bank is a 409, not a crash`() = api {
        val response = client.post("/api/sync")
        assertThat(response.status).isEqualTo(HttpStatusCode.Conflict)
    }
}
