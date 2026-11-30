package com.queueless.college.ui.staff

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.queueless.college.R
import com.queueless.college.data.local.entity.CanteenOrderEntity
import com.queueless.college.databinding.ItemStaffOrderBinding

class StaffOrderAdapter(
    private val onAdvanceStatus: (CanteenOrderEntity, String) -> Unit,
    private val onRejectOrder: (CanteenOrderEntity) -> Unit
) : ListAdapter<CanteenOrderEntity, StaffOrderAdapter.OrderViewHolder>(DiffCallback) {

    inner class OrderViewHolder(
        private val binding: ItemStaffOrderBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(order: CanteenOrderEntity) {
            val ctx = binding.root.context
            binding.tvOrderNumber.text = order.orderNumber
            binding.tvOrderStudent.text = "${order.studentName} (${order.studentId})"
            binding.tvOrderSlotTotal.text =
                "${order.pickupSlot} • ₹${order.totalAmountInr} (${order.paymentMode})"
            binding.tvOrderItems.text = order.itemsSummary
            binding.tvOrderStatus.text = order.orderStatus

            val statusColor = when (order.orderStatus) {
                "READY", "COLLECTED" -> R.color.ql_success
                "PREPARING", "ACCEPTED" -> R.color.ql_warning
                "REJECTED", "CANCELLED" -> R.color.ql_error
                else -> R.color.ql_canteen_accent
            }
            binding.tvOrderStatus.setTextColor(ContextCompat.getColor(ctx, statusColor))

            val nextStep: Pair<String, String>? = when (order.orderStatus) {
                "PLACED" -> "Accept Order" to "ACCEPTED"
                "ACCEPTED" -> "Start Preparing" to "PREPARING"
                "PREPARING" -> "Mark Ready" to "READY"
                "READY" -> "Verify & Collect" to "COLLECTED"
                else -> null
            }

            binding.btnOrderReject.isVisible = order.orderStatus == "PLACED"
            binding.btnOrderReject.setOnClickListener { onRejectOrder(order) }

            binding.btnOrderAdvance.isVisible = nextStep != null
            if (nextStep != null) {
                binding.btnOrderAdvance.text = nextStep.first
                binding.btnOrderAdvance.setOnClickListener {
                    onAdvanceStatus(order, nextStep.second)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemStaffOrderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private object DiffCallback : DiffUtil.ItemCallback<CanteenOrderEntity>() {
        override fun areItemsTheSame(oldItem: CanteenOrderEntity, newItem: CanteenOrderEntity) =
            oldItem.orderId == newItem.orderId

        override fun areContentsTheSame(oldItem: CanteenOrderEntity, newItem: CanteenOrderEntity) =
            oldItem == newItem
    }
}
