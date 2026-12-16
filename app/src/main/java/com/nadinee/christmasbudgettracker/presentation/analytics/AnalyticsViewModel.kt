package com.nadinee.christmasbudgettracker.presentation.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nadinee.christmasbudgettracker.domain.model.CurrencyOption
import com.nadinee.christmasbudgettracker.domain.model.ExpenseCategory
import com.nadinee.christmasbudgettracker.domain.repository.BudgetRepository
import com.nadinee.christmasbudgettracker.domain.util.BudgetCalculator
import com.nadinee.christmasbudgettracker.presentation.components.CurrencyFormatter
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import kotlin.math.roundToInt

data class CategoryBreakdownItem(
    val category: ExpenseCategory,
    val amountCents: Long,
    val sharePercent: Int,
    val itemCount: Int
)

data class DailySpendPoint(
    val date: LocalDate,
    val label: String,
    val amountCents: Long,
    val isPeak: Boolean
)

data class AnalyticsUiState(
    val plannedBudgetCents: Long = 150_000L,
    val actualSpentCents: Long = 0L,
    val remainingCents: Long = 150_000L,
    val utilizedPercent: Int = 0,
    val isOverBudget: Boolean = false,
    val currency: CurrencyOption = CurrencyOption.USD,
    val expenseCount: Int = 0,
    val averageExpenseCents: Long = 0L,
    val topCategory: CategoryBreakdownItem? = null,
    val daysUntilChristmas: Int = 1,
    val dailySafeToSpendCents: Long = 0L,
    val categories: List<CategoryBreakdownItem> = emptyList(),
    val maxCategoryCents: Long = 0L,
    val dailyTrend: List<DailySpendPoint> = emptyList(),
    val maxDailyCents: Long = 0L,
    val peakDay: DailySpendPoint? = null
)

class AnalyticsViewModel(
    repository: BudgetRepository
) : ViewModel() {

    val uiState: StateFlow<AnalyticsUiState> = combine(
        repository.observeBudget(),
        repository.observeExpenses()
    ) { budget, expenses ->
        val totalSpent = expenses.sumOf { it.amountCents }
        val remaining = BudgetCalculator.calculateRemainingCents(budget.totalAmountCents, totalSpent)
        val utilizedPct = BudgetCalculator.calculateUtilizedPercent(budget.totalAmountCents, totalSpent)

        val grouped = expenses.groupBy { it.category }
        val breakdown = ExpenseCategory.entries.map { cat ->
            val catExpenses = grouped[cat].orEmpty()
            val sum = catExpenses.sumOf { it.amountCents }
            val share = if (totalSpent > 0L) {
                ((sum.toDouble() / totalSpent.toDouble()) * 100.0).roundToInt()
            } else {
                0
            }
            CategoryBreakdownItem(
                category = cat,
                amountCents = sum,
                sharePercent = share,
                itemCount = catExpenses.size
            )
        }.sortedByDescending { it.amountCents }

        val dailyGroups = expenses
            .groupBy { CurrencyFormatter.utcMillisToLocalDate(it.dateMillis) }
            .entries
            .sortedBy { it.key }
            .takeLast(6)
        val rawMaxDaily = dailyGroups.maxOfOrNull { entry -> entry.value.sumOf { it.amountCents } } ?: 0L
        val dailyTrend = dailyGroups.map { (date, list) ->
            val sum = list.sumOf { it.amountCents }
            val millis = CurrencyFormatter.localDateToUtcMillis(date)
            DailySpendPoint(
                date = date,
                label = CurrencyFormatter.formatShortDate(millis),
                amountCents = sum,
                isPeak = rawMaxDaily > 0L && sum == rawMaxDaily
            )
        }
        val peakDay = dailyTrend.firstOrNull { it.isPeak }

        val averageCents = BudgetCalculator.calculateAverageExpenseCents(expenses)
        val topCat = breakdown.firstOrNull { it.amountCents > 0L }
        val daysLeft = BudgetCalculator.daysRemainingUntilChristmas(LocalDate.now())
        val dailySafeCents = BudgetCalculator.calculateDailySafeToSpendCents(remaining, daysLeft)

        AnalyticsUiState(
            plannedBudgetCents = budget.totalAmountCents,
            actualSpentCents = totalSpent,
            remainingCents = remaining,
            utilizedPercent = utilizedPct,
            isOverBudget = totalSpent > budget.totalAmountCents,
            currency = budget.currency,
            expenseCount = expenses.size,
            averageExpenseCents = averageCents,
            topCategory = topCat,
            daysUntilChristmas = daysLeft,
            dailySafeToSpendCents = dailySafeCents,
            categories = breakdown,
            maxCategoryCents = breakdown.maxOfOrNull { it.amountCents } ?: 0L,
            dailyTrend = dailyTrend,
            maxDailyCents = rawMaxDaily,
            peakDay = peakDay
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AnalyticsUiState()
    )

    companion object {
        fun factory(repository: BudgetRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    AnalyticsViewModel(repository) as T
            }
    }
}
