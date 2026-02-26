package com.marcus.planner.data.database

import androidx.room.Database
import androidx.room.RoomDatabase


const val PLANNER_ACTIVITIY_DATABASE_NAME = "planner_activity_database"

@Database(entities = [PlannerActivityEntity::class], version = 1)
abstract class PlannerActivityDatabase : RoomDatabase() {
    abstract fun plannerActivityDao(): PlannerActivityDAO
}