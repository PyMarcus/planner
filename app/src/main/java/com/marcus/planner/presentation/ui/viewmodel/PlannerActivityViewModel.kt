package com.marcus.planner.presentation.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marcus.planner.data.datasource.PlannerActivityLocalDataSource
import com.marcus.planner.data.di.MainServiceLocator
import com.marcus.planner.data.di.MainServiceLocator.ioDispatcher
import com.marcus.planner.data.di.MainServiceLocator.mainDispatcher
import com.marcus.planner.domain.model.PlannerActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.UUID

class PlannerActivityViewModel : ViewModel() {

    val plannerActivityLocalDataSource: PlannerActivityLocalDataSource by lazy {
        MainServiceLocator.plannerActivityLocalDataSource
    }

    private val _activities: MutableStateFlow<List<PlannerActivity>> = MutableStateFlow(emptyList())
    val activities: StateFlow<List<PlannerActivity>> = _activities.asStateFlow()

    private val newActivity: MutableStateFlow<NewPlannerActivity> = MutableStateFlow(
        NewPlannerActivity())

    fun updateNewActivity(name: String? = null, setDate: SetDate? = null, setTime: SetTime? = null){
        if(name == null && setDate == null && setTime == null)return
        newActivity.update { current ->
            current.copy(name=name?:current.name, date = setDate?:current.date,
                time=setTime?:current.time)
        }
    }

    fun saveNewActivity(onSuccess: ()->Unit, onError: ()->Unit){
        newActivity.value.let { newActivity->
            if(newActivity.isFilled()){

                val filledCalendar = createNewPlannerActivityFilledCalendar().timeInMillis

                insertPlannerActivity(name = newActivity.name.orEmpty(), datetime = filledCalendar)
                this@PlannerActivityViewModel.newActivity.update { NewPlannerActivity() }
                onSuccess()
            }else{
                onError()
            }
        }

    }

    private fun createNewPlannerActivityFilledCalendar(): Calendar{
        val calendar = Calendar.getInstance()
        return calendar.apply {
            newActivity.value.let { newActivity->
                set(Calendar.YEAR, newActivity.date?.year?:0)
                set(Calendar.MONTH, newActivity.date?.month?:0)
                set(Calendar.DAY_OF_MONTH, newActivity.date?.day?:0)
                set(Calendar.HOUR_OF_DAY, newActivity.time?.hour?:0)
                set(Calendar.MINUTE, newActivity.time?.minute?:0)
            }
        }
    }

    fun fetchActivities() {
        viewModelScope.launch {
            launch {
                plannerActivityLocalDataSource.plannerActivities.flowOn(ioDispatcher)
                    .collect { activities ->
                        withContext(mainDispatcher) {
                            _activities.value = activities
                        }
                    }
            }
        }
    }

    fun insertPlannerActivity(name: String, datetime: Long) {
        viewModelScope.launch {
            withContext(ioDispatcher){
                plannerActivityLocalDataSource.insert(
                    PlannerActivity(
                        uuid = UUID.randomUUID().toString(),
                        name = name,
                        dateTime = datetime,
                        isCompleted = false
                    )
                )
            }
        }
    }

    fun updatePlannerActivity(plannerActivity: PlannerActivity) {
        viewModelScope.launch {
            withContext(ioDispatcher){
                plannerActivityLocalDataSource.update(plannerActivity)
            }
        }
    }

    fun updateIsCompleted(uuid: String, isCompleted: Boolean) {
        viewModelScope.launch {
            withContext(ioDispatcher){
                plannerActivityLocalDataSource.updateIsCompletedByUuid(uuid, isCompleted)
            }
        }
    }

    fun deletePlannerActivity(uuid: String) {
        viewModelScope.launch {
            withContext(ioDispatcher){
                plannerActivityLocalDataSource.deleteByUuid(uuid)
            }
        }
    }
}