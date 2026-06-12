package io.golden.finance

import io.golden.finance.domain.Category
import io.golden.finance.domain.Money
import io.golden.finance.domain.Transaction
import java.time.LocalDate
import java.util.Currency

val GBP: Currency = Currency.getInstance("GBP")
val EUR: Currency = Currency.getInstance("EUR")

fun gbp(amount: String): Money = Money.of(amount, GBP)

fun transaction(date: String, description: String, amount: String, category: Category): Transaction =
    Transaction(LocalDate.parse(date), description, gbp(amount), category)
