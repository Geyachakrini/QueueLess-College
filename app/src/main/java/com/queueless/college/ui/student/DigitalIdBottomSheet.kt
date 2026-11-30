package com.queueless.college.ui.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.queueless.college.core.QrCodeGenerator
import com.queueless.college.data.model.UserProfile
import com.queueless.college.databinding.BottomSheetDigitalIdBinding

class DigitalIdBottomSheet(
    private val profile: UserProfile
) : BottomSheetDialogFragment() {

    private var _binding: BottomSheetDigitalIdBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetDigitalIdBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvIdName.text = profile.name
        binding.tvIdNumber.text = "ID: ${profile.studentId}"
        binding.tvIdDeptSem.text = "${profile.department} • ${profile.semester}"

        val qrPayload = "QLC:CAMPUS_ID:${profile.studentId}:${profile.userId}"
        binding.ivDigitalIdQr.setImageBitmap(QrCodeGenerator.generateBitmap(qrPayload, 520))

        binding.btnCloseDigitalId.setOnClickListener { dismiss() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
