package com.marcus.planner.presentation.ui.component

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.marcus.planner.R
import com.marcus.planner.databinding.ItemPlannerActivityBinding
import com.marcus.planner.domain.model.PlannerActivity

// bom do listadapter é q ja é otimizado e evita chamada de notify q é pesado
class PlannerActivityAdapter :
    ListAdapter<PlannerActivity, PlannerActivityAdapter.ViewHolder>(
        PlannerActivityDiffCallback()
    ) {

    // cria a estrutura - usado poucas vezes
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPlannerActivityBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    // chamado toda vez q um item aparece na tela, associa os dados à view
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(
        private val binding: ItemPlannerActivityBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(plannerActivity: PlannerActivity) = with(binding) {
            tvName.text = plannerActivity.name
            tvDatetime.text = plannerActivity.datetimeString

            if (plannerActivity.isCompleted) {
                ivStatus.setImageResource(R.drawable.ic_circle_check)
                ivStatus.setColorFilter(
                    ContextCompat.getColor(
                        root.context,
                        R.color.lime_300
                    )
                )
            } else {
                ivStatus.setImageResource(R.drawable.ic_circle_dashed)
                ivStatus.clearColorFilter()
            }
        }
    }
}

class PlannerActivityDiffCallback: DiffUtil.ItemCallback<PlannerActivity>(){
    override fun areItemsTheSame(
        oldItem: PlannerActivity,
        newItem: PlannerActivity
    ): Boolean {
        return oldItem.uuid == newItem.uuid
    }

    override fun areContentsTheSame(
        oldItem: PlannerActivity,
        newItem: PlannerActivity
    ): Boolean {
        return oldItem == newItem
    }

}