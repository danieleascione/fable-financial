package io.golden.finance.acceptance.dsl

import io.golden.finance.acceptance.driver.SystemDriver.AccountView
import io.golden.finance.acceptance.driver.SystemDriver.AllocationView
import io.golden.finance.acceptance.driver.SystemDriver.CashflowView
import io.golden.finance.acceptance.driver.SystemDriver.IncomeStatementView
import io.golden.finance.acceptance.driver.SystemDriver.NetWorthView
import org.assertj.core.api.Assertions.assertThat

class LedgerAssert(private val accounts: List<AccountView>) {

    fun showsAccount(name: String, type: String, balance: String): LedgerAssert {
        assertThat(accounts).contains(AccountView(name, type, balance))
        return this
    }
}

class IncomeStatementAssert(private val statement: IncomeStatementView) {

    fun showsIncome(expected: String): IncomeStatementAssert {
        assertThat(statement.income).describedAs("income").isEqualTo(expected)
        return this
    }

    fun showsExpenses(expected: String): IncomeStatementAssert {
        assertThat(statement.expenses).describedAs("expenses").isEqualTo(expected)
        return this
    }

    fun showsNet(expected: String): IncomeStatementAssert {
        assertThat(statement.net).describedAs("net").isEqualTo(expected)
        return this
    }
}

class CashflowAssert(private val months: List<CashflowView>) {

    fun forMonth(month: String): MonthAssert {
        val view = months.firstOrNull { it.month == month }
            ?: throw AssertionError("No cashflow row for $month — report covers $months")
        return MonthAssert(this, view)
    }

    class MonthAssert(private val report: CashflowAssert, private val view: CashflowView) {

        fun showsMoneyIn(expected: String): MonthAssert {
            assertThat(view.moneyIn).describedAs("%s money in", view.month).isEqualTo(expected)
            return this
        }

        fun showsMoneyOut(expected: String): MonthAssert {
            assertThat(view.moneyOut).describedAs("%s money out", view.month).isEqualTo(expected)
            return this
        }

        fun showsNet(expected: String): MonthAssert {
            assertThat(view.net).describedAs("%s net", view.month).isEqualTo(expected)
            return this
        }

        fun showsCumulative(expected: String): MonthAssert {
            assertThat(view.cumulative).describedAs("%s cumulative", view.month).isEqualTo(expected)
            return this
        }

        fun and(): CashflowAssert = report
    }
}

class NetWorthAssert(private val view: NetWorthView) {

    fun showsAssets(expected: String): NetWorthAssert {
        assertThat(view.assets).describedAs("assets").isEqualTo(expected)
        return this
    }

    fun showsLiabilities(expected: String): NetWorthAssert {
        assertThat(view.liabilities).describedAs("liabilities").isEqualTo(expected)
        return this
    }

    fun showsNetWorth(expected: String): NetWorthAssert {
        assertThat(view.netWorth).describedAs("net worth").isEqualTo(expected)
        return this
    }
}

class AllocationAssert(private val slices: List<AllocationView>) {

    /** Asserts the complete set and order of asset classes, largest value first. */
    fun showsClassesLargestFirst(vararg assetClasses: String): AllocationAssert {
        assertThat(slices.map { it.assetClass }).containsExactly(*assetClasses)
        return this
    }

    fun shows(assetClass: String, value: String, percentage: String): AllocationAssert {
        assertThat(slices).contains(AllocationView(assetClass, value, percentage))
        return this
    }
}
