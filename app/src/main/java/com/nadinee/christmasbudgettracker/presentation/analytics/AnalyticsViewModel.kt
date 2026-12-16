package com.nadinee.christmasbudgettracker.presentation.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nadinee.christmasbudgettracker.domain.model.CurrencyOption
import com.nadinee.christmasbudgettracker.domain.model.ExpenseCategory
import com.nadinee.christmasbudgettracker.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlin.math.roundToInt

data class CategoryBreakdownItem(
    val category: ExpenseCategory,
    val amountCents: Long,
    val sharePercent: Int
)

data class AnalyticsUiState(
    val plannedBudgetCents: Long = 150_000L,
    val actualSpentCents: Long = 0L,
    val remainingCents: Long = 150_000L,
    val utilizedPercent: Int = 0,
    val isOverBudget: Boolean = false,
    val currency: CurrencyOption = CurrencyOption.USD,
    val categories: List<CategoryBreakdownItem> = emptyList(),
    val maxCategoryCents: Long = 0L
)

class AnalyticsViewModel(
    repository: BudgetRepository
) : ViewModel() {

    val uiState: StateFlow<AnalyticsUiState> = combine(
        repository.observeBudget(),
        repository.observeExpenses()
    ) { budget, expenses ->
        val totalSpent = expenses.sumOf { it.amountCents }
        val remaining = budget.totalAmountCents - totalSpent
        val utilizedPct = if (budget.totalAmountCents > 0L) {
            ((totalSpent.toDouble() / budget.totalAmountCents.toDouble()) * 100.0).roundToInt()
        } else {
            0
        }

        val grouped = expenses.groupBy { it.category }
        val breakdown = ExpenseCategory.entries.map { cat ->
            val sum = grouped[cat]?.sumOf { it.amountCents } ?: 0L
            val share = if (totalSpent > 0L) {
                ((sum.toDouble() / totalSpent.toDouble()) * 100.0).roundToInt()
            } else {
                0
            }
            CategoryBreakdownItem(category = cat, amountCents = sum, sharePercent = share)
        }.sortedByDescending { it.amountCents }

        AnalyticsUiState(
            plannedBudgetCents = budget.totalAmountCents,
            actualSpentCents = totalSpent,
            remainingCents = remaining,
            utilizedPercent = utilizedPct,
            isOverBudget = totalSpent > budget.totalAmountCents,
            currency = budget.currency,
            categories = breakdown,
            maxCategoryCents = breakdown.maxOfOrNull { it.amountCents } ?: 0L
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
