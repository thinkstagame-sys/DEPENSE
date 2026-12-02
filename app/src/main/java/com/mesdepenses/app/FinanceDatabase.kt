package com.mesdepenses.app

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "transactions")
data class MoneyTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val amount: Double,
    val description: String,
    val category: String,
    val date: String,
    val repeat: String = "none"
)

@Entity(tableName = "debts")
data class Debt(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val person: String,
    val amount: Double,
    val direction: String,
    val dueDate: String,
    val note: String = "",
    val paid: Boolean = false
)

@Entity(tableName = "goals")
data class SavingsGoal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val target: Double,
    val saved: Double,
    val priority: String
)

@Entity(tableName = "shopping")
data class ShoppingItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val price: Double,
    val bought: Boolean = false
)

@Dao
interface FinanceDao {
    @Query("SELECT * FROM transactions ORDER BY date DESC, id DESC")
    fun transactions(): Flow<List<MoneyTransaction>>
    @Insert suspend fun addTransaction(item: MoneyTransaction)
    @Delete suspend fun deleteTransaction(item: MoneyTransaction)

    @Query("SELECT * FROM debts ORDER BY paid ASC, dueDate ASC")
    fun debts(): Flow<List<Debt>>
    @Insert suspend fun addDebt(item: Debt)
    @Update suspend fun updateDebt(item: Debt)
    @Delete suspend fun deleteDebt(item: Debt)

    @Query("SELECT * FROM goals ORDER BY id DESC")
    fun goals(): Flow<List<SavingsGoal>>
    @Insert suspend fun addGoal(item: SavingsGoal)
    @Update suspend fun updateGoal(item: SavingsGoal)
    @Delete suspend fun deleteGoal(item: SavingsGoal)

    @Query("SELECT * FROM shopping ORDER BY bought ASC, id DESC")
    fun shopping(): Flow<List<ShoppingItem>>
    @Insert suspend fun addShopping(item: ShoppingItem)
    @Update suspend fun updateShopping(item: ShoppingItem)
    @Delete suspend fun deleteShopping(item: ShoppingItem)
}

@Database(
    entities = [MoneyTransaction::class, Debt::class, SavingsGoal::class, ShoppingItem::class],
    version = 1,
    exportSchema = false
)
abstract class FinanceDatabase : RoomDatabase() {
    abstract fun dao(): FinanceDao
    companion object {
        @Volatile private var INSTANCE: FinanceDatabase? = null
        fun get(context: Context): FinanceDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FinanceDatabase::class.java,
                    "mes-depenses.db"
                ).build().also { INSTANCE = it }
            }
    }
}
