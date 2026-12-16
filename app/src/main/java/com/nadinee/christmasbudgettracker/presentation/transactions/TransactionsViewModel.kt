package com.nadinee.christmasbudgettracker.presentation.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nadinee.christmasbudgettracker.domain.model.CurrencyOption
import com.nadinee.christmasbudgettracker.domain.model.Expense
import com.nadinee.christmasbudgettracker.domain.model.ExpenseCategory
import com.nadinee.christmasbudgettracker.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TransactionsUiState(
    val selectedCategory: ExpenseCategory? = null,
    val expenses: List<Expense> = emptyList(),
    val currency: CurrencyOption = CurrencyOption.USD
)

class TransactionsViewModel(
    private val repository: BudgetRepository
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<ExpenseCategory?>(null)

    val uiState: StateFlow<TransactionsUiState> = combine(
        repository.observeExpenses(),
        repository.observeBudget(),
        selectedCategory
    ) { expenses, budget, filterCategory ->
        val filtered = if (filterCategory == null) {
            expenses
        } else {
            expenses.filter { it.category == filterCategory }
        }
        TransactionsUiState(
            selectedCategory = filterCategory,
            expenses = filtered,
            currency = budget.currency
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionsUiState()
    )

    fun selectCategory(category: ExpenseCategory?) {
        selectedCategory.value = category
    }

    fun deleteExpense(id: Long) {
        viewModelScope.launch {
            repository.deleteExpense(id)
        }
    }

    companion object {
        fun factory(repository: BudgetRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    TransactionsViewModel(repository) as T
            }
    }
}
