package io.golden.finance.api

import io.golden.finance.domain.Account
import io.golden.finance.domain.AssetClass
import io.golden.finance.domain.Holding
import io.golden.finance.domain.Money
import io.golden.finance.domain.report.AllocationSlice
import io.golden.finance.domain.report.IncomeStatement
import io.golden.finance.domain.report.MonthlyCashflow
import io.golden.finance.domain.report.NetWorthStatement
import kotlinx.serialization.Serializable
import java.util.Currency

/**
 * Wire format of the API. Amounts travel as plain decimal strings ("3200.00") in the
 * base currency, never as floats — the frontend formats them, the backend stays exact.
 */

@Serializable
data class ErrorDto(val error: String)

@Serializable
data class AccountDto(val name: String, val type: String, val balance: String)

@Serializable
data class NewHoldingDto(val name: String, val assetClass: String, val value: String)

@Serializable
data class IncomeStatementDto(val month: String, val income: String, val expenses: String, val net: String)

@Serializable
data class MonthlyCashflowDto(
    val month: String,
    val moneyIn: String,
    val moneyOut: String,
    val net: String,
    val cumulative: String,
)

@Serializable
data class NetWorthDto(val assets: String, val liabilities: String, val netWorth: String)

@Serializable
data class AllocationSliceDto(val assetClass: String, val value: String, val percentage: String)

private fun Money.plain(): String = amount.toPlainString()

fun Account.toDto() = AccountDto(name, type.name, balance.plain())

fun NewHoldingDto.toDomain(currency: Currency): Holding {
    require(name.isNotBlank()) { "Holding name must not be blank" }
    val parsedClass = AssetClass.entries.firstOrNull { it.name == assetClass }
        ?: throw IllegalArgumentException(
            "Unknown asset class '$assetClass'. Valid classes: ${AssetClass.entries.joinToString { it.name }}"
        )
    return Holding(name, parsedClass, Money.of(value, currency))
}

fun IncomeStatement.toDto() =
    IncomeStatementDto(month.toString(), income.plain(), expenses.plain(), net.plain())

fun MonthlyCashflow.toDto() =
    MonthlyCashflowDto(month.toString(), moneyIn.plain(), moneyOut.plain(), net.plain(), cumulative.plain())

fun NetWorthStatement.toDto() = NetWorthDto(assets.plain(), liabilities.plain(), netWorth.plain())

fun AllocationSlice.toDto() =
    AllocationSliceDto(assetClass.name, value.plain(), percentage.toPlainString())
