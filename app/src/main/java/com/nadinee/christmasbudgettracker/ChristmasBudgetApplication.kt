package com.nadinee.christmasbudgettracker

import android.app.Application
import com.nadinee.christmasbudgettracker.data.local.ExpenseDatabase
import com.nadinee.christmasbudgettracker.data.preferences.BudgetPreferences
import com.nadinee.christmasbudgettracker.data.repository.BudgetRepositoryImpl
import com.nadinee.christmasbudgettracker.domain.repository.BudgetRepository

class ChristmasBudgetApplication : Application() {
    val repository: BudgetRepository by lazy {
        val database = ExpenseDatabase.getInstance(this)
        val preferences = BudgetPreferences(this)
        BudgetRepositoryImpl(
            expenseDao = database.expenseDao(),
            budgetPreferences = preferences
        )
    }
}
