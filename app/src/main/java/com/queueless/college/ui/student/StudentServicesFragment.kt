package com.queueless.college.ui.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.queueless.college.R
import com.queueless.college.databinding.FragmentStudentServicesBinding
import kotlin.random.Random

class StudentServicesFragment : Fragment() {

    private var _binding: FragmentStudentServicesBinding? = null
    private val binding get() = _binding!!
    private val hubViewModel: StudentHubViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentServicesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnQuickAdminToken.setOnClickListener {
            findNavController().navigate(R.id.action_services_to_admin_services)
        }

        binding.btnQuickCanteenOrder.setOnClickListener {
            findNavController().navigate(R.id.action_services_to_canteen_menu)
        }

        binding.btnQuickLibraryReserve.setOnClickListener {
            findNavController().navigate(R.id.action_services_to_library_catalog)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
