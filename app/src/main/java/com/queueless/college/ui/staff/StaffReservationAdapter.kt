package com.queueless.college.ui.staff

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.queueless.college.R
import com.queueless.college.data.local.entity.BookReservationEntity
import com.queueless.college.databinding.ItemStaffReservationBinding

class StaffReservationAdapter(
    private val onIssueBook: (BookReservationEntity) -> Unit,
    private val onReturnBook: (BookReservationEntity) -> Unit
) : ListAdapter<BookReservationEntity, StaffReservationAdapter.ResViewHolder>(DiffCallback) {

    inner class ResViewHolder(
        private val binding: ItemStaffReservationBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: BookReservationEntity) {
            val ctx = binding.root.context
            binding.tvResCode.text = item.reservationCode
            binding.tvResBookTitle.text = item.bookTitle
            binding.tvResStudentMeta.text =
                "${item.studentName} (${item.studentId}) • ${item.shelfLocation}"
            binding.tvResStatus.text = item.status
            binding.tvResDueMeta.text = item.dueDateText

            val statusColor = when (item.status) {
                "RESERVED" -> R.color.ql_success
                "ISSUED" -> R.color.ql_library_accent
                "WAITLISTED" -> R.color.ql_warning
                else -> R.color.ql_text_secondary
            }
            binding.tvResStatus.setTextColor(ContextCompat.getColor(ctx, statusColor))

            when (item.status) {
                "RESERVED" -> {
                    binding.btnResAction.isVisible = true
                    binding.btnResAction.text = "Issue Book"
                    binding.btnResAction.setOnClickListener { onIssueBook(item) }
                }
                "ISSUED" -> {
                    binding.btnResAction.isVisible = true
                    binding.btnResAction.text = "Mark Returned"
                    binding.btnResAction.setOnClickListener { onReturnBook(item) }
                }
                else -> binding.btnResAction.isVisible = false
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResViewHolder {
        val binding = ItemStaffReservationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ResViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ResViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private object DiffCallback : DiffUtil.ItemCallback<BookReservationEntity>() {
        override fun areItemsTheSame(oldItem: BookReservationEntity, newItem: BookReservationEntity) =
            oldItem.reservationId == newItem.reservationId

        override fun areContentsTheSame(oldItem: BookReservationEntity, newItem: BookReservationEntity) =
            oldItem == newItem
    }
}
