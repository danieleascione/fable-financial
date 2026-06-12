package io.golden.finance.domain

/**
 * Assigns a [Category] to a transaction by matching keywords against its description.
 * Rules are evaluated in insertion order; the first match wins. Transactions that match
 * no rule fall back to OTHER_INCOME or OTHER_EXPENSE based on the sign of the amount.
 */
class Categoriser(private val keywordRules: Map<String, Category>) {

    companion object {
        fun withDefaultRules(): Categoriser = Categoriser(
            linkedMapOf(
                "SALARY" to Category.SALARY,
                "PAYROLL" to Category.SALARY,
                "INTEREST" to Category.INTEREST,
                "TRANSFER" to Category.TRANSFER,
                "RENT" to Category.RENT,
                "TESCO" to Category.GROCERIES,
                "SAINSBURY" to Category.GROCERIES,
                "WAITROSE" to Category.GROCERIES,
                "GROCER" to Category.GROCERIES,
                "ENERGY" to Category.UTILITIES,
                "WATER" to Category.UTILITIES,
                "BROADBAND" to Category.UTILITIES,
                "TFL" to Category.TRANSPORT,
                "TRAINLINE" to Category.TRANSPORT,
                "UBER" to Category.TRANSPORT,
                "RESTAURANT" to Category.DINING,
                "DELIVEROO" to Category.DINING,
                "NETFLIX" to Category.SUBSCRIPTIONS,
                "SPOTIFY" to Category.SUBSCRIPTIONS,
            )
        )
    }

    fun categorise(description: String, amount: Money): Category {
        val normalised = description.uppercase()
        for ((keyword, category) in keywordRules) {
            if (keyword in normalised) return category
        }
        return if (amount.isNegative) Category.OTHER_EXPENSE else Category.OTHER_INCOME
    }
}
