package com.queueless.college.ui.canteen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.queueless.college.R
import com.queueless.college.databinding.BottomSheetCartBinding
import com.queueless.college.ui.auth.AuthViewModel

class CartBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetCartBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()
    private val canteenViewModel: CanteenViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val entries = canteenViewModel.currentCartEntries()
        val total = entries.sumOf { it.item.priceInr * it.quantity }
        binding.tvCartItemsList.text = entries.joinToString("\n") {
            "• ${it.quantity}x ${it.item.name} — ₹${it.item.priceInr * it.quantity}"
        }
        binding.tvCartTotal.text = "Total: ₹$total"

        binding.btnPlaceOrder.setOnClickListener {
            val user = authViewModel.currentUser.value ?: return@setOnClickListener
            val slot = when (binding.chipGroupPickupSlot.checkedChipId) {
                R.id.chipSlotBreak -> "11:30 AM Break"
                R.id.chipSlotLunch -> "1:15 PM Lunch"
                else -> "ASAP (~10m)"
            }
            canteenViewModel.placeOrder(user, slot)
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
