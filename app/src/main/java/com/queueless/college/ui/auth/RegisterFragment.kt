package com.queueless.college.ui.auth

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.queueless.college.R
import com.queueless.college.data.repository.RegistrationRequest
import com.queueless.college.databinding.FragmentRegisterBinding
import kotlinx.coroutines.launch

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val departments = listOf(
            "Computer Science",
            "Information Science",
            "Electronics & Comm.",
            "Mechanical Engg.",
            "Civil Engg.",
            "Business Admin"
        )
        val semesters = (1..8).map { "Semester $it" }

        binding.actvDepartment.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, departments)
        )
        binding.actvDepartment.setText(departments.first(), false)

        binding.actvSemester.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, semesters)
        )
        binding.actvSemester.setText(semesters.first(), false)

        binding.btnCreateAccount.setOnClickListener { submitRegistration() }
        binding.btnBackToLogin.setOnClickListener { findNavController().popBackStack() }

        observeAuthState()
    }

    private fun submitRegistration() {
        val fullName = binding.etFullName.text?.toString().orEmpty().trim()
        val email = binding.etEmail.text?.toString().orEmpty().trim()
        val studentId = binding.etStudentId.text?.toString().orEmpty().trim()
        val department = binding.actvDepartment.text?.toString().orEmpty().trim()
        val semester = binding.actvSemester.text?.toString().orEmpty().trim()
        val password = binding.etPassword.text?.toString().orEmpty()
        val confirmPassword = binding.etConfirmPassword.text?.toString().orEmpty()

        binding.tilFullName.error = null
        binding.tilEmail.error = null
        binding.tilStudentId.error = null
        binding.tilPassword.error = null
        binding.tilConfirmPassword.error = null

        var isValid = true
        if (fullName.isEmpty()) {
            binding.tilFullName.error = getString(R.string.err_name_required)
            isValid = false
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = getString(R.string.err_email_invalid)
            isValid = false
        }
        if (studentId.isEmpty()) {
            binding.tilStudentId.error = getString(R.string.err_student_id_required)
            isValid = false
        }
        if (password.length < 6) {
            binding.tilPassword.error = getString(R.string.err_password_short)
            isValid = false
        }
        if (confirmPassword != password) {
            binding.tilConfirmPassword.error = getString(R.string.err_password_mismatch)
            isValid = false
        }

        if (isValid) {
            authViewModel.registerStudent(
                RegistrationRequest(
                    fullName = fullName,
                    email = email,
                    studentId = studentId,
                    department = department,
                    semester = semester,
                    password = password
                )
            )
        }
    }

    private fun observeAuthState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                authViewModel.uiState.collect { state ->
                    val isLoading = state is AuthUiState.Loading
                    binding.progressRegister.isVisible = isLoading
                    binding.btnCreateAccount.isEnabled = !isLoading

                    when (state) {
                        is AuthUiState.Authenticated -> {
                            findNavController().navigate(R.id.action_register_to_student)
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
