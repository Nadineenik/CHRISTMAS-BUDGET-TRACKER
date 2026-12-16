package com.nadinee.christmasbudgettracker.presentation.addexpense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nadinee.christmasbudgettracker.domain.model.CurrencyOption
import com.nadinee.christmasbudgettracker.domain.model.Expense
import com.nadinee.christmasbudgettracker.domain.model.ExpenseCategory
import com.nadinee.christmasbudgettracker.domain.repository.BudgetRepository
import com.nadinee.christmasbudgettracker.presentation.components.CurrencyFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToLong

data class AddEditExpenseUiState(
    val expenseId: Long? = null,
    val amountInput: String = "",
    val titleInput: String = "",
    val category: ExpenseCategory = ExpenseCategory.GIFTS,
    val dateMillis: Long = CurrencyFormatter.localDateToUtcMillis(LocalDate.now()),
    val noteInput: String = "",
    val currency: CurrencyOption = CurrencyOption.USD,
    val amountError: String? = null,
    val titleError: String? = null
)

class AddEditExpenseViewModel(
    private val repository: BudgetRepository,
    private val editingExpenseId: Long?
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditExpenseUiState(expenseId = editingExpenseId))
    val uiState: StateFlow<AddEditExpenseUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val budget = repository.observeBudget().first()
            _uiState.update { it.copy(currency = budget.currency) }

            if (editingExpenseId != null && editingExpenseId > 0L) {
                repository.getExpenseById(editingExpenseId)?.let { existing ->
                    _uiState.update {
                        it.copy(
                            expenseId = existing.id,
                            amountInput = String.format(Locale.US, "%.2f", existing.amountCents / 100.0),
                            titleInput = existing.title,
                            category = existing.category,
                            dateMillis = existing.dateMillis,
                            noteInput = existing.note.orEmpty()
                        )
                    }
                }
            }
        }
    }

    fun onAmountChange(value: String) {
        _uiState.update { it.copy(amountInput = value, amountError = null) }
    }

    fun onTitleChange(value: String) {
        _uiState.update { it.copy(titleInput = value, titleError = null) }
    }

    fun onCategorySelect(category: ExpenseCategory) {
        _uiState.update { it.copy(category = category) }
    }

    fun onDateSelect(millis: Long) {
        _uiState.update { it.copy(dateMillis = millis) }
    }

    fun onNoteChange(value: String) {
        _uiState.update { it.copy(noteInput = value) }
    }

    fun saveExpense(onSuccess: () -> Unit) {
        val current = _uiState.value
        val parsedAmount = current.amountInput.replace(',', '.').toDoubleOrNull()
        var hasError = false

        if (parsedAmount == null || parsedAmount <= 0.0) {
            _uiState.update {
                it.copy(amountError = "Please enter an amount greater than ${current.currency.symbol}0.00")
            }
            hasError = true
        }

        val trimmedTitle = current.titleInput.trim()
        if (trimmedTitle.isEmpty()) {
            _uiState.update { it.copy(titleError = "Please enter a title") }
            hasError = true
        }

        if (hasError || parsedAmount == null) return

        val cents = (parsedAmount * 100.0).roundToLong()
        val expense = Expense(
            id = current.expenseId ?: 0L,
            title = trimmedTitle,
            amountCents = cents,
            category = current.category,
            dateMillis = current.dateMillis,
            note = current.noteInput.trim().ifEmpty { null }
        )

        viewModelScope.launch {
            if (expense.id > 0L) {
                repository.updateExpense(expense)
            } else {
                repository.insertExpense(expense)
            }
            onSuccess()
        }
    }

    companion object {
        fun factory(
            repository: BudgetRepository,
            editingExpenseId: Long?
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    AddEditExpenseViewModel(repository, editingExpenseId) as T
            }
    }
}
