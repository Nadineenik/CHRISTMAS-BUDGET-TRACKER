package com.nadinee.christmasbudgettracker.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nadinee.christmasbudgettracker.domain.model.CurrencyOption
import com.nadinee.christmasbudgettracker.domain.model.Expense
import com.nadinee.christmasbudgettracker.domain.repository.BudgetRepository
import com.nadinee.christmasbudgettracker.presentation.components.CsvExporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToLong

data class BudgetSettingsUiState(
    val budgetInput: String = "1500.00",
    val selectedCurrency: CurrencyOption = CurrencyOption.USD,
    val currentlySpentCents: Long = 0L,
    val previewRemainingCents: Long = 150_000L,
    val expenseCount: Int = 0,
    val budgetError: String? = null
)

class BudgetSettingsViewModel(
    private val repository: BudgetRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BudgetSettingsUiState())
    val uiState: StateFlow<BudgetSettingsUiState> = _uiState.asStateFlow()

    private var cachedExpenses: List<Expense> = emptyList()

    init {
        viewModelScope.launch {
            repository.observeBudget().collect { budget ->
                _uiState.update { current ->
                    current.copy(
                        budgetInput = String.format(Locale.US, "%.2f", budget.totalAmountCents / 100.0),
                        selectedCurrency = budget.currency,
                        previewRemainingCents = budget.totalAmountCents - current.currentlySpentCents
                    )
                }
            }
        }

        viewModelScope.launch {
            repository.observeExpenses().collect { expenses ->
                cachedExpenses = expenses
                val spent = expenses.sumOf { it.amountCents }
                _uiState.update { current ->
                    val draftCents = parseCents(current.budgetInput) ?: 0L
                    current.copy(
                        currentlySpentCents = spent,
                        previewRemainingCents = draftCents - spent,
                        expenseCount = expenses.size
                    )
                }
            }
        }
    }

    fun onBudgetInputChange(value: String) {
        _uiState.update { current ->
            val draftCents = parseCents(value)
            current.copy(
                budgetInput = value,
                budgetError = null,
                previewRemainingCents = if (draftCents != null) {
                    draftCents - current.currentlySpentCents
                } else {
                    current.previewRemainingCents
                }
            )
        }
    }

    fun onCurrencySelect(currency: CurrencyOption) {
        _uiState.update { it.copy(selectedCurrency = currency) }
    }

    fun buildCsvContent(): String =
        CsvExporter.buildExpensesCsv(
            expenses = cachedExpenses,
            currency = _uiState.value.selectedCurrency
        )

    fun saveBudget(onSaved: () -> Unit) {
        val current = _uiState.value
        val cents = parseCents(current.budgetInput)
        if (cents == null || cents < 100L) {
            _uiState.update { it.copy(budgetError = "Please enter a budget of at least 1.00") }
            return
        }

        viewModelScope.launch {
            repository.updateBudget(cents, current.selectedCurrency)
            onSaved()
        }
    }

    private fun parseCents(input: String): Long? {
        val parsed = input.replace(',', '.').toDoubleOrNull() ?: return null
        if (parsed < 0.0) return null
        return (parsed * 100.0).roundToLong()
    }

    companion object {
        fun factory(repository: BudgetRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    BudgetSettingsViewModel(repository) as T
            }
    }
}
