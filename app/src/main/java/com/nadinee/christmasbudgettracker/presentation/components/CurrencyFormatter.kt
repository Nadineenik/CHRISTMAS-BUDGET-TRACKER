package com.nadinee.christmasbudgettracker.presentation.components

import com.nadinee.christmasbudgettracker.domain.model.CurrencyOption
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

object CurrencyFormatter {
    fun formatCents(
        cents: Long,
        currency: CurrencyOption,
        includeMinusForNegative: Boolean = true
    ): String {
        val absValue = abs(cents) / 100.0
        val numberFormat = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        val prefix = if (cents < 0 && includeMinusForNegative) "-" else ""
        return "$prefix${currency.symbol}${numberFormat.format(absValue)}"
    }

    fun formatCompactCents(cents: Long, currency: CurrencyOption): String {
        val whole = abs(cents) / 100
        val remainder = abs(cents) % 100
        return if (remainder == 0L) {
            val numberFormat = NumberFormat.getNumberInstance(Locale.US).apply {
                minimumFractionDigits = 0
                maximumFractionDigits = 0
            }
            val prefix = if (cents < 0) "-" else ""
            "$prefix${currency.symbol}${numberFormat.format(whole)}"
        } else {
            formatCents(cents, currency)
        }
    }

    private val shortDateFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH)

    fun formatShortDate(epochMillis: Long): String {
        val date = Instant.ofEpochMilli(epochMillis).atZone(ZoneOffset.UTC).toLocalDate()
        return date.format(shortDateFormatter)
    }

    fun localDateToUtcMillis(date: LocalDate): Long =
        date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    fun utcMillisToLocalDate(epochMillis: Long): LocalDate =
        Instant.ofEpochMilli(epochMillis).atZone(ZoneOffset.UTC).toLocalDate()
}
