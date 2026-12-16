package com.nadinee.christmasbudgettracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.nadinee.christmasbudgettracker.domain.model.ExpenseCategory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneOffset

@Database(
    entities = [ExpenseEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ExpenseDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile
        private var INSTANCE: ExpenseDatabase? = null

        fun getInstance(context: Context): ExpenseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ExpenseDatabase::class.java,
                    "christmas_budget_db"
                )
                    .addCallback(SeedCallback(context.applicationContext))
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }

    private class SeedCallback(private val appContext: Context) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                val dao = getInstance(appContext).expenseDao()
                val seedExpenses = listOf(
                    ExpenseEntity(
                        title = "Cashmere Scarf for Mom",
                        amountCents = 8_500L,
                        category = ExpenseCategory.GIFTS.name,
                        dateMillis = utcMillis(2026, 12, 14),
                        note = "Wrapped in emerald ribbon with gift tag"
                    ),
                    ExpenseEntity(
                        title = "Nordmann Fir Tree & Lights",
                        amountCents = 14_250L,
                        category = ExpenseCategory.DECORATIONS.name,
                        dateMillis = utcMillis(2026, 12, 13),
                        note = "7ft tree from local market + warm white LEDs"
                    ),
                    ExpenseEntity(
                        title = "Artisan Gingerbread & Cocoa",
                        amountCents = 4_800L,
                        category = ExpenseCategory.FOOD.name,
                        dateMillis = utcMillis(2026, 12, 12),
                        note = null
                    ),
                    ExpenseEntity(
                        title = "Train Tickets to Vermont",
                        amountCents = 29_000L,
                        category = ExpenseCategory.TRAVEL.name,
                        dateMillis = utcMillis(2026, 12, 10),
                        note = "Round-trip holiday express"
                    ),
                    ExpenseEntity(
                        title = "Nutcracker Ballet Tickets",
                        amountCents = 18_000L,
                        category = ExpenseCategory.ENTERTAINMENT.name,
                        dateMillis = utcMillis(2026, 12, 8),
                        note = "2 matinee seats"
                    ),
                    ExpenseEntity(
                        title = "Holiday Wrapping & Ribbons",
                        amountCents = 12_450L,
                        category = ExpenseCategory.OTHER.name,
                        dateMillis = utcMillis(2026, 12, 6),
                        note = null
                    )
                )
                seedExpenses.forEach { dao.insert(it) }
            }
        }

        private fun utcMillis(year: Int, month: Int, day: Int): Long =
            LocalDate.of(year, month, day)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
    }
}
