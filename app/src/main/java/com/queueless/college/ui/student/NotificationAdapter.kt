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
import com.queueless.college.data.local.entity.NotificationEntity
import com.queueless.college.databinding.ItemNotificationCardBinding

class NotificationAdapter(
    private val onItemClick: (NotificationEntity) -> Unit
) : ListAdapter<NotificationEntity, NotificationAdapter.NotificationViewHolder>(DiffCallback) {

    inner class NotificationViewHolder(
        private val binding: ItemNotificationCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: NotificationEntity) {
            val ctx = binding.root.context
            binding.tvNotifTitle.text = item.title
            binding.tvNotifMessage.text = item.message
            binding.viewUnreadDot.isVisible = !item.isRead
            binding.tvNotifTime.text = DateUtils.getRelativeTimeSpanString(
                item.createdAt,
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS
            )

            val (iconRes, bgRes, tintRes) = when (item.module) {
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
            binding.ivNotifIcon.setImageResource(iconRes)
            binding.ivNotifIcon.setBackgroundColor(ContextCompat.getColor(ctx, bgRes))
            binding.ivNotifIcon.setColorFilter(ContextCompat.getColor(ctx, tintRes))

            binding.root.alpha = if (item.isRead) 0.78f else 1f
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val binding = ItemNotificationCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return NotificationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private object DiffCallback : DiffUtil.ItemCallback<NotificationEntity>() {
        override fun areItemsTheSame(oldItem: NotificationEntity, newItem: NotificationEntity) =
            oldItem.notificationId == newItem.notificationId

        override fun areContentsTheSame(oldItem: NotificationEntity, newItem: NotificationEntity) =
            oldItem == newItem
    }
}
