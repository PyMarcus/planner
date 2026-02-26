package com.marcus.planner.data.di

import android.app.Application
import androidx.room.Room
import androidx.room.RoomDatabase
import com.marcus.planner.data.database.PLANNER_ACTIVITIY_DATABASE_NAME
import com.marcus.planner.data.database.PlannerActivityDAO
import com.marcus.planner.data.database.PlannerActivityDatabase
import com.marcus.planner.data.datasource.AuthenticationLocalDataSource
import com.marcus.planner.data.datasource.AuthenticationLocalDataSourceImpl
import com.marcus.planner.data.datasource.PlannerActivitityLocalDataSourceImpl
import com.marcus.planner.data.datasource.PlannerActivityLocalDataSource
import com.marcus.planner.data.datasource.UserRegistrationLocalDataSource
import com.marcus.planner.data.datasource.UserRegistrationLocalDatasourceImpl
import kotlinx.coroutines.Dispatchers

object MainServiceLocator {
    private var _application: Application? = null
    val application get() = _application!!

    val ioDispatcher by lazy {
        Dispatchers.IO
    }

    val mainDispatcher by lazy {
        Dispatchers.Main
    }

    val userRegistrationLocalDataSource: UserRegistrationLocalDataSource by lazy {
        UserRegistrationLocalDatasourceImpl(application.applicationContext)
    }

    val authenticationLocalDataSource: AuthenticationLocalDataSource by lazy {
        AuthenticationLocalDataSourceImpl(application.applicationContext)
    }

    val plannerActivityDAO: PlannerActivityDAO by lazy{
        val database = Room.databaseBuilder(application.applicationContext,
            PlannerActivityDatabase::class.java,
            PLANNER_ACTIVITIY_DATABASE_NAME).build()

        database.plannerActivityDao()
    }
    val plannerActivityLocalDataSource: PlannerActivityLocalDataSource by lazy {
        PlannerActivitityLocalDataSourceImpl(plannerActivityDAO)
    }

    fun initialize(application0: Application){
        _application = application0
    }

    fun clear(){
        _application = null
    }
}