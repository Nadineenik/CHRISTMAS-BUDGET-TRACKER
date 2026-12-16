package com.nadinee.christmasbudgettracker.domain.util

import com.nadinee.christmasbudgettracker.domain.model.Expense
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt
import kotlin.math.roundToLong

object BudgetCalculator {
    fun calculateRemainingCents(totalBudgetCents: Long, totalSpentCents: Long): Long =
        totalBudgetCents - totalSpentCents

    fun calculateUtilizedPercent(totalBudgetCents: Long, totalSpentCents: Long): Int {
        if (totalBudgetCents <= 0L) return 0
        return ((totalSpentCents.toDouble() / totalBudgetCents.toDouble()) * 100.0).roundToInt()
    }

    fun calculateAverageExpenseCents(expenses: List<Expense>): Long {
        if (expenses.isEmpty()) return 0L
        val total = expenses.sumOf { it.amountCents }
        return (total.toDouble() / expenses.size.toDouble()).roundToLong()
    }

    fun daysRemainingUntilChristmas(today: LocalDate): Int {
        val targetChristmas = if (today.monthValue == 12 && today.dayOfMonth > 25) {
            LocalDate.of(today.year + 1, 12, 25)
        } else {
            LocalDate.of(today.year, 12, 25)
        }
        return (ChronoUnit.DAYS.between(today, targetChristmas).toInt() + 1).coerceAtLeast(1)
    }

    fun calculateDailySafeToSpendCents(remainingCents: Long, daysLeft: Int): Long {
        if (remainingCents <= 0L || daysLeft <= 0) return 0L
        return remainingCents / daysLeft
    }
}
