package com.quarz.appjetpackcompose.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.quarz.appjetpackcompose.data.entities.TransactionEntity
import com.quarz.appjetpackcompose.domain.model.BalanceByType
import com.quarz.appjetpackcompose.domain.model.BalanceTotal
import com.quarz.appjetpackcompose.domain.model.SumModel
import com.quarz.appjetpackcompose.domain.model.Transaction
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transaction_table ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>?>

    @Query("""
    SELECT * 
    FROM transaction_table
    ORDER BY date DESC
    LIMIT 5
""") fun getLastFiveTransactions(): Flow<List<TransactionEntity>>

    @Query("""
    SELECT * FROM transaction_table
    WHERE date BETWEEN :startDate AND :endDate
    ORDER BY date DESC
""")
    fun getMonthlyTransactions(
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): Flow<List<TransactionEntity>>


    @Query("""
    SELECT *
    FROM transaction_table
    WHERE date BETWEEN :startDate AND :endDate
""")
    fun getTransactionsByRange(
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): Flow<List<TransactionEntity>>


    @Query("""
    SELECT type, SUM(amount) as total 
    FROM transaction_table
    WHERE date BETWEEN :startDate AND :endDate
    GROUP BY type
""")
    fun getBalanceGroupedByType(
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): Flow<List<SumModel>?>


    @Query("SELECT * FROM transaction_table WHERE id = :id")
    fun getTransaction(id: Long): Flow<TransactionEntity?>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(transactions: TransactionEntity)

    @Update(onConflict = OnConflictStrategy.ABORT)
    suspend fun updateTransaction(transactionEntity: TransactionEntity)

    @Delete()
    suspend fun deleteTransaction(transactionEntity: TransactionEntity)
}

