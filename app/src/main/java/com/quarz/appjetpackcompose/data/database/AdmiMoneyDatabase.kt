package com.quarz.appjetpackcompose.data.database

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.room.ColumnInfo
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.quarz.appjetpackcompose.data.converters.Converters
import com.quarz.appjetpackcompose.data.dao.MonthBalanceDao
import com.quarz.appjetpackcompose.data.dao.TransactionDao
import com.quarz.appjetpackcompose.data.entities.MonthBalanceEntity
import com.quarz.appjetpackcompose.data.entities.TransactionEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

@Database(
    entities = [TransactionEntity::class, MonthBalanceEntity::class],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AdmiMoneyDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun monthBalanceDao(): MonthBalanceDao

    companion object {
        @Volatile
        private var INSTANCE: AdmiMoneyDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AdmiMoneyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AdmiMoneyDatabase::class.java,
                    "admimoney_database"
                )
                    .addCallback(object : Callback() {
                        @RequiresApi(Build.VERSION_CODES.O)
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            scope.launch(Dispatchers.IO) {
                                val dao = getDatabase(context, scope).monthBalanceDao()
                                dao.insert(
                                    MonthBalanceEntity(
                                        periodmonth = 0,
                                        periodyear = 0,
                                        balance = 0.0,
                                        incomes = 0.0,
                                        expenses = 0.0,
                                        growth = 0.0,
                                        percentage = 0.0
                                    )
                                )
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

