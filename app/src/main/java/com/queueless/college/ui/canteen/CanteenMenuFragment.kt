package com.queueless.college.ui.canteen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.queueless.college.R
import com.queueless.college.data.local.entity.FoodItemEntity
import com.queueless.college.databinding.FragmentCanteenMenuBinding
import kotlinx.coroutines.launch

class CanteenMenuFragment : Fragment() {

    private var _binding: FragmentCanteenMenuBinding? = null
    private val binding get() = _binding!!
    private val canteenViewModel: CanteenViewModel by activityViewModels()
    private var selectedCategory: String = "All"
    private var latestMenu: List<FoodItemEntity> = emptyList()
    private lateinit var adapter: FoodMenuAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCanteenMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = FoodMenuAdapter(
            onIncrement = { canteenViewModel.incrementItem(it) },
            onDecrement = { canteenViewModel.decrementItem(it) }
        )
        binding.rvFoodMenu.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFoodMenu.adapter = adapter

        binding.btnBackCanteen.setOnClickListener { findNavController().popBackStack() }
        binding.btnViewCart.setOnClickListener {
            CartBottomSheet().show(childFragmentManager, "canteen_cart")
        }

        binding.chipGroupCanteenCategory.setOnCheckedStateChangeListener { _, checkedIds ->
            selectedCategory = when {
                checkedIds.contains(R.id.chipCatMeals) -> "Meals"
                checkedIds.contains(R.id.chipCatSnacks) -> "Snacks"
                checkedIds.contains(R.id.chipCatBeverages) -> "Beverages"
                else -> "All"
            }
            renderMenu()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    canteenViewModel.menuItems.collect { items ->
                        latestMenu = items
                        renderMenu()
                        updateCartBar()
                    }
                }
                launch {
                    canteenViewModel.cartQuantities.collect { qtyMap ->
                        adapter.updateQuantities(qtyMap)
                        updateCartBar()
                    }
                }
                launch {
                    canteenViewModel.events.collect { event ->
                        when (event) {
                            is CanteenEvent.OrderPlaced -> {
                                Snackbar.make(
                                    binding.root,
                                    "Order ${event.order.orderNumber} placed! Track it in Activities.",
                                    Snackbar.LENGTH_LONG
                                ).show()
                                canteenViewModel.clearEvent()
                            }
                            is CanteenEvent.Message -> {
                                Snackbar.make(binding.root, event.text, Snackbar.LENGTH_LONG).show()
                                canteenViewModel.clearEvent()
                            }
                            else -> Unit
                        }
                    }
                }
            }
        }
    }

    private fun renderMenu() {
        val filtered = if (selectedCategory == "All") {
            latestMenu
        } else {
            latestMenu.filter { it.category == selectedCategory }
        }
        adapter.submitList(filtered)
    }

    private fun updateCartBar() {
        val entries = canteenViewModel.currentCartEntries()
        val count = entries.sumOf { it.quantity }
        val total = entries.sumOf { it.item.priceInr * it.quantity }
        binding.cardCartBar.isVisible = count > 0
        binding.tvCartSummary.text = "$count item(s) • ₹$total"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
