package com.queueless.college.ui.student

import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.queueless.college.R
import com.queueless.college.data.local.entity.ActivityItemEntity
import com.queueless.college.databinding.ItemActivityCardBinding

class ActivityAdapter(
    private val onShowQrClick: (ActivityItemEntity) -> Unit,
    private val onCancelClick: (ActivityItemEntity) -> Unit
) : ListAdapter<ActivityItemEntity, ActivityAdapter.ActivityViewHolder>(DiffCallback) {

    inner class ActivityViewHolder(
        private val binding: ItemActivityCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ActivityItemEntity) {
            val ctx = binding.root.context
            binding.tvActivityTitle.text = item.title
            binding.tvActivityRef.text = "${item.referenceCode} • ${item.module}"
            binding.tvActivitySubtitle.text = item.subtitle
            binding.tvActivityStatus.text = item.status

            val (iconRes, bgColorRes, tintRes) = when (item.module) {
                "CANTEEN" -> Triple(
                    R.drawable.ic_module_canteen,
                    R.color.ql_canteen_tint_bg,
                    R.color.ql_canteen_accent
                )
                "LIBRARY" -> Triple(
                    R.drawable.ic_module_library,
                    R.color.ql_library_tint_bg,
                    R.color.ql_library_accent
                )
                else -> Triple(
                    R.drawable.ic_module_admin,
                    R.color.ql_admin_tint_bg,
                    R.color.ql_admin_accent
                )
            }
            binding.ivActivityModule.setImageResource(iconRes)
            binding.ivActivityModule.setBackgroundColor(ContextCompat.getColor(ctx, bgColorRes))
            binding.ivActivityModule.setColorFilter(ContextCompat.getColor(ctx, tintRes))

            val statusColorRes = when (item.status) {
                "READY", "COMPLETED" -> R.color.ql_success
                "PREPARING", "CALLED" -> R.color.ql_warning
                "CANCELLED" -> R.color.ql_error
                else -> R.color.ql_teal_600
            }
            binding.tvActivityStatus.setTextColor(ContextCompat.getColor(ctx, statusColorRes))

            val relTime = DateUtils.getRelativeTimeSpanString(
                item.updatedAt,
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS
            )
            binding.tvActivityEta.text = if (item.estimatedMinutes > 0 &&
                item.status in setOf("WAITING", "PREPARING")
            ) {
                "Est. ~${item.estimatedMinutes} min • Updated $relTime"
            } else {
                "Updated $relTime"
            }

            val isCancellable = item.status == "WAITING"
            binding.btnCancelActivity.isVisible = isCancellable
            binding.btnShowQr.isVisible = item.status !in setOf("CANCELLED", "COMPLETED")

            binding.btnShowQr.setOnClickListener { onShowQrClick(item) }
            binding.btnCancelActivity.setOnClickListener { onCancelClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActivityViewHolder {
        val binding = ItemActivityCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ActivityViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ActivityViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private object DiffCallback : DiffUtil.ItemCallback<ActivityItemEntity>() {
        override fun areItemsTheSame(oldItem: ActivityItemEntity, newItem: ActivityItemEntity) =
            oldItem.activityId == newItem.activityId

        override fun areContentsTheSame(oldItem: ActivityItemEntity, newItem: ActivityItemEntity) =
            oldItem == newItem
    }
}
