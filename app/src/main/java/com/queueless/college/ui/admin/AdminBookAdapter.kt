package com.queueless.college.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.queueless.college.data.local.entity.BookEntity
import com.queueless.college.databinding.ItemAdminBookBinding

class AdminBookAdapter(
    private val onAdjustCopies: (BookEntity, Int) -> Unit
) : ListAdapter<BookEntity, AdminBookAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<BookEntity>() {
            override fun areItemsTheSame(a: BookEntity, b: BookEntity) = a.bookId == b.bookId
            override fun areContentsTheSame(a: BookEntity, b: BookEntity) = a == b
        }
    }

    inner class VH(val binding: ItemAdminBookBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemAdminBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val book = getItem(position)
        with(holder.binding) {
            tvBookTitle.text = book.title
            tvBookAuthor.text = book.author
            tvBookShelf.text = "Shelf ${book.shelfLocation}"
            tvBookCopies.text = "${book.availableCopies} / ${book.totalCopies} available"

            btnDecreaseCopies.isEnabled = book.availableCopies > 0
            btnIncreaseCopies.isEnabled = book.availableCopies < book.totalCopies

            btnDecreaseCopies.setOnClickListener {
                onAdjustCopies(book, book.availableCopies - 1)
            }
            btnIncreaseCopies.setOnClickListener {
                onAdjustCopies(book, book.availableCopies + 1)
            }
        }
    }
}
