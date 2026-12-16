package com.nadinee.christmasbudgettracker.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nadinee.christmasbudgettracker.domain.model.CurrencyOption
import com.nadinee.christmasbudgettracker.domain.model.Expense
import com.nadinee.christmasbudgettracker.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlin.math.roundToInt

data class DashboardUiState(
    val totalBudgetCents: Long = 150_000L,
    val totalSpentCents: Long = 0L,
    val remainingCents: Long = 150_000L,
    val usedPercent: Int = 0,
    val isOverBudget: Boolean = false,
    val currency: CurrencyOption = CurrencyOption.USD,
    val recentExpenses: List<Expense> = emptyList()
)

class DashboardViewModel(
    repository: BudgetRepository
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.observeBudget(),
        repository.observeExpenses()
    ) { budget, expenses ->
        val spent = expenses.sumOf { it.amountCents }
        val remaining = budget.totalAmountCents - spent
        val pct = if (budget.totalAmountCents > 0L) {
            ((spent.toDouble() / budget.totalAmountCents.toDouble()) * 100.0).roundToInt()
        } else {
            0
        }
        DashboardUiState(
            totalBudgetCents = budget.totalAmountCents,
            totalSpentCents = spent,
            remainingCents = remaining,
            usedPercent = pct,
            isOverBudget = spent > budget.totalAmountCents,
            currency = budget.currency,
            recentExpenses = expenses.take(4)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    companion object {
        fun factory(repository: BudgetRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    DashboardViewModel(repository) as T
            }
    }
}
