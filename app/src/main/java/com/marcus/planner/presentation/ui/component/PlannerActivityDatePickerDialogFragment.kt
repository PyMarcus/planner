package com.marcus.planner.presentation.ui.component

import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.icu.util.Calendar
import android.os.Bundle
import android.widget.DatePicker
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import com.marcus.planner.R

class PlannerActivityDatePickerDialogFragment(private val onConfirm: (Int, Int, Int) -> Unit,
                                              private val onCancel: () -> Unit): DialogFragment(), DatePickerDialog.OnDateSetListener {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val currentDatePickerDialog = DatePickerDialog(
            requireContext(),
            this,
            year,
            month,
            day
        ).setupPlannerDatePicker(min=calendar.timeInMillis)
        return currentDatePickerDialog
    }

    override fun onDateSet(
        p0: DatePicker?,
        p1: Int,
        p2: Int,
        p3: Int
    ) {
    }

    fun DatePickerDialog.setupPlannerDatePicker(min: Long) : DatePickerDialog =
        this.apply {
            datePicker.minDate = min

            window?.decorView?.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.lime_950))

            datePicker.setBackgroundColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.white
                )
            )

            setButton(
                DialogInterface.BUTTON_POSITIVE,
                getString(R.string.confirmar)
            ){
                _, _ ->
                onConfirm(datePicker.year, datePicker.month, datePicker.dayOfMonth)
            }

            setButton(
                DialogInterface.BUTTON_NEGATIVE,
                getString(R.string.cancelar)
            ){
                    _, _ ->
                onCancel()
            }

        }

}