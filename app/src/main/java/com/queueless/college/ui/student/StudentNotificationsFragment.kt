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
import com.queueless.college.databinding.FragmentStudentNotificationsBinding
import kotlinx.coroutines.launch

class StudentNotificationsFragment : Fragment() {

    private var _binding: FragmentStudentNotificationsBinding? = null
    private val binding get() = _binding!!
    private val hubViewModel: StudentHubViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentNotificationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = NotificationAdapter { notification ->
            if (!notification.isRead) {
                hubViewModel.markNotificationRead(notification.notificationId)
            }
        }
        binding.rvNotifications.layoutManager = LinearLayoutManager(requireContext())
        binding.rvNotifications.adapter = adapter

        binding.btnMarkAllRead.setOnClickListener {
            hubViewModel.markAllNotificationsRead()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                hubViewModel.notifications.collect { list ->
                    adapter.submitList(list)
                    binding.tvEmptyNotifications.isVisible = list.isEmpty()
                    binding.btnMarkAllRead.isEnabled = list.any { !it.isRead }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
