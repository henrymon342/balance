package com.quarz.appjetpackcompose.data.repository

import android.os.Build
import androidx.annotation.RequiresApi
import com.quarz.appjetpackcompose.Helpers.calculatePercentage
import com.quarz.appjetpackcompose.Helpers.getMonthRange
import com.quarz.appjetpackcompose.data.dao.MonthBalanceDao
import com.quarz.appjetpackcompose.data.dao.TransactionDao
import com.quarz.appjetpackcompose.data.mapper.toDomain
import com.quarz.appjetpackcompose.data.mapper.toEntity
import com.quarz.appjetpackcompose.domain.model.BalanceByType
import com.quarz.appjetpackcompose.domain.model.BalanceDateRange
import com.quarz.appjetpackcompose.domain.model.MonthBalance
import com.quarz.appjetpackcompose.domain.model.SumModel
import com.quarz.appjetpackcompose.domain.model.Transaction
import com.quarz.appjetpackcompose.domain.repository.AdmiMoneyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.count
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.forEach
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime

class AdmiMoneyRepository(
    private val transactionDao: TransactionDao,
    private val monthBalanceDao: MonthBalanceDao
) : AdmiMoneyRepository {
    override fun getAllTransactions(): Flow<List<Transaction>?> {
        return transactionDao.getAllTransactions().map { list -> list?.map { it.toDomain() } }
    }

    override fun getLastFiveTransactions(): Flow<List<Transaction>> {
        return transactionDao.getLastFiveTransactions().map { list -> list.map { it.toDomain() } }
    }

    override fun getMonthlyTransactions(
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): Flow<List<Transaction>> {
        return transactionDao.getMonthlyTransactions(
            startDate,
            endDate
        ).map { list -> list!!.map { it.toDomain() } }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun getDataBalance(
        start: LocalDateTime,
        end: LocalDateTime
    ): Flow<BalanceByType> {
        val transactions = transactionDao.getTransactionsByRange(start, end)
            .map { list -> list!!.map { it.toDomain() } }.first()
        val incomes =
            transactions.filter {
                it.type == "Ingreso"
            }
        val expenses =
            transactions.filter {
                it.type == "Egreso"
            }
        val incomesTotalAmount =
            incomes.sumOf {
                it.amount
            }
        val expensesTotalAmount =
            expenses.sumOf {
                it.amount
            }

        val balance = incomesTotalAmount - expensesTotalAmount
        val currentDate = start.minusMonths(1)
        val beforeMonth = currentDate.month.value
        val beforeYear = currentDate.year
        val beforeBalance = getBalanceByMonth(beforeMonth, beforeYear).first()


        return flowOf( BalanceByType(
            startDate = start,
            endDate = end,
            incomes = incomes,
            expenses = expenses,
            incomesTotalAmount = incomesTotalAmount,
            expensesTotalAmount = expensesTotalAmount,
            growth = calculatePercentage(balance, beforeBalance?.balance?:0.0),
            balance = balance
            )
        )
    }


    override fun getBalanceGroupedByType(
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): Flow<List<SumModel>?> {
        return transactionDao.getBalanceGroupedByType(startDate, endDate)
    }


    @RequiresApi(Build.VERSION_CODES.O)
    override fun getProBalance(
        month: Int,
        year: Int
    ): Flow<MonthBalance> {
        if (month !in 1..12) {
            return flowOf(
                MonthBalance(
                    periodyear = year,
                    periodmonth = month,
                    balance = 0.0,
                    incomes = 0.0,
                    expenses = 0.0,
                    growth = 0.0,
                    percentage = 0.0
                )
            )
        }
        val currentRange = getMonthRange(year, month)
        val previousDate = currentRange.start.minusMonths(1)
        val previousRange = getMonthRange(previousDate.year, previousDate.monthValue)

        return combine(
            getBalanceGroupedByType(currentRange.start, currentRange.end),
            getBalanceGroupedByType(previousRange.start, previousRange.end)
        ) { current, previous ->

            val incomesCurrent = current
                ?.filter { it.type == "Ingreso" }
                ?.sumOf { it.total }
                ?: 0.0
            val expensesCurrent = current
                ?.filter { it.type == "Egreso" }
                ?.sumOf { it.total }
                ?: 0.0

            val incomesPrevious = previous
                ?.filter { it.type == "Ingreso" }
                ?.sumOf { it.total }
                ?: 0.0

            val expensesPrevious = previous
                ?.filter { it.type == "Egreso" }
                ?.sumOf { it.total }
                ?: 0.0

            val balanceCurrent = incomesCurrent - expensesCurrent
            val balancePrevious = incomesPrevious - expensesPrevious
            val growth = balanceCurrent - balancePrevious
            val percentage = calculatePercentage(growth, balancePrevious)
            MonthBalance(
                periodyear = year,
                periodmonth = month,
                balance = balanceCurrent,
                incomes = incomesCurrent,
                expenses = expensesCurrent,
                growth = growth,
                percentage = percentage
            )
        }
    }


    override fun getTransactionById(id: Long): Flow<Transaction?> {
        return transactionDao.getTransaction(id).map { it?.toDomain() }
    }

    override suspend fun insertTransaction(transaction: Transaction) {
        return transactionDao.insert(transaction.toEntity())
    }

    override suspend fun updateTransaction(transaction: Transaction) {
        return transactionDao.updateTransaction(transaction.toEntity())
    }

    override suspend fun deleteTransaction(transaction: Transaction) {
        return transactionDao.deleteTransaction(transaction.toEntity())
    }

    //////////////////////////////////  monthBalance

    override fun getLastFiveBalances(): Flow<List<MonthBalance>> {
        return monthBalanceDao.getLastFiveBalances().map { list -> list.map { it.toDomain() } }
    }

    override fun getAllMonthBalance(): Flow<List<MonthBalance>> {
        return monthBalanceDao.getAll().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun existBalancePeriod(month: Int, year: Int): MonthBalance? {
        return monthBalanceDao.existBalancePeriod(month, year)?.toDomain()
    }

    override fun getBalanceByMonth(month: Int, year: Int): Flow<MonthBalance?> {
        return monthBalanceDao.getByMonth(month, year).map { it?.toDomain() }
    }

    override suspend fun insertMonthBalance(monthBalance: MonthBalance) {
        return monthBalanceDao.insert(monthBalance.toEntity())
    }

    override suspend fun updateMonthBalance(monthBalance: MonthBalance) {
        return monthBalanceDao.update(monthBalance.toEntity())
    }

    override suspend fun deleteMonthBalance(monthBalance: MonthBalance) {
        return monthBalanceDao.delete(monthBalance.toEntity())
    }

    override suspend fun getBalanceByRange(
        start: LocalDateTime,
        end: LocalDateTime
    ): Flow<BalanceByType> {

        return transactionDao
            .getTransactionsByRange(start, end)
            .map { entities ->

                val transactions =
                    entities.map {
                        it.toDomain()
                    }

                val incomes =
                    transactions.filter {
                        it.type == "Ingreso"
                    }

                val expenses =
                    transactions.filter {
                        it.type == "Egreso"
                    }

                val incomesTotalAmount =
                    incomes.sumOf {
                        it.amount
                    }

                val expensesTotalAmount =
                    expenses.sumOf {
                        it.amount
                    }

                val balance =
                    incomesTotalAmount - expensesTotalAmount

                BalanceByType(
                    startDate = start,
                    endDate = end,
                    incomes = incomes,
                    expenses = expenses,
                    incomesTotalAmount = incomesTotalAmount,
                    expensesTotalAmount = expensesTotalAmount,
                    balance = balance
                )
            }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun getLastBalanceByPeriod(
        type: String,
        date: LocalDateTime
    ): Flow<Double> {

        val startDate = when (type) {
            "Semanal" -> date.minusWeeks(1)
            "Mensual" -> date.minusMonths(1)
            "Anual" -> date.minusYears(1)
            else -> date
        }

        return transactionDao
            .getTransactionsByRange(startDate, date)
            .map { transactions ->

                val incomesTotalAmount = transactions
                    .filter { it.type == "Ingreso" }
                    .sumOf { it.amount }

                val expensesTotalAmount = transactions
                    .filter { it.type == "Egreso" }
                    .sumOf { it.amount }

                incomesTotalAmount - expensesTotalAmount
            }
    }
}