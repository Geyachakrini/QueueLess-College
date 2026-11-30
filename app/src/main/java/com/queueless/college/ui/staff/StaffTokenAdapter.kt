package com.queueless.college.ui.staff

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.queueless.college.R
import com.queueless.college.data.local.entity.AdminTokenEntity
import com.queueless.college.databinding.ItemStaffTokenBinding

class StaffTokenAdapter(
    private val onSkipOrRecallClick: (AdminTokenEntity) -> Unit,
    private val onCompleteClick: (AdminTokenEntity) -> Unit
) : ListAdapter<AdminTokenEntity, StaffTokenAdapter.TokenViewHolder>(DiffCallback) {

    inner class TokenViewHolder(
        private val binding: ItemStaffTokenBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(token: AdminTokenEntity) {
            val ctx = binding.root.context
            binding.tvStaffTokenNum.text = token.tokenNumber
            binding.tvStaffStudentName.text = "${token.studentName} (${token.studentId})"
            binding.tvStaffServiceMeta.text = "${token.serviceName} • ${token.counterName}"
            binding.tvStaffTokenStatus.text = token.tokenStatus
            binding.tvStaffAppStatus.text =
                "Application: ${token.applicationStatus} • Note: ${token.notes}"

            val statusColor = when (token.tokenStatus) {
                "CALLED" -> R.color.ql_warning
                "COMPLETED" -> R.color.ql_success
                "SKIPPED", "CANCELLED" -> R.color.ql_error
                else -> R.color.ql_teal_600
            }
            binding.tvStaffTokenStatus.setTextColor(ContextCompat.getColor(ctx, statusColor))

            val isDone = token.tokenStatus in setOf("COMPLETED", "CANCELLED")
            binding.btnStaffComplete.isVisible = !isDone
            binding.btnStaffSkipOrRecall.isVisible = !isDone
            binding.btnStaffSkipOrRecall.text = if (token.tokenStatus == "SKIPPED") "Recall" else "Skip"

            binding.btnStaffSkipOrRecall.setOnClickListener { onSkipOrRecallClick(token) }
            binding.btnStaffComplete.setOnClickListener { onCompleteClick(token) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TokenViewHolder {
        val binding = ItemStaffTokenBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TokenViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TokenViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private object DiffCallback : DiffUtil.ItemCallback<AdminTokenEntity>() {
        override fun areItemsTheSame(oldItem: AdminTokenEntity, newItem: AdminTokenEntity) =
            oldItem.tokenId == newItem.tokenId

        override fun areContentsTheSame(oldItem: AdminTokenEntity, newItem: AdminTokenEntity) =
            oldItem == newItem
    }
}
