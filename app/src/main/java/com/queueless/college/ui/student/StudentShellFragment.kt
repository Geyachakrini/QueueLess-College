package com.queueless.college.ui.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.queueless.college.R
import com.queueless.college.databinding.FragmentStudentShellBinding
import com.queueless.college.ui.auth.AuthViewModel
import kotlinx.coroutines.launch

class StudentShellFragment : Fragment() {

    private var _binding: FragmentStudentShellBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()
    private val hubViewModel: StudentHubViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentShellBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val navHost = childFragmentManager
            .findFragmentById(R.id.student_tabs_nav_host) as NavHostFragment
        binding.bottomNavStudent.setupWithNavController(navHost.navController)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    authViewModel.currentUser.collect { user ->
                        if (user != null) {
                            hubViewModel.bindUser(user.userId)
                        }
                    }
                }
                launch {
                    hubViewModel.unreadNotificationCount.collect { count ->
                        val badge = binding.bottomNavStudent.getOrCreateBadge(R.id.studentNotificationsTab)
                        badge.backgroundColor = ContextCompat.getColor(requireContext(), R.color.ql_canteen_accent)
                        badge.badgeTextColor = ContextCompat.getColor(requireContext(), android.R.color.white)
                        badge.isVisible = count > 0
                        badge.number = count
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
