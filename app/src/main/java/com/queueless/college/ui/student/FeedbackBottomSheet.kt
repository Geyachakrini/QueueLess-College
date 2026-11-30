package com.queueless.college.ui.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.snackbar.Snackbar
import com.queueless.college.R
import com.queueless.college.core.ServiceLocator
import com.queueless.college.databinding.BottomSheetFeedbackBinding
import com.queueless.college.ui.auth.AuthViewModel
import kotlinx.coroutines.launch

class FeedbackBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetFeedbackBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetFeedbackBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSubmitFeedback.setOnClickListener {
            val user = authViewModel.currentUser.value ?: return@setOnClickListener
            val serviceType = when (binding.chipGroupFeedbackService.checkedChipId) {
                R.id.chipFbCanteen -> "Smart Canteen"
                R.id.chipFbLibrary -> "Digital Library"
                else -> "Administration"
            }
            val rating = binding.ratingBarService.rating.toInt().coerceIn(1, 5)
            val comments = binding.etFeedbackComments.text?.toString().orEmpty()

            lifecycleScope.launch {
                ServiceLocator.feedbackRepository.submitFeedback(user, serviceType, rating, comments)
                parentFragment?.view?.let { root ->
                    Snackbar.make(root, "Thanks! +10 Campus Points awarded.", Snackbar.LENGTH_SHORT).show()
                }
                dismiss()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
