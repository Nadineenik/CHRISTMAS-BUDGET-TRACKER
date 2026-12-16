package com.nadinee.christmasbudgettracker

import com.nadinee.christmasbudgettracker.domain.model.CurrencyOption
import com.nadinee.christmasbudgettracker.presentation.components.CurrencyFormatter
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class CurrencyFormatterTest {

    @Test
    fun formatCents_formatsMultipleCurrenciesAndNegatives() {
        assertEquals("$85.00", CurrencyFormatter.formatCents(8_500L, CurrencyOption.USD))
        assertEquals("€142.50", CurrencyFormatter.formatCents(14_250L, CurrencyOption.EUR))
        assertEquals("£48.00", CurrencyFormatter.formatCents(4_800L, CurrencyOption.GBP))
        assertEquals("₽1,500.00", CurrencyFormatter.formatCents(150_000L, CurrencyOption.RUB))
        assertEquals("-$50.00", CurrencyFormatter.formatCents(-5_000L, CurrencyOption.USD))
        assertEquals(
            "$50.00",
            CurrencyFormatter.formatCents(-5_000L, CurrencyOption.USD, includeMinusForNegative = false)
        )
    }

    @Test
    fun formatCompactCents_dropsTrailingZeroCentsOnlyWhenWhole() {
        assertEquals("$1,500", CurrencyFormatter.formatCompactCents(150_000L, CurrencyOption.USD))
        assertEquals("$142.50", CurrencyFormatter.formatCompactCents(14_250L, CurrencyOption.USD))
    }

    @Test
    fun utcDateConversions_roundTripAndFormatShortDate() {
        val date = LocalDate.of(2026, 12, 15)
        val millis = CurrencyFormatter.localDateToUtcMillis(date)
        assertEquals(date, CurrencyFormatter.utcMillisToLocalDate(millis))
        assertEquals("Dec 15", CurrencyFormatter.formatShortDate(millis))
    }
}
