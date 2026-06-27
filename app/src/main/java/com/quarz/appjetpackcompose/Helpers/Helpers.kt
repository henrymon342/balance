package com.quarz.appjetpackcompose.Helpers

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.quarz.appjetpackcompose.Constants.CategoryConstants

import com.quarz.appjetpackcompose.domain.model.BalanceByType
import com.quarz.appjetpackcompose.domain.model.BalanceDateRange
import com.quarz.appjetpackcompose.domain.model.DateTimeRange
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters

data class DateRange(
    val start: LocalDateTime,
    val end: LocalDateTime
)

fun getIcon(name: String): ImageVector {
    return CategoryConstants.categoryIcons
        .firstOrNull { it.name == name }
        ?.icon
        ?: Icons.Default.Help
}

@RequiresApi(Build.VERSION_CODES.O)
fun getMonthRange(year: Int, month: Int): DateRange {
    val start = LocalDateTime.of(year, month, 1, 0, 0)
    val end = start.withDayOfMonth(start.toLocalDate().lengthOfMonth())
    return DateRange(start, end)
}

/*
fun List<BalanceByType>.sumByType(type: String): Double {
    return this
        .filter { it.type == type }
        .sumOf { it.total }
}
 */

fun calculatePercentage(current: Double, previous: Double): Double {
    return when {
        previous == 0.0 && current == 0.0 -> 0.0

        previous == 0.0 -> {
            when {
                current > 0 -> 100.0
                current < 0 -> -100.0
                else -> 0.0
            }
        }

        else -> ((current - previous) / kotlin.math.abs(previous)) * 100
    }
}

fun getAnaliticsPeriod(
    firstBalance: BalanceByType?,
    secondBalance: BalanceByType?
): BalanceDateRange? {
    var result =
        firstBalance?.balance?.let {
            BalanceDateRange(
            firstBalance.startDate,
            firstBalance.endDate,
                it,
            firstBalance.incomesTotalAmount,
            firstBalance.expensesTotalAmount,
            0.0,
            0.0
        )
        }
    if (secondBalance != null) {
        val crecimiento = firstBalance?.balance?.minus(secondBalance.balance!!)
        val porcentaje = firstBalance?.balance?.let {
            secondBalance.balance?.let { it1 ->
                calculatePercentage(
                    it,
                    it1
                )
            }
        }
        if (crecimiento != null) {
            result?.growth = crecimiento
        }
        if (porcentaje != null) {
            result?.percentage = porcentaje
        }
    }
    return result
}

@RequiresApi(Build.VERSION_CODES.O)
fun getLastFiveRanges(
    type: String
): List<DateTimeRange> {

    val now = LocalDate.now()

    return when (type) {

        "Semanal" -> {

            (0..4).map { index ->

                val weekStart = now
                    .minusWeeks(index.toLong())
                    .with(DayOfWeek.MONDAY)

                val weekEnd = weekStart
                    .plusDays(6)

                DateTimeRange(
                    start = weekStart.atStartOfDay(),
                    end = weekEnd.atTime(
                        23, 59, 59
                    )
                )
            }.reversed()
        }

        "Mensual" -> {

            (0..2).map { index ->

                val month = now.minusMonths(index.toLong())

                val start =
                    month.withDayOfMonth(1)

                val end =
                    month.with(
                        TemporalAdjusters.lastDayOfMonth()
                    )

                DateTimeRange(
                    start = start.atStartOfDay(),
                    end = end.atTime(
                        23, 59, 59
                    )
                )
            }.reversed()
        }

        "Anual" -> {

            (0..1).map { index ->

                val year =
                    now.minusYears(index.toLong())

                val start =
                    year.withDayOfYear(1)

                val end =
                    year.with(
                        TemporalAdjusters.lastDayOfYear()
                    )

                DateTimeRange(
                    start = start.atStartOfDay(),
                    end = end.atTime(
                        23, 59, 59
                    )
                )
            }.reversed()
        }

        else -> emptyList()
    }
}