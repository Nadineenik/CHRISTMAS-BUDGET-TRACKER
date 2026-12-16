package com.nadinee.christmasbudgettracker

import com.nadinee.christmasbudgettracker.domain.model.Expense
import com.nadinee.christmasbudgettracker.domain.model.ExpenseCategory
import com.nadinee.christmasbudgettracker.domain.util.BudgetCalculator
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class BudgetCalculatorTest {

    @Test
    fun remainingCents_handlesUnderAndOverBudget() {
        assertEquals(63_000L, BudgetCalculator.calculateRemainingCents(150_000L, 87_000L))
        assertEquals(-12_500L, BudgetCalculator.calculateRemainingCents(100_000L, 112_500L))
    }

    @Test
    fun utilizedPercent_guardsZeroBudgetAndRoundsCorrectly() {
        assertEquals(0, BudgetCalculator.calculateUtilizedPercent(0L, 50_000L))
        assertEquals(58, BudgetCalculator.calculateUtilizedPercent(150_000L, 87_000L))
        assertEquals(125, BudgetCalculator.calculateUtilizedPercent(100_000L, 125_000L))
    }

    @Test
    fun averageExpenseCents_handlesEmptyAndRoundsNearestCent() {
        assertEquals(0L, BudgetCalculator.calculateAverageExpenseCents(emptyList()))

        val sample = listOf(
            Expense(1L, "Gift 1", 100L, ExpenseCategory.GIFTS, 0L),
            Expense(2L, "Gift 2", 200L, ExpenseCategory.GIFTS, 0L),
            Expense(3L, "Gift 3", 200L, ExpenseCategory.FOOD, 0L)
        )
        assertEquals(167L, BudgetCalculator.calculateAverageExpenseCents(sample))
    }

    @Test
    fun daysRemainingUntilChristmas_calculatesInclusiveCountdown() {
        assertEquals(10, BudgetCalculator.daysRemainingUntilChristmas(LocalDate.of(2026, 12, 16)))
        assertEquals(1, BudgetCalculator.daysRemainingUntilChristmas(LocalDate.of(2026, 12, 25)))
        assertEquals(365, BudgetCalculator.daysRemainingUntilChristmas(LocalDate.of(2026, 12, 26)))
    }

    @Test
    fun dailySafeToSpend_returnsZeroWhenOverBudget() {
        assertEquals(6_300L, BudgetCalculator.calculateDailySafeToSpendCents(63_000L, 10))
        assertEquals(0L, BudgetCalculator.calculateDailySafeToSpendCents(-5_000L, 10))
        assertEquals(0L, BudgetCalculator.calculateDailySafeToSpendCents(0L, 10))
    }
}
