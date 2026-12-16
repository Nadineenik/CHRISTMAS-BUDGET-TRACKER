package com.nadinee.christmasbudgettracker.data.preferences

import android.content.Context
import android.content.SharedPreferences
import com.nadinee.christmasbudgettracker.domain.model.Budget
import com.nadinee.christmasbudgettracker.domain.model.CurrencyOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class BudgetPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _budgetFlow = MutableStateFlow(readBudget())
    val budgetFlow: Flow<Budget> = _budgetFlow.asStateFlow()

    private fun readBudget(): Budget {
        val totalCents = prefs.getLong(KEY_TOTAL_BUDGET_CENTS, DEFAULT_BUDGET_CENTS)
        val currencyCode = prefs.getString(KEY_CURRENCY_CODE, CurrencyOption.USD.code)
            ?: CurrencyOption.USD.code
        return Budget(
            totalAmountCents = totalCents,
            currency = CurrencyOption.fromCode(currencyCode)
        )
    }

    fun updateBudget(totalAmountCents: Long, currency: CurrencyOption) {
        prefs.edit()
            .putLong(KEY_TOTAL_BUDGET_CENTS, totalAmountCents)
            .putString(KEY_CURRENCY_CODE, currency.code)
            .apply()
        _budgetFlow.value = Budget(totalAmountCents = totalAmountCents, currency = currency)
    }

    companion object {
        private const val PREFS_NAME = "christmas_budget_prefs"
        private const val KEY_TOTAL_BUDGET_CENTS = "total_budget_cents"
        private const val KEY_CURRENCY_CODE = "currency_code"
        private const val DEFAULT_BUDGET_CENTS = 150_000L
    }
}
