package com.queueless.college.ui.auth

import android.os.Bundle
import android.util.Patterns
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
import com.google.android.material.snackbar.Snackbar
import com.queueless.college.R
import com.queueless.college.data.model.UserRole
import com.queueless.college.databinding.FragmentLoginBinding
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardQuickDemo.isVisible = !authViewModel.isFirebaseConnected

        binding.btnSignIn.setOnClickListener { submitLogin() }
        binding.btnGoToRegister.setOnClickListener {
            authViewModel.clearTransientState()
            findNavController().navigate(R.id.action_login_to_register)
        }
        binding.btnForgotPassword.setOnClickListener {
            authViewModel.clearTransientState()
            findNavController().navigate(R.id.action_login_to_forgot)
        }

        binding.btnDemoStudent.setOnClickListener { authViewModel.signInDemo(UserRole.STUDENT) }
        binding.btnDemoStaff.setOnClickListener { authViewModel.signInDemo(UserRole.STAFF) }
        binding.btnDemoAdmin.setOnClickListener { authViewModel.signInDemo(UserRole.ADMIN) }

        observeAuthState()
    }

    private fun submitLogin() {
        val email = binding.etEmail.text?.toString().orEmpty().trim()
        val password = binding.etPassword.text?.toString().orEmpty()

        binding.tilEmail.error = null
        binding.tilPassword.error = null

        var isValid = true
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = getString(R.string.err_email_invalid)
            isValid = false
        }
        if (password.length < 6) {
            binding.tilPassword.error = getString(R.string.err_password_short)
            isValid = false
        }
        if (isValid) {
            authViewModel.signIn(email, password)
        }
    }

    private fun observeAuthState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                authViewModel.uiState.collect { state ->
                    val isLoading = state is AuthUiState.Loading
                    binding.progressLogin.isVisible = isLoading
                    binding.btnSignIn.isEnabled = !isLoading

                    when (state) {
                        is AuthUiState.Authenticated -> {
                            val destination = when (state.profile.role) {
                                UserRole.STUDENT -> R.id.action_login_to_student
                                UserRole.STAFF -> R.id.action_login_to_staff
                                UserRole.ADMIN -> R.id.action_login_to_admin
                            }
                            findNavController().navigate(destination)
                        }
                        is AuthUiState.Error -> {
                            Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                            authViewModel.clearTransientState()
                        }
                        else -> Unit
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
