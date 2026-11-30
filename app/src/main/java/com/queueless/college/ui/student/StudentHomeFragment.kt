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
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.queueless.college.R
import com.queueless.college.databinding.FragmentStudentHomeBinding
import com.queueless.college.ui.auth.AuthViewModel
import kotlinx.coroutines.launch
import java.util.Calendar

class StudentHomeFragment : Fragment() {

    private var _binding: FragmentStudentHomeBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()
    private val hubViewModel: StudentHubViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvGreetingTime.text = timeBasedGreeting()

        val adapter = ActivityAdapter(
            onShowQrClick = { activity ->
                QrPassBottomSheet(activity).show(childFragmentManager, "qr_pass")
            },
            onCancelClick = { activity ->
                hubViewModel.cancelActivity(activity.activityId)
            }
        )
        binding.rvHomeActiveActivities.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHomeActiveActivities.adapter = adapter

        val openDigitalId = {
            authViewModel.currentUser.value?.let { profile ->
                DigitalIdBottomSheet(profile).show(childFragmentManager, "digital_id")
            }
        }
        binding.cardDigitalIdShortcut.setOnClickListener { openDigitalId() }
        binding.btnOpenDigitalId.setOnClickListener { openDigitalId() }

        val jumpToServices = {
            requireActivity()
                .findViewById<BottomNavigationView>(R.id.bottomNavStudent)
                ?.selectedItemId = R.id.studentServicesTab
        }
        binding.cardModuleAdmin.setOnClickListener { jumpToServices() }
        binding.cardModuleCanteen.setOnClickListener { jumpToServices() }
        binding.cardModuleLibrary.setOnClickListener { jumpToServices() }

        binding.btnViewAllActivities.setOnClickListener {
            requireActivity()
                .findViewById<BottomNavigationView>(R.id.bottomNavStudent)
                ?.selectedItemId = R.id.studentActivitiesTab
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    authViewModel.currentUser.collect { user ->
                        if (user != null) {
                            binding.tvStudentName.text = user.name
                            binding.tvStudentMeta.text =
                                "${user.studentId} • ${user.department} • ${user.semester}"
                        }
                    }
                }
                launch {
                    hubViewModel.rewardPoints.collect { pts ->
                        binding.tvRewardPointsBadge.text = "$pts Campus Points"
                    }
                }
                launch {
                    hubViewModel.campusPulse.collect { pulse ->
                        binding.tvPulseAdminWait.text = pulse.adminWaitText
                        binding.tvPulseAdminLabel.text = pulse.adminLoadLabel
                        binding.tvPulseCanteenWait.text = pulse.canteenWaitText
                        binding.tvPulseCanteenLabel.text = pulse.canteenLoadLabel
                        binding.tvPulseLibraryAvail.text = pulse.libraryAvailText
                        binding.tvPulseLibraryLabel.text = pulse.libraryLoadLabel
                    }
                }
                launch {
                    hubViewModel.activeActivities.collect { list ->
                        val preview = list.take(3)
                        adapter.submitList(preview)
                        binding.tvEmptyHomeActivities.isVisible = preview.isEmpty()
                    }
                }
            }
        }
    }

    private fun timeBasedGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 12 -> "Good morning,"
            hour < 17 -> "Good afternoon,"
            else -> "Good evening,"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
