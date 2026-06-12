package io.golden.finance.api

import io.golden.finance.application.FinanceTracker
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import java.time.YearMonth
import java.time.format.DateTimeParseException

/**
 * The HTTP API (driving adapter). Routes translate between the wire format and the
 * application facade; invalid input becomes a 400 with a JSON error body, never a 500.
 *
 * [corsAllowedHost] is an explicit allowlist entry (e.g. the dev frontend). When null,
 * no cross-origin access is permitted at all — deny by default.
 */
fun Application.financeApi(tracker: FinanceTracker, corsAllowedHost: String? = null) {
    install(ContentNegotiation) {
        json()
    }
    install(StatusPages) {
        exception<IllegalArgumentException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ErrorDto(cause.message ?: "Bad request"))
        }
        exception<IllegalStateException> { call, cause ->
            call.respond(HttpStatusCode.Conflict, ErrorDto(cause.message ?: "Conflict"))
        }
    }
    if (corsAllowedHost != null) {
        install(CORS) {
            allowHost(corsAllowedHost)
            allowHeader(HttpHeaders.ContentType)
        }
    }

    routing {
        route("/api") {
            post("/sync") {
                tracker.sync()
                call.respond(HttpStatusCode.NoContent)
            }
            get("/accounts") {
                call.respond(tracker.accounts().map { it.toDto() })
            }
            post("/holdings") {
                val holding = call.receive<NewHoldingDto>().toDomain(tracker.baseCurrency)
                tracker.recordHolding(holding)
                call.respond(HttpStatusCode.Created)
            }
            route("/reports") {
                get("/income-statement") {
                    val month = call.requiredMonth("month")
                    call.respond(tracker.incomeStatement(month).toDto())
                }
                get("/cashflow") {
                    val from = call.requiredMonth("from")
                    val to = call.requiredMonth("to")
                    require(!from.isAfter(to)) { "'from' must not be after 'to'" }
                    call.respond(tracker.cashflow(from, to).map { it.toDto() })
                }
                get("/net-worth") {
                    call.respond(tracker.netWorth().toDto())
                }
                get("/asset-allocation") {
                    call.respond(tracker.assetAllocation().map { it.toDto() })
                }
            }
        }
    }
}

private fun ApplicationCall.requiredMonth(name: String): YearMonth {
    val raw = request.queryParameters[name]
        ?: throw IllegalArgumentException("Missing '$name' query parameter (expected yyyy-MM)")
    return try {
        YearMonth.parse(raw)
    } catch (e: DateTimeParseException) {
        throw IllegalArgumentException("Invalid '$name': expected yyyy-MM, got '$raw'")
    }
}
