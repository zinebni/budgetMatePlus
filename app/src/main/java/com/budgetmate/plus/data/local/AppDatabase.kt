// data/local/AppDatabase.kt
package com.budgetmate.plus.data.local

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.budgetmate.plus.data.local.dao.*
import com.budgetmate.plus.data.local.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Database(
    entities = [TransactionEntity::class, CategoryEntity::class,
        BudgetEntity::class, SavingsGoalEntity::class],
    version = 5, // Nouvelle version pour forcer la remise à zéro
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun budgetDao(): BudgetDao
    abstract fun savingsGoalDao(): SavingsGoalDao

    companion object {
        private const val DB_NAME = "budgetmate_v5.db"

        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, DB_NAME)
                .fallbackToDestructiveMigration()
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                populateInitialData(db)
                            } catch (e: Exception) {
                                Log.e("AppDatabase", "Error populating data", e)
                            }
                        }
                    }
                }).build()

        private fun populateInitialData(db: SupportSQLiteDatabase) {
            // Catégories
            db.execSQL("INSERT INTO categories (id, name, colorHex, emoji) VALUES (1,'Alimentation','#4CAF50','🍔')")
            db.execSQL("INSERT INTO categories (id, name, colorHex, emoji) VALUES (2,'Transport','#2196F3','🚗')")
            db.execSQL("INSERT INTO categories (id, name, colorHex, emoji) VALUES (3,'Loisirs','#9C27B0','🎮')")
            db.execSQL("INSERT INTO categories (id, name, colorHex, emoji) VALUES (4,'Santé','#F44336','💊')")
            db.execSQL("INSERT INTO categories (id, name, colorHex, emoji) VALUES (5,'Salaire','#FF9800','💼')")
            
            val now = System.currentTimeMillis()
            val day = 86400000L
            val currentMonth = SimpleDateFormat("MM-yyyy", Locale.US).format(Date())

            // Transactions
            db.execSQL("INSERT INTO transactions (id, title, amount, type, categoryId, date, note) VALUES (1,'Salaire mars',2500.0,'INCOME',5,${now - day*2},'Virement mensuel')")
            db.execSQL("INSERT INTO transactions (id, title, amount, type, categoryId, date, note) VALUES (2,'Courses',85.5,'EXPENSE',1,${now - day},'Courses hebdo')")
            db.execSQL("INSERT INTO transactions (id, title, amount, type, categoryId, date, note) VALUES (3,'Essence',60.0,'EXPENSE',2,$now,'Plein')")
            db.execSQL("INSERT INTO transactions (id, title, amount, type, categoryId, date, note) VALUES (4,'Netflix',15.99,'EXPENSE',3,${now - day*3},'Loisirs')")
            
            // Budgets (Un budget pour Loisirs est inclus ici pour tester la synchro)
            db.execSQL("INSERT INTO budgets (categoryId, monthYear, limitAmount) VALUES (1,'$currentMonth',400.0)")
            db.execSQL("INSERT INTO budgets (categoryId, monthYear, limitAmount) VALUES (3,'$currentMonth',150.0)")
            
            // Épargne
            db.execSQL("INSERT INTO savings_goals (title, targetAmount, savedAmount, deadline, isCompleted) VALUES ('Vacances',1500.0,200.0,${now + day*90},0)")
        }
    }
}
