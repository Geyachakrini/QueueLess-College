package com.queueless.college.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.queueless.college.data.local.entity.FoodItemEntity
import com.queueless.college.databinding.ItemAdminCounterBinding

class AdminMenuAdapter(
    private val onToggleAvailable: (FoodItemEntity, Boolean) -> Unit
) : ListAdapter<FoodItemEntity, AdminMenuAdapter.MenuViewHolder>(DiffCallback) {

    inner class MenuViewHolder(
        private val binding: ItemAdminCounterBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FoodItemEntity) {
            binding.tvCounterServiceName.text = item.name
            binding.tvCounterMeta.text =
                "${item.category} • ₹${item.priceInr} • ${if (item.isAvailable) "Available" else "Sold Out"}"

            binding.switchCounterOpen.setOnCheckedChangeListener(null)
            binding.switchCounterOpen.isChecked = item.isAvailable
            binding.switchCounterOpen.setOnCheckedChangeListener { _, isChecked ->
                onToggleAvailable(item, isChecked)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val binding = ItemAdminCounterBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MenuViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private object DiffCallback : DiffUtil.ItemCallback<FoodItemEntity>() {
        override fun areItemsTheSame(oldItem: FoodItemEntity, newItem: FoodItemEntity) =
            oldItem.itemId == newItem.itemId

        override fun areContentsTheSame(oldItem: FoodItemEntity, newItem: FoodItemEntity) =
            oldItem == newItem
    }
}
