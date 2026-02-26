package com.marcus.planner.domain.model

import java.util.Calendar
import com.marcus.planner.data.database.PlannerActivityEntity
import com.marcus.planner.domain.utils.createCalendarFromTimeInMillis
import com.marcus.planner.domain.utils.toPlannerActivityDate
import com.marcus.planner.domain.utils.toPlannerActivityDatetime
import com.marcus.planner.domain.utils.toPlannerActivityTime

data class PlannerActivity  (
    val uuid: String,
    val name: String,
    val dateTime: Long,
    val isCompleted: Boolean
){
    private val datetimeCalendar: Calendar = createCalendarFromTimeInMillis(dateTime)
    val dateString: String = datetimeCalendar.toPlannerActivityDate()
    val timeString: String = datetimeCalendar.toPlannerActivityTime()
    val datetimeString: String = datetimeCalendar.toPlannerActivityDatetime()
}

fun PlannerActivity.toEntity(id: Int): PlannerActivityEntity =
    PlannerActivityEntity(id=id, uuid = this.uuid, name = this.name, isCompleted = this.isCompleted, dateTime = this.dateTime)
