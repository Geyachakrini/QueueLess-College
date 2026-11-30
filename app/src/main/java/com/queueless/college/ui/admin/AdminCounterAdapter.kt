package com.queueless.college.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.queueless.college.data.local.entity.AdminServiceEntity
import com.queueless.college.databinding.ItemAdminCounterBinding

class AdminCounterAdapter(
    private val onToggleCounter: (AdminServiceEntity, Boolean) -> Unit
) : ListAdapter<AdminServiceEntity, AdminCounterAdapter.CounterViewHolder>(DiffCallback) {

    inner class CounterViewHolder(
        private val binding: ItemAdminCounterBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(service: AdminServiceEntity) {
            binding.tvCounterServiceName.text = service.serviceName
            binding.tvCounterMeta.text =
                "${service.counterName} • ${service.departmentName} • ~${service.avgDurationMinutes}m/req"

            binding.switchCounterOpen.setOnCheckedChangeListener(null)
            binding.switchCounterOpen.isChecked = service.isCounterOpen
            binding.switchCounterOpen.setOnCheckedChangeListener { _, isChecked ->
                onToggleCounter(service, isChecked)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CounterViewHolder {
        val binding = ItemAdminCounterBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CounterViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CounterViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private object DiffCallback : DiffUtil.ItemCallback<AdminServiceEntity>() {
        override fun areItemsTheSame(oldItem: AdminServiceEntity, newItem: AdminServiceEntity) =
            oldItem.serviceId == newItem.serviceId

        override fun areContentsTheSame(oldItem: AdminServiceEntity, newItem: AdminServiceEntity) =
            oldItem == newItem
    }
}
