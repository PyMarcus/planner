package com.marcus.planner.presentation.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.marcus.planner.R
import com.marcus.planner.databinding.FragmentHomeBinding
import com.marcus.planner.domain.utils.imageBase64ToBitmap
import com.marcus.planner.domain.utils.toPlannerActivityDate
import com.marcus.planner.domain.utils.toPlannerActivityTime
import com.marcus.planner.presentation.ui.component.PlannerActivityAdapter
import com.marcus.planner.presentation.ui.component.PlannerActivityDatePickerDialogFragment
import com.marcus.planner.presentation.ui.component.PlannerActivityTimePickerDialogFragment
import com.marcus.planner.presentation.ui.extension.hideKeyBoard
import com.marcus.planner.presentation.ui.viewmodel.PlannerActivityViewModel
import com.marcus.planner.presentation.ui.viewmodel.SetDate
import com.marcus.planner.presentation.ui.viewmodel.SetTime
import com.marcus.planner.presentation.ui.viewmodel.UserRegistrationViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.util.Calendar


class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val userRegistrationViewModel: UserRegistrationViewModel by activityViewModels()
    private val plannerActivityViewModel: PlannerActivityViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()

        with(binding){

            clhomecontainer.setOnClickListener {
                tilNewPlannerActivityName.clearFocus()
                requireContext().hideKeyBoard(tilNewPlannerActivityName)
            }

            plannerActivityViewModel.fetchActivities()

            tvName.doOnTextChanged { text, _, _, _  ->
                if(text.toString().isEmpty()){
                    tvName.clearFocus()
                    requireContext().hideKeyBoard(fromView=tilNewPlannerActivityName)
                }
                plannerActivityViewModel.updateNewActivity(
                    name = text.toString()
                )
            }

            tilNewPlannerActivityDate.setOnClickListener {
                PlannerActivityDatePickerDialogFragment(
                    onConfirm = {year, month, day ->
                       val calendar = Calendar.getInstance().apply {
                           set(Calendar.YEAR, year)
                           set(Calendar.MONTH, month)
                           set(Calendar.DAY_OF_MONTH, day)
                       }
                        val filledCalendar: String = calendar.toPlannerActivityDate()
                        tilNewPlannerActivityDate.setText(filledCalendar)
                        plannerActivityViewModel.updateNewActivity(
                            setDate = SetDate(year = year, month=month, day=day)
                        )
                    },
                    {}
                ).show(
                    childFragmentManager,
                    "PlannerActivityDatePickerDialogFragment"
                )
            }

            tilTime.setOnClickListener {
                PlannerActivityTimePickerDialogFragment(
                    onConfirm = {hour, min ->
                        val calendar = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, hour)
                            set(Calendar.MINUTE, min)
                        }
                        val filledCalendar: String = calendar.toPlannerActivityTime()
                        tilTime.setText(filledCalendar)
                        plannerActivityViewModel.updateNewActivity(
                            setTime= SetTime(hour = hour, minute = min)
                        )
                    },
                    {}
                ).show(
                    childFragmentManager,
                    "PlannerActivityTimePickerDialogFragment"
                )
            }


            btnSaveTask.setOnClickListener {
                plannerActivityViewModel.saveNewActivity(
                    {
                        clearNewPlannerActivityFields()
                    },
                    onError = {
                        Toast.makeText(requireContext(), "Ops! Falha ao salvar atividade", Toast.LENGTH_LONG).show()
                    }
                )
            }
        }
    }

    private fun clearNewPlannerActivityFields(){
        with(binding){
            tilName.text = null
            tilNewPlannerActivityDate.text = null
            tilTime.text = null
            tilNewPlannerActivityName.clearFocus()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupObservers(){
        lifecycleScope.launch {
            launch {
                userRegistrationViewModel.profile.collect { profile ->
                    binding.tvName.text = getString(R.string.ola_usuario, profile.name)
                    imageBase64ToBitmap(profile.image)?.let{ bitmap->
                        binding.ivUserPhoto.setImageBitmap(bitmap)
                    }
                }
            }
            launch {
                userRegistrationViewModel.isTokenValid.distinctUntilChanged { old, new -> old == new}
                    .collect { tokenValid ->
                        if(tokenValid == false) showNewTokenSnackBar()
                }
            }

            launch {
                plannerActivityViewModel.activities.collect { activities ->
                    if(binding.rvActivities.adapter == null)
                        binding.rvActivities.adapter = PlannerActivityAdapter()
                     (binding.rvActivities.adapter as PlannerActivityAdapter).submitList(activities)
                }
            }
        }
    }

    private fun showNewTokenSnackBar(){
        Snackbar.make(requireView(), "Oops. Token expired", Snackbar.LENGTH_INDEFINITE).setAction("Get new Token"){
            userRegistrationViewModel.getNewToken()
        }.setActionTextColor(ContextCompat.getColor(requireContext(), R.color.lime_300)).show()
    }
}