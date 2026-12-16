package com.nadinee.christmasbudgettracker.domain.repository

import com.nadinee.christmasbudgettracker.domain.model.Budget
import com.nadinee.christmasbudgettracker.domain.model.CurrencyOption
import com.nadinee.christmasbudgettracker.domain.model.Expense
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {
    fun observeExpenses(): Flow<List<Expense>>
    fun observeBudget(): Flow<Budget>
    suspend fun getExpenseById(id: Long): Expense?
    suspend fun insertExpense(expense: Expense): Long
    suspend fun updateExpense(expense: Expense)
    suspend fun deleteExpense(id: Long)
    suspend fun updateBudget(totalAmountCents: Long, currency: CurrencyOption)
}
