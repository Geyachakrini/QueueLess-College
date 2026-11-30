package com.queueless.college.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.queueless.college.data.local.entity.FeedbackEntity
import com.queueless.college.databinding.ItemAdminFeedbackBinding

class AdminFeedbackAdapter :
    ListAdapter<FeedbackEntity, AdminFeedbackAdapter.FbViewHolder>(DiffCallback) {

    inner class FbViewHolder(
        private val binding: ItemAdminFeedbackBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FeedbackEntity) {
            binding.tvFbService.text = item.serviceType
            binding.tvFbRating.text = "${item.rating} ★"
            binding.tvFbComments.text = item.comments
            binding.tvFbAuthor.text = "Submitted by ${item.studentName}"
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FbViewHolder {
        val binding = ItemAdminFeedbackBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FbViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FbViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private object DiffCallback : DiffUtil.ItemCallback<FeedbackEntity>() {
        override fun areItemsTheSame(oldItem: FeedbackEntity, newItem: FeedbackEntity) =
            oldItem.feedbackId == newItem.feedbackId

        override fun areContentsTheSame(oldItem: FeedbackEntity, newItem: FeedbackEntity) =
            oldItem == newItem
    }
}
