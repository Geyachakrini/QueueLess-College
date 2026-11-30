package com.queueless.college.ui.student

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.queueless.college.R
import com.queueless.college.data.local.entity.AdminServiceEntity
import com.queueless.college.data.local.entity.AdminTokenEntity
import com.queueless.college.databinding.ItemAdminServiceBinding

class AdminServiceAdapter(
    private val onServiceClick: (AdminServiceEntity) -> Unit
) : ListAdapter<AdminServiceEntity, AdminServiceAdapter.ServiceViewHolder>(DiffCallback) {

    private var allTokens: List<AdminTokenEntity> = emptyList()

    fun updateTokens(tokens: List<AdminTokenEntity>) {
        allTokens = tokens
        notifyDataSetChanged()
    }

    inner class ServiceViewHolder(
        private val binding: ItemAdminServiceBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(service: AdminServiceEntity) {
            val ctx = binding.root.context
            binding.tvServiceName.text = service.serviceName
            binding.tvServiceDeptCounter.text = "${service.departmentName} • ${service.counterName}"
            binding.tvServiceDesc.text = service.description

            val waitingCount = allTokens.count {
                it.serviceId == service.serviceId && it.tokenStatus == "WAITING"
            }
            val estMinutes = waitingCount * service.avgDurationMinutes
            binding.tvQueueWaitSummary.text = if (waitingCount == 0) {
                "No queue • ~${service.avgDurationMinutes} min service"
            } else {
                "$waitingCount waiting • Est. ~$estMinutes min"
            }

            if (service.isCounterOpen) {
                binding.tvCounterStatus.text = "OPEN"
                binding.tvCounterStatus.setTextColor(ContextCompat.getColor(ctx, R.color.ql_teal_600))
            } else {
                binding.tvCounterStatus.text = "CLOSED"
                binding.tvCounterStatus.setTextColor(ContextCompat.getColor(ctx, R.color.ql_error))
            }

            binding.root.setOnClickListener { onServiceClick(service) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServiceViewHolder {
        val binding = ItemAdminServiceBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ServiceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ServiceViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private object DiffCallback : DiffUtil.ItemCallback<AdminServiceEntity>() {
        override fun areItemsTheSame(oldItem: AdminServiceEntity, newItem: AdminServiceEntity) =
            oldItem.serviceId == newItem.serviceId

        override fun areContentsTheSame(oldItem: AdminServiceEntity, newItem: AdminServiceEntity) =
            oldItem == newItem
    }
}
