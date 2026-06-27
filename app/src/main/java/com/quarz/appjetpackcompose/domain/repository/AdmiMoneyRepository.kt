package com.quarz.appjetpackcompose.domain.repository

import android.os.Build
import androidx.annotation.RequiresApi
import com.quarz.appjetpackcompose.data.entities.MonthBalanceEntity
import com.quarz.appjetpackcompose.domain.model.BalanceByType
import com.quarz.appjetpackcompose.domain.model.MonthBalance
import com.quarz.appjetpackcompose.domain.model.SumModel
import com.quarz.appjetpackcompose.domain.model.Transaction
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

interface AdmiMoneyRepository {
    fun getAllTransactions(): Flow<List<Transaction>?>

    fun getLastFiveTransactions(): Flow<List<Transaction>>

    fun getMonthlyTransactions(
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): Flow<List<Transaction>>

    /*
    fun getBalanceGroupedByType(
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): Flow<List<BalanceByType>?>

    fun getProBalance(
        month: Int,
        year: Int
    ): Flow<MonthBalance>
     */

    fun getTransactionById(id: Long): Flow<Transaction?>

    suspend fun insertTransaction(transaction: Transaction)

    suspend fun updateTransaction(transaction: Transaction)

    suspend fun deleteTransaction(transaction: Transaction)

    //////////////////////////////////  monthBalance

    fun getLastFiveBalances(): Flow<List<MonthBalance>>
    fun getAllMonthBalance(): Flow<List<MonthBalance>>
    fun getBalanceByMonth(month: Int, year: Int): Flow<MonthBalance?>
    suspend fun existBalancePeriod(month: Int, year: Int): MonthBalance?
    suspend fun insertMonthBalance(monthBalance: MonthBalance)
    suspend fun updateMonthBalance(monthBalance: MonthBalance)
    suspend fun deleteMonthBalance(monthBalance: MonthBalance)

    suspend fun getBalanceByRange(
        start: LocalDateTime,
        end: LocalDateTime
    ): Flow<BalanceByType>

    suspend fun getLastBalanceByPeriod(
        type: String,
        date: LocalDateTime
    ): Flow<Double>

    fun getBalanceGroupedByType(
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): Flow<List<SumModel>?>

    fun getProBalance(
        month: Int,
        year: Int
    ): Flow<MonthBalance>

    suspend fun getDataBalance(start: LocalDateTime, end: LocalDateTime): Flow<BalanceByType>
}

