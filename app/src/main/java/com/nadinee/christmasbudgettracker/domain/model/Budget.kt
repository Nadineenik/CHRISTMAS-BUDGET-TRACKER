package com.nadinee.christmasbudgettracker.domain.model

enum class CurrencyOption(val code: String, val symbol: String) {
    USD("USD", "$"),
    EUR("EUR", "€"),
    GBP("GBP", "£"),
    RUB("RUB", "₽");

    companion object {
        fun fromCode(code: String): CurrencyOption =
            entries.firstOrNull { it.code == code } ?: USD
    }
}

data class Budget(
    val totalAmountCents: Long = 150_000L,
    val currency: CurrencyOption = CurrencyOption.USD
)
