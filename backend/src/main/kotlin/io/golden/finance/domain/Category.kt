package io.golden.finance.domain

/**
 * What a transaction was for. Each category belongs to a [Kind], which is what the
 * reports care about: income and expenses appear on the income statement, transfers
 * between the user's own accounts appear on neither.
 */
enum class Category(val kind: Kind) {
    SALARY(Kind.INCOME),
    INTEREST(Kind.INCOME),
    OTHER_INCOME(Kind.INCOME),

    RENT(Kind.EXPENSE),
    GROCERIES(Kind.EXPENSE),
    UTILITIES(Kind.EXPENSE),
    TRANSPORT(Kind.EXPENSE),
    DINING(Kind.EXPENSE),
    SUBSCRIPTIONS(Kind.EXPENSE),
    OTHER_EXPENSE(Kind.EXPENSE),

    TRANSFER(Kind.TRANSFER);

    enum class Kind { INCOME, EXPENSE, TRANSFER }
}
