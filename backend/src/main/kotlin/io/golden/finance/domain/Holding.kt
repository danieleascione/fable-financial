package io.golden.finance.domain

/** Asset classes used for allocation analysis. Cash account balances map to CASH. */
enum class AssetClass {
    CASH,
    EQUITIES,
    BONDS,
    PROPERTY,
    CRYPTO,
}

/**
 * A non-cash asset the user owns — an index fund position, a property, a bond ladder.
 * Holdings carry their own asset class; cash is represented by account balances instead.
 */
data class Holding(
    val name: String,
    val assetClass: AssetClass,
    val value: Money,
)
