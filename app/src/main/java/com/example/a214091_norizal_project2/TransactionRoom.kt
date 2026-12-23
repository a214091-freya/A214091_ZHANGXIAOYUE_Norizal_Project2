package com.example.a214091_norizal_project2

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// ================================================================
// Room（本地数据库）：保存“我自己的”交易记录，没网也能用
// ================================================================

// ===== Project 2：交易类型 =====
object TxType {
    const val TOPUP = "TOPUP"       // 充值：钱增加
    const val PAYMENT = "PAYMENT"   // 扫码付款：钱减少
    const val DONATION = "DONATION" // 捐款：钱减少
}

// 1. Entity：对应 Room 里的 "transactions" 表
@Entity(tableName = "transactions")
data class TopUpTransaction(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,                  // 自增主键：插入时传 0，Room 自动生成唯一编号
    val amount: Double,               // 金额（永远存正数）
    val method: String,               // 付款方式 / 商家名，例如 "Online Banking"、"Kedai Ali"
    val time: String = "",            // 交易时间
    val type: String = TxType.TOPUP   // Project 2：交易类型
)

// ===== Project 2：方便 UI 使用的小工具 =====
// 是不是“进账”（只有充值是进账）
val TopUpTransaction.isIncome: Boolean
    get() = type == TxType.TOPUP

// 带正负号的金额：充值为 +，付款和捐款为 -
val TopUpTransaction.signedAmount: Double
    get() = if (isIncome) amount else -amount

// 显示用的名字
val TopUpTransaction.typeLabel: String
    get() = when (type) {
        TxType.PAYMENT -> "Payment"
        TxType.DONATION -> "Donation"
        else -> "Top Up"
    }

// 2. DAO：定义对 transactions 表的增删查改
@Dao
interface TransactionDao {

    // 按 id 倒序返回所有交易，Flow 会在数据库变化时自动推送最新列表
    @Query("SELECT * FROM transactions ORDER BY id DESC")
    fun getAll(): Flow<List<TopUpTransaction>>

    // 插入一条交易记录，返回新生成的行 ID
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TopUpTransaction): Long

    @Update
    suspend fun update(transaction: TopUpTransaction)

    @Delete
    suspend fun delete(transaction: TopUpTransaction)
}

// 3. Room Database：单例模式，包含 TransactionDao
@Database(
    entities = [TopUpTransaction::class],
    version = 2,              // Project 2：表多了 type 列，所以版本号 1 → 2
    exportSchema = false
)
abstract class DaunPayDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: DaunPayDatabase? = null

        fun getDatabase(context: Context): DaunPayDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    DaunPayDatabase::class.java,
                    "daunpay_database"
                )
                    // Project 2：表结构变了，旧数据直接清空重建
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

// 4. Repository：连接 ViewModel 与 DAO，隔离数据源细节
class TransactionRepository(
    private val transactionDao: TransactionDao
) {
    val allTransactions: Flow<List<TopUpTransaction>> = transactionDao.getAll()

    suspend fun insert(transaction: TopUpTransaction): Long {
        return transactionDao.insert(transaction)
    }

    suspend fun update(transaction: TopUpTransaction) {
        transactionDao.update(transaction)
    }

    suspend fun delete(transaction: TopUpTransaction) {
        transactionDao.delete(transaction)
    }
}
