package com.nadinee.christmasbudgettracker

import com.nadinee.christmasbudgettracker.domain.model.CurrencyOption
import com.nadinee.christmasbudgettracker.domain.model.Expense
import com.nadinee.christmasbudgettracker.domain.model.ExpenseCategory
import com.nadinee.christmasbudgettracker.presentation.components.CsvExporter
import com.nadinee.christmasbudgettracker.presentation.components.CurrencyFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CsvExporterTest {

    @Test
    fun escapeCsv_quotesCommasQuotesAndNewlines() {
        assertEquals("Plain", CsvExporter.escapeCsv("Plain"))
        assertEquals("\"Scarf, Red\"", CsvExporter.escapeCsv("Scarf, Red"))
        assertEquals("\"Gift \"\"VIP\"\"\"", CsvExporter.escapeCsv("Gift \"VIP\""))
        assertEquals("\"Line1\nLine2\"", CsvExporter.escapeCsv("Line1\nLine2"))
    }

    @Test
    fun buildExpensesCsv_includesUtf8BomHeaderAndFormattedRows() {
        val dateMillis = CurrencyFormatter.localDateToUtcMillis(LocalDate.of(2026, 12, 14))
        val expenses = listOf(
            Expense(
                id = 1L,
                title = "Cashmere Scarf, Mom",
                amountCents = 8_500L,
                category = ExpenseCategory.GIFTS,
                dateMillis = dateMillis,
                note = "Wrapped in \"gold\" paper"
            ),
            Expense(
                id = 2L,
                title = "Gingerbread",
                amountCents = 4_800L,
                category = ExpenseCategory.FOOD,
                dateMillis = dateMillis,
                note = null
            )
        )

        val csv = CsvExporter.buildExpensesCsv(expenses, CurrencyOption.USD)
        assertTrue(csv.startsWith("\uFEFFDate,Title,Category,Amount,Currency,Note\r\n"))
        assertTrue(
            csv.contains("2026-12-14,\"Cashmere Scarf, Mom\",Gifts,85.00,USD,\"Wrapped in \"\"gold\"\" paper\"\r\n")
        )
        assertTrue(csv.contains("2026-12-14,Gingerbread,Food,48.00,USD,\r\n"))
    }
}
