package io.golden.finance.domain.report

import io.golden.finance.domain.Account
import io.golden.finance.domain.AssetClass
import io.golden.finance.domain.Holding
import io.golden.finance.domain.Money
import java.math.BigDecimal
import java.util.Currency
import java.util.EnumMap

/** One asset class's share of total assets. Percentage is rounded to one decimal place. */
data class AllocationSlice(
    val assetClass: AssetClass,
    val value: Money,
    val percentage: BigDecimal,
)

/**
 * Groups assets by class and computes each class's share of the total. Cash account
 * balances count as [AssetClass.CASH]; liability accounts are excluded — debt is not
 * an asset. Slices are ordered largest first.
 */
class AssetAllocationCalculator(private val currency: Currency) {

    fun calculate(accounts: List<Account>, holdings: List<Holding>): List<AllocationSlice> {
        val byClass = EnumMap<AssetClass, Money>(AssetClass::class.java)
        accounts.filterNot { it.type.isLiability }.forEach { account ->
            byClass.merge(AssetClass.CASH, account.balance, Money::plus)
        }
        holdings.forEach { holding ->
            byClass.merge(holding.assetClass, holding.value, Money::plus)
        }

        val total = byClass.values.fold(Money.zero(currency)) { sum, value -> sum + value }
        if (total.isZero) return emptyList()

        return byClass.entries
            .map { (assetClass, value) -> AllocationSlice(assetClass, value, value.percentageOf(total)) }
            .sortedByDescending { it.value }
    }
}
