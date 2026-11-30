package com.queueless.college.ui.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.queueless.college.R
import com.queueless.college.databinding.FragmentAdminServicesBinding
import com.queueless.college.ui.admin.AdminViewModel
import kotlinx.coroutines.launch

class AdminServicesFragment : Fragment() {

    private var _binding: FragmentAdminServicesBinding? = null
    private val binding get() = _binding!!
    private val adminViewModel: AdminViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminServicesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = AdminServiceAdapter { service ->
            findNavController().navigate(
                R.id.action_admin_services_to_detail,
                bundleOf("serviceId" to service.serviceId)
            )
        }
        binding.rvAdminServices.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAdminServices.adapter = adapter

        binding.btnBackServices.setOnClickListener {
            findNavController().popBackStack()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    adminViewModel.services.collect { list ->
                        adapter.submitList(list)
                    }
                }
                launch {
                    adminViewModel.allTokens.collect { tokens ->
                        adapter.updateTokens(tokens)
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
