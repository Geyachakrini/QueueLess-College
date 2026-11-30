package com.queueless.college.ui.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.queueless.college.core.QrCodeGenerator
import com.queueless.college.data.local.entity.ActivityItemEntity
import com.queueless.college.databinding.BottomSheetQrPassBinding

class QrPassBottomSheet(
    private val activity: ActivityItemEntity
) : BottomSheetDialogFragment() {

    private var _binding: BottomSheetQrPassBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetQrPassBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvPassModule.text = "${activity.module} • ${activity.status}"
        binding.tvPassTitle.text = activity.title
        binding.tvPassRef.text = activity.referenceCode
        binding.tvPassSubtitle.text = activity.subtitle
        binding.tvPassEta.text = if (activity.estimatedMinutes > 0) {
            "Estimated wait/prep time: ~${activity.estimatedMinutes} mins (estimate)"
        } else {
            "Ready for verification at designated campus desk"
        }

        binding.ivPassQr.setImageBitmap(QrCodeGenerator.generateBitmap(activity.qrPayload, 520))
        binding.btnCloseQrPass.setOnClickListener { dismiss() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
