package com.nadinee.christmasbudgettracker.presentation.components

import com.nadinee.christmasbudgettracker.domain.model.CurrencyOption
import com.nadinee.christmasbudgettracker.domain.model.Expense
import java.util.Locale

object CsvExporter {
    fun buildExpensesCsv(expenses: List<Expense>, currency: CurrencyOption): String {
        val sb = StringBuilder()

        sb.append('\uFEFF')
        sb.append("Date,Title,Category,Amount,Currency,Note\r\n")

        expenses.forEach { expense ->
            val date = CurrencyFormatter.utcMillisToLocalDate(expense.dateMillis).toString()
            val title = escapeCsv(expense.title)
            val category = escapeCsv(expense.category.displayName)
            val amount = String.format(Locale.US, "%.2f", expense.amountCents / 100.0)
            val currencyCode = currency.code
            val note = escapeCsv(expense.note.orEmpty())

            sb.append(date)
                .append(',')
                .append(title)
                .append(',')
                .append(category)
                .append(',')
                .append(amount)
                .append(',')
                .append(currencyCode)
                .append(',')
                .append(note)
                .append("\r\n")
        }

        return sb.toString()
    }

    internal fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(',') ||
                value.contains('"') ||
                value.contains('\n') ||
                value.contains('\r')
        if (!needsQuotes) return value
        return "\"${value.replace("\"", "\"\"")}\""
    }
}
