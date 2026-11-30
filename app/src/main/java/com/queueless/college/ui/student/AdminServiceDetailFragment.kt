package com.queueless.college.ui.student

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
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.snackbar.Snackbar
import com.queueless.college.core.ServiceLocator
import com.queueless.college.databinding.FragmentAdminServiceDetailBinding
import com.queueless.college.ui.admin.AdminActionEvent
import com.queueless.college.ui.admin.AdminViewModel
import com.queueless.college.ui.auth.AuthViewModel
import kotlinx.coroutines.launch

class AdminServiceDetailFragment : Fragment() {

    private var _binding: FragmentAdminServiceDetailBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()
    private val adminViewModel: AdminViewModel by activityViewModels()
    private val checklistBoxes = mutableListOf<MaterialCheckBox>()
    private var checklistPopulatedForId: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminServiceDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val serviceId = arguments?.getString("serviceId").orEmpty()
        binding.btnBackDetail.setOnClickListener { findNavController().popBackStack() }

        binding.btnGenerateToken.setOnClickListener {
            val user = authViewModel.currentUser.value ?: return@setOnClickListener
            if (checklistBoxes.any { !it.isChecked }) {
                Snackbar.make(
                    binding.root,
                    "Please confirm all required documents in the checklist first.",
                    Snackbar.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            val notes = binding.etTokenNotes.text?.toString().orEmpty()
            adminViewModel.bookToken(user, serviceId, notes)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    adminViewModel.services.collect { services ->
                        val service = services.firstOrNull { it.serviceId == serviceId } ?: return@collect
                        binding.tvDetailDeptCounter.text =
                            "${service.departmentName} • ${service.counterName}"
                        binding.tvDetailServiceName.text = service.serviceName
                        binding.tvDetailDesc.text = service.description
                        binding.btnGenerateToken.isEnabled = service.isCounterOpen
                        binding.btnGenerateToken.text = if (service.isCounterOpen) {
                            "Generate Digital Token"
                        } else {
                            "Counter Closed"
                        }

                        if (checklistPopulatedForId != service.serviceId) {
                            checklistPopulatedForId = service.serviceId
                            binding.layoutChecklistContainer.removeAllViews()
                            checklistBoxes.clear()
                            service.requiredDocumentsList().forEach { docName ->
                                val cb = MaterialCheckBox(requireContext()).apply {
                                    text = docName
                                    textSize = 14f
                                }
                                checklistBoxes.add(cb)
                                binding.layoutChecklistContainer.addView(cb)
                            }
                        }
                    }
                }
                launch {
                    adminViewModel.allTokens.collect { tokens ->
                        val serviceTokens = tokens.filter { it.serviceId == serviceId }
                        val called = serviceTokens.lastOrNull { it.tokenStatus == "CALLED" }
                        val waiting = serviceTokens.count { it.tokenStatus == "WAITING" }
                        val service = adminViewModel.services.value.firstOrNull { it.serviceId == serviceId }
                        val avg = service?.avgDurationMinutes ?: 5
                        val estWait = waiting * avg
                        binding.tvNowServing.text = called?.tokenNumber ?: "—"
                        binding.tvWaitingAhead.text = waiting.toString()
                        binding.tvEstimatedWait.text = "~${estWait}m"

                        val nextClassMins = ServiceLocator.preferences.nextClassInMinutes
                        val showOverlap = nextClassMins > 0 && estWait >= nextClassMins
                        binding.bannerClassOverlapWarning.isVisible = showOverlap
                        if (showOverlap) {
                            binding.tvClassOverlapMessage.text =
                                "Your next class begins in $nextClassMins min, while estimated wait is ~$estWait min. This booking may overlap with your lecture."
                        }
                    }
                }
                launch {
                    adminViewModel.events.collect { event ->
                        when (event) {
                            is AdminActionEvent.TokenBooked -> {
                                Snackbar.make(
                                    binding.root,
                                    "Token ${event.token.tokenNumber} generated! Check My Active Activities.",
                                    Snackbar.LENGTH_LONG
                                ).show()
                                adminViewModel.clearEvent()
                                findNavController().popBackStack()
                            }
                            is AdminActionEvent.Message -> {
                                Snackbar.make(binding.root, event.text, Snackbar.LENGTH_LONG).show()
                                adminViewModel.clearEvent()
                            }
                            else -> Unit
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
