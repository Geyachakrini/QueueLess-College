package com.queueless.college.ui.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.Navigation
import com.queueless.college.R
import com.queueless.college.core.ServiceLocator
import com.queueless.college.databinding.FragmentStudentProfileBinding
import com.queueless.college.ui.auth.AuthViewModel
import kotlinx.coroutines.launch

class StudentProfileFragment : Fragment() {

    private var _binding: FragmentStudentProfileBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()
    private val hubViewModel: StudentHubViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.switchDarkTheme.isChecked = ServiceLocator.preferences.isDarkModeEnabled
        binding.switchDarkTheme.setOnCheckedChangeListener { _, isChecked ->
            ServiceLocator.preferences.isDarkModeEnabled = isChecked
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        val currentClassMins = ServiceLocator.preferences.nextClassInMinutes
        binding.chipGroupNextClass.check(
            when (currentClassMins) {
                10 -> R.id.chipClass10
                30 -> R.id.chipClass30
                else -> R.id.chipClassNone
            }
        )
        binding.chipGroupNextClass.setOnCheckedStateChangeListener { _, checkedIds ->
            ServiceLocator.preferences.nextClassInMinutes = when {
                checkedIds.contains(R.id.chipClass10) -> 10
                checkedIds.contains(R.id.chipClass30) -> 30
                else -> 0
            }
        }

        binding.btnProfileDigitalId.setOnClickListener {
            authViewModel.currentUser.value?.let { profile ->
                DigitalIdBottomSheet(profile).show(childFragmentManager, "digital_id")
            }
        }

        binding.btnGiveFeedback.setOnClickListener {
            FeedbackBottomSheet().show(childFragmentManager, "feedback_sheet")
        }

        binding.btnSignOutProfile.setOnClickListener {
            authViewModel.signOut()
            Navigation.findNavController(requireActivity(), R.id.nav_host_fragment)
                .navigate(R.id.action_student_to_login)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    authViewModel.currentUser.collect { user ->
                        if (user != null) {
                            binding.tvProfileName.text = user.name
                            binding.tvProfileEmail.text = user.email
                            binding.tvProfileDetails.text =
                                "${user.studentId} • ${user.department} • ${user.semester}"
                        }
                    }
                }
                launch {
                    hubViewModel.rewardPoints.collect { pts ->
                        binding.tvProfileRewards.text = "$pts points • Smart Collector Badge"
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
