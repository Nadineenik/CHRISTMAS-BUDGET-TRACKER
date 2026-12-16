package com.nadinee.christmasbudgettracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nadinee.christmasbudgettracker.domain.model.Expense
import com.nadinee.christmasbudgettracker.domain.model.ExpenseCategory

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val amountCents: Long,
    val category: String,
    val dateMillis: Long,
    val note: String?
)

fun ExpenseEntity.toDomain(): Expense = Expense(
    id = id,
    title = title,
    amountCents = amountCents,
    category = runCatching { ExpenseCategory.valueOf(category) }.getOrDefault(ExpenseCategory.OTHER),
    dateMillis = dateMillis,
    note = note
)

fun Expense.toEntity(): ExpenseEntity = ExpenseEntity(
    id = id,
    title = title,
    amountCents = amountCents,
    category = category.name,
    dateMillis = dateMillis,
    note = note
)
