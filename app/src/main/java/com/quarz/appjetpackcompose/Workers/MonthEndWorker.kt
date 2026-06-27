package com.quarz.appjetpackcompose.Workers

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.quarz.appjetpackcompose.data.database.AdmiMoneyDatabase
import com.quarz.appjetpackcompose.data.repository.AdmiMoneyRepository
import com.quarz.appjetpackcompose.domain.model.BalanceByType
import com.quarz.appjetpackcompose.domain.model.MonthBalance
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

class MonthEndWorker(
    appContext: Context,
    params: WorkerParameters,

) : CoroutineWorker(appContext, params) {
    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun doWork(): Result {
        Log.d("Trabajo", "Se ejecuta el work")

        val db = AdmiMoneyDatabase.getDatabase(
            applicationContext,
            CoroutineScope(SupervisorJob())
        )

        val repository = AdmiMoneyRepository(
            db.transactionDao(),
            db.monthBalanceDao()
        )

        val now = LocalDate.now()
        val month = now.monthValue
        val year = now.year
        Log.d("BALANCE", "${month} - ${year}")

        val verifyBalancePeriod = repository.existBalancePeriod(month, year)

        if(verifyBalancePeriod != null){
            Log.d("BALANCE", "${month} - ${year} EXISTE!")
        }else{
            Log.d("BALANCE", "${month} - ${year} NO EXISTE!")


            val monthBalance = repository
                .getProBalance(month, year)
                .firstOrNull()

            Log.d("BALANCE", monthBalance.toString())

            monthBalance?.let {
                repository.insertMonthBalance(it)
            }

        }
        /*
        val verifyBalancePeriod = repository.existBalancePeriod(month, year)
        Log.d("BALANCE", "${verifyBalancePeriod}")
        if(!verifyBalancePeriod){


        }
         */
        scheduleNext()
        return Result.success()
    }




    @RequiresApi(Build.VERSION_CODES.O)
    private fun scheduleNext() {
        Log.d("Trabajo", getInitialDelay().toString())
        val request = OneTimeWorkRequestBuilder<MonthEndWorker>()
            .setInitialDelay(getInitialDelay(), TimeUnit.MILLISECONDS) // 🔥 prueba
            .build()

        WorkManager.getInstance(applicationContext).enqueueUniqueWork(
            "monthly_worker",
            ExistingWorkPolicy.KEEP,
            request
        )
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun getLastBalance(
        repository: AdmiMoneyRepository,
        month: Int,
        year: Int
    ): MonthBalance? {
        Log.d("Trabajo", "Mes: ${month}")
        Log.d("Trabajo", "Año: ${year}")
        return repository.getBalanceByMonth(month, year).firstOrNull()
    }

    private suspend fun getBalances(
        repository: AdmiMoneyRepository
    ): List<MonthBalance>? {
        return repository.getAllMonthBalance().firstOrNull()
    }

    companion object {
        // 👉 ESTA es la única función que llamas desde fuera
        fun start(context: Context) {
            val request = OneTimeWorkRequestBuilder<MonthEndWorker>()
                .setInitialDelay(10, TimeUnit.SECONDS) // prueba
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "monthly_worker",
                ExistingWorkPolicy.KEEP,
                request
            )
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun getInitialDelay(): Long {
        val now = LocalDateTime.now()
        val nextMonth = now
            .plusMonths(1)
            .withDayOfMonth(1)
            .withHour(0)
            .withMinute(0)
            .withSecond(0)
        return Duration.between(now, nextMonth).toMillis()
    }
}

