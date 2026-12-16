package com.nadinee.christmasbudgettracker.data.repository

import com.nadinee.christmasbudgettracker.data.local.ExpenseDao
import com.nadinee.christmasbudgettracker.data.local.toDomain
import com.nadinee.christmasbudgettracker.data.local.toEntity
import com.nadinee.christmasbudgettracker.data.preferences.BudgetPreferences
import com.nadinee.christmasbudgettracker.domain.model.Budget
import com.nadinee.christmasbudgettracker.domain.model.CurrencyOption
import com.nadinee.christmasbudgettracker.domain.model.Expense
import com.nadinee.christmasbudgettracker.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BudgetRepositoryImpl(
    private val expenseDao: ExpenseDao,
    private val budgetPreferences: BudgetPreferences
) : BudgetRepository {

    override fun observeExpenses(): Flow<List<Expense>> =
        expenseDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeBudget(): Flow<Budget> = budgetPreferences.budgetFlow

    override suspend fun getExpenseById(id: Long): Expense? =
        expenseDao.getById(id)?.toDomain()

    override suspend fun insertExpense(expense: Expense): Long =
        expenseDao.insert(expense.toEntity())

    override suspend fun updateExpense(expense: Expense) =
        expenseDao.update(expense.toEntity())

    override suspend fun deleteExpense(id: Long) =
        expenseDao.deleteById(id)

    override suspend fun updateBudget(totalAmountCents: Long, currency: CurrencyOption) {
        budgetPreferences.updateBudget(totalAmountCents, currency)
    }
}
