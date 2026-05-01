// data/local/AppDatabase.kt
package com.budgetmate.plus.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.budgetmate.plus.data.local.dao.*
import com.budgetmate.plus.data.local.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [TransactionEntity::class, CategoryEntity::class,
        BudgetEntity::class, SavingsGoalEntity::class],
    version = 1, exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun budgetDao(): BudgetDao
    abstract fun savingsGoalDao(): SavingsGoalDao

    companion object {
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "budgetmate.db")
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            db.execSQL("INSERT INTO categories VALUES (1,'Alimentation','#4CAF50','🍔')")
                            db.execSQL("INSERT INTO categories VALUES (2,'Transport','#2196F3','🚗')")
                            db.execSQL("INSERT INTO categories VALUES (3,'Loisirs','#9C27B0','🎮')")
                            db.execSQL("INSERT INTO categories VALUES (4,'Santé','#F44336','💊')")
                            db.execSQL("INSERT INTO categories VALUES (5,'Salaire','#FF9800','💼')")
                            val now = System.currentTimeMillis()
                            val day = 86400000L
                            db.execSQL("INSERT INTO transactions VALUES (1,'Salaire mars',2500.0,'INCOME',5,${now - day*2},'Virement mensuel')")
                            db.execSQL("INSERT INTO transactions VALUES (2,'Courses Carrefour',85.5,'EXPENSE',1,${now - day},'Courses hebdo')")
                            db.execSQL("INSERT INTO transactions VALUES (3,'Essence',60.0,'EXPENSE',2,$now,'Plein de carburant')")
                            db.execSQL("INSERT INTO transactions VALUES (4,'Netflix',15.99,'EXPENSE',3,${now - day*3},'Abonnement')")
                            db.execSQL("INSERT INTO transactions VALUES (5,'Pharmacie',22.0,'EXPENSE',4,${now - day*4},'Médicaments')")
                            db.execSQL("INSERT INTO budgets VALUES (1,1,'${java.text.SimpleDateFormat("MM-yyyy").format(java.util.Date())}',400.0)")
                            db.execSQL("INSERT INTO budgets VALUES (2,2,'${java.text.SimpleDateFormat("MM-yyyy").format(java.util.Date())}',200.0)")
                            db.execSQL("INSERT INTO savings_goals VALUES (1,'Vacances été',1500.0,450.0,${now + day*90},0)")
                            db.execSQL("INSERT INTO savings_goals VALUES (2,'Nouveau laptop',1200.0,300.0,${now + day*60},0)")
                        }
                    }
                }).build()
    }
}