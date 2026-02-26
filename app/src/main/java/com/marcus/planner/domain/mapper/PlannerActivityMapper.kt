package com.marcus.planner.domain.mapper

import com.marcus.planner.data.database.PlannerActivityEntity
import com.marcus.planner.domain.model.PlannerActivity

fun PlannerActivityEntity.toDomain(): PlannerActivity = PlannerActivity(
    uuid = this.uuid,
    isCompleted = this.isCompleted,
    name = this.name,
    dateTime = this.dateTime
)