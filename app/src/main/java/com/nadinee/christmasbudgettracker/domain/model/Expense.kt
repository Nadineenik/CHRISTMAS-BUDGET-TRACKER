package com.nadinee.christmasbudgettracker.domain.model

data class Expense(
    val id: Long = 0L,
    val title: String,
    val amountCents: Long,
    val category: ExpenseCategory,
    val dateMillis: Long,
    val note: String? = null
)
