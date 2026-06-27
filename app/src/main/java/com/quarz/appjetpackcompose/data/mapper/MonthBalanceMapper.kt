package com.quarz.appjetpackcompose.data.mapper

import com.quarz.appjetpackcompose.data.entities.MonthBalanceEntity
import com.quarz.appjetpackcompose.domain.model.MonthBalance

fun MonthBalanceEntity.toDomain(): MonthBalance {
    return MonthBalance(
        id = this.id,
        periodmonth = this.periodmonth,
        periodyear = this.periodyear,
        balance = this.balance,
        incomes = this.incomes,
        expenses = this.expenses,
        growth = this.growth,
        percentage = this.percentage
    )
}

fun MonthBalance.toEntity(): MonthBalanceEntity {
    return MonthBalanceEntity(
        id = this.id,
        periodmonth = this.periodmonth,
        periodyear = this.periodyear,
        balance = this.balance,
        incomes = this.incomes,
        expenses = this.expenses,
        growth = this.growth,
        percentage = this.percentage
    )
}

