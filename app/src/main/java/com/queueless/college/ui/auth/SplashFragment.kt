package com.queueless.college.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.queueless.college.R
import com.queueless.college.data.model.UserRole
import com.queueless.college.databinding.FragmentSplashBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashFragment : Fragment() {

    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardBrandLogo.alpha = 0f
        binding.cardBrandLogo.scaleX = 0.85f
        binding.cardBrandLogo.scaleY = 0.85f
        binding.cardBrandLogo.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(420L)
            .start()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                authViewModel.uiState.collect { state ->
                    if (state is AuthUiState.Authenticated) {
                        val dest = when (state.profile.role) {
                            UserRole.STUDENT -> R.id.action_splash_to_student
                            UserRole.STAFF -> R.id.action_splash_to_staff
                            UserRole.ADMIN -> R.id.action_splash_to_admin
                        }
                        findNavController().navigate(dest)
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            delay(850L)
            authViewModel.checkExistingSession {
                if (!isAdded) return@checkExistingSession
                val target = if (authViewModel.hasCompletedOnboarding) {
                    R.id.action_splash_to_login
                } else {
                    R.id.action_splash_to_onboarding
                }
                findNavController().navigate(target)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
