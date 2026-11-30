package com.queueless.college.ui.canteen

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.queueless.college.R
import com.queueless.college.data.local.entity.FoodItemEntity
import com.queueless.college.databinding.ItemFoodCardBinding

class FoodMenuAdapter(
    private val onIncrement: (FoodItemEntity) -> Unit,
    private val onDecrement: (FoodItemEntity) -> Unit
) : ListAdapter<FoodItemEntity, FoodMenuAdapter.FoodViewHolder>(DiffCallback) {

    private var quantities: Map<String, Int> = emptyMap()

    fun updateQuantities(map: Map<String, Int>) {
        quantities = map
        notifyDataSetChanged()
    }

    inner class FoodViewHolder(
        private val binding: ItemFoodCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FoodItemEntity) {
            val ctx = binding.root.context
            binding.tvFoodName.text = item.name
            binding.tvFoodDesc.text = item.description
            binding.tvFoodVegBadge.text = if (item.isVeg) "● VEG" else "● NON-VEG"
            binding.tvFoodVegBadge.setTextColor(
                ContextCompat.getColor(
                    ctx,
                    if (item.isVeg) R.color.ql_success else R.color.ql_error
                )
            )
            binding.tvFoodPriceMeta.text = if (item.isAvailable) {
                "₹${item.priceInr} • ~${item.prepMinutes}m prep"
            } else {
                "₹${item.priceInr} • SOLD OUT"
            }

            val qty = quantities[item.itemId] ?: 0
            binding.btnFoodMinus.isVisible = qty > 0 && item.isAvailable
            binding.tvFoodQty.isVisible = qty > 0 && item.isAvailable
            binding.tvFoodQty.text = qty.toString()

            binding.btnFoodPlus.isEnabled = item.isAvailable
            binding.btnFoodPlus.text = when {
                !item.isAvailable -> "Sold Out"
                qty > 0 -> "+"
                else -> "+ Add"
            }

            binding.btnFoodPlus.setOnClickListener { onIncrement(item) }
            binding.btnFoodMinus.setOnClickListener { onDecrement(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
        val binding = ItemFoodCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FoodViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private object DiffCallback : DiffUtil.ItemCallback<FoodItemEntity>() {
        override fun areItemsTheSame(oldItem: FoodItemEntity, newItem: FoodItemEntity) =
            oldItem.itemId == newItem.itemId

        override fun areContentsTheSame(oldItem: FoodItemEntity, newItem: FoodItemEntity) =
            oldItem == newItem
    }
}
