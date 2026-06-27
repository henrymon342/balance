package com.quarz.appjetpackcompose.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.quarz.appjetpackcompose.data.entities.MonthBalanceEntity
import com.quarz.appjetpackcompose.data.entities.TransactionEntity
import com.quarz.appjetpackcompose.domain.model.MonthBalance
import com.quarz.appjetpackcompose.domain.model.Transaction
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

@Dao
interface MonthBalanceDao {

    @Query("SELECT * FROM month_balance_table ORDER BY id DESC LIMIT 5")
    fun getLastFiveBalances(): Flow<List<MonthBalanceEntity>>

    @Query("SELECT * FROM month_balance_table ORDER BY id DESC")
    fun getAll(): Flow<List<MonthBalanceEntity>>

    @Query("""
    SELECT * FROM month_balance_table
    WHERE periodmonth = :month AND periodyear = :year
    LIMIT 1
""")
    fun getByMonth(month: Int, year: Int): Flow<MonthBalanceEntity?>

    @Query("""
    SELECT *
    FROM month_balance_table
    WHERE periodmonth = :month
    AND periodyear = :year
    LIMIT 1
""")
    suspend fun existBalancePeriod(month: Int, year: Int): MonthBalanceEntity?

    @Query(
        """
        SELECT * FROM transaction_table
        WHERE date BETWEEN :start AND :end
        ORDER BY date ASC
        """
    )
    suspend fun getBalanceByRange(
        start: LocalDateTime,
        end: LocalDateTime
    ): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(monthBalance: MonthBalanceEntity)

    @Update
    suspend fun update(monthBalance: MonthBalanceEntity)

    @Delete
    suspend fun delete(monthBalance: MonthBalanceEntity)
}