package com.marcus.planner.domain.utils

import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Locale

private val sdfPlannerActivityDatetime = SimpleDateFormat("EEE dd'\n'HH:mm", Locale("pt", "BR"))
private val sdfPlannerActivityDate = SimpleDateFormat("dd 'de' MMMM", Locale("pt", "BR"))
private val sdfPlannerActivityTime = SimpleDateFormat("HH:mm", Locale("pt", "BR"))

fun createCalendarFromTimeInMillis(timeInMillis: Long): Calendar{
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = timeInMillis
    return calendar
}

fun Calendar.toPlannerActivityDatetime(): String =
    sdfPlannerActivityDatetime.format(this.time)

fun Calendar.toPlannerActivityDate(): String =
    sdfPlannerActivityDate.format(this.time)

fun Calendar.toPlannerActivityTime(): String =
    sdfPlannerActivityTime.format(this.time)