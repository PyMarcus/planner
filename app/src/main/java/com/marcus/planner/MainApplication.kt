package com.marcus.planner

import android.app.Application
import com.marcus.planner.data.di.MainServiceLocator

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        MainServiceLocator.initialize(this)
    }
}