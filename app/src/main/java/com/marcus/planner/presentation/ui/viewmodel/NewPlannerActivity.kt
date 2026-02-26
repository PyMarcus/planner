package com.marcus.planner.presentation.ui.viewmodel

data class NewPlannerActivity(
    val name: String? = null,
    val date: SetDate? = null,
    val time: SetTime? = null,
){
    fun isFilled(): Boolean = !name.isNullOrEmpty() && date != null && time != null
}

data class SetDate(
    val year: Int,
    val month: Int,
    val day: Int
)

data class SetTime(
    val hour: Int,
    val minute: Int,
)
