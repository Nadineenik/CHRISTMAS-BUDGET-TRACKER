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

enum class ExpenseSortOrder(val shortLabel: String, val fullLabel: String) {
    NEWEST("Newest", "Newest first"),
    HIGHEST("Highest", "Highest first"),
    LOWEST("Lowest", "Lowest first")
}

data class TransactionsUiState(
    val selectedCategory: ExpenseCategory? = null,
    val searchQuery: String = "",
    val sortOrder: ExpenseSortOrder = ExpenseSortOrder.NEWEST,
    val expenses: List<Expense> = emptyList(),
    val filteredTotalCents: Long = 0L,
    val currency: CurrencyOption = CurrencyOption.USD
)

class TransactionsViewModel(
    private val repository: BudgetRepository
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<ExpenseCategory?>(null)
    private val searchQuery = MutableStateFlow("")
    private val sortOrder = MutableStateFlow(ExpenseSortOrder.NEWEST)

    val uiState: StateFlow<TransactionsUiState> = combine(
        repository.observeExpenses(),
        repository.observeBudget(),
        selectedCategory,
        searchQuery,
        sortOrder
    ) { expenses, budget, filterCategory, query, sort ->
        val normalizedQuery = query.trim().lowercase()
        val filtered = expenses.filter { item ->
            val matchesCategory = filterCategory == null || item.category == filterCategory
            if (!matchesCategory) return@filter false
            if (normalizedQuery.isEmpty()) return@filter true
            item.title.lowercase().contains(normalizedQuery) ||
                    (item.note?.lowercase()?.contains(normalizedQuery) == true)
        }

        val sorted = when (sort) {
            ExpenseSortOrder.NEWEST -> filtered
            ExpenseSortOrder.HIGHEST -> filtered.sortedWith(
                compareByDescending<Expense> { it.amountCents }
                    .thenByDescending { it.dateMillis }
            )
            ExpenseSortOrder.LOWEST -> filtered.sortedWith(
                compareBy<Expense> { it.amountCents }
                    .thenByDescending { it.dateMillis }
            )
        }

        TransactionsUiState(
            selectedCategory = filterCategory,
            searchQuery = query,
            sortOrder = sort,
            expenses = sorted,
            filteredTotalCents = sorted.sumOf { it.amountCents },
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

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun selectSortOrder(order: ExpenseSortOrder) {
        sortOrder.value = order
    }

    fun clearFilters() {
        selectedCategory.value = null
        searchQuery.value = ""
    }

    fun deleteExpense(id: Long) {
        viewModelScope.launch {
            repository.deleteExpense(id)
        }
    }

    fun restoreExpense(expense: Expense) {
        viewModelScope.launch {
            repository.insertExpense(expense)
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
