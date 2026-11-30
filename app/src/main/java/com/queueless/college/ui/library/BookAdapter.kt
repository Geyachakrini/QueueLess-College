package com.queueless.college.ui.library

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.queueless.college.R
import com.queueless.college.data.local.entity.BookEntity
import com.queueless.college.databinding.ItemBookCardBinding

class BookAdapter(
    private val onReserveClick: (BookEntity) -> Unit
) : ListAdapter<BookEntity, BookAdapter.BookViewHolder>(DiffCallback) {

    inner class BookViewHolder(
        private val binding: ItemBookCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(book: BookEntity) {
            val ctx = binding.root.context
            binding.tvBookTitle.text = book.title
            binding.tvBookAuthorSubject.text = "${book.author} • ${book.subject}"
            binding.tvBookDesc.text = book.description

            val isAvailable = book.availableCopies > 0
            if (isAvailable) {
                binding.tvBookAvailability.text =
                    "${book.availableCopies}/${book.totalCopies} Available • ${book.shelfLocation}"
                binding.tvBookAvailability.setTextColor(ContextCompat.getColor(ctx, R.color.ql_success))
                binding.btnReserveBook.text = "Reserve"
            } else {
                binding.tvBookAvailability.text = "All Copies Issued • ${book.shelfLocation}"
                binding.tvBookAvailability.setTextColor(ContextCompat.getColor(ctx, R.color.ql_warning))
                binding.btnReserveBook.text = "Join Waitlist"
            }

            binding.btnReserveBook.setOnClickListener { onReserveClick(book) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = ItemBookCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private object DiffCallback : DiffUtil.ItemCallback<BookEntity>() {
        override fun areItemsTheSame(oldItem: BookEntity, newItem: BookEntity) =
            oldItem.bookId == newItem.bookId

        override fun areContentsTheSame(oldItem: BookEntity, newItem: BookEntity) =
            oldItem == newItem
    }
}
