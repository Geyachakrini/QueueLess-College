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
import com.google.android.material.snackbar.Snackbar
import com.queueless.college.R
import com.queueless.college.data.local.entity.ActivityItemEntity
import com.queueless.college.databinding.FragmentStudentActivitiesBinding
import kotlinx.coroutines.launch

class StudentActivitiesFragment : Fragment() {

    private var _binding: FragmentStudentActivitiesBinding? = null
    private val binding get() = _binding!!
    private val hubViewModel: StudentHubViewModel by activityViewModels()
    private var showOnlyActive = true
    private var latestAllItems: List<ActivityItemEntity> = emptyList()
    private lateinit var adapter: ActivityAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentActivitiesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = ActivityAdapter(
            onShowQrClick = { activity ->
                QrPassBottomSheet(activity).show(childFragmentManager, "qr_pass")
            },
            onCancelClick = { activity ->
                hubViewModel.cancelActivity(activity.activityId)
                Snackbar.make(
                    binding.root,
                    "${activity.referenceCode} cancelled",
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        )
        binding.rvActivities.layoutManager = LinearLayoutManager(requireContext())
        binding.rvActivities.adapter = adapter

        binding.chipGroupActivityFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            showOnlyActive = checkedIds.contains(R.id.chipFilterActive)
            renderFiltered()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                hubViewModel.allActivities.collect { items ->
                    latestAllItems = items
                    renderFiltered()
                }
            }
        }
    }

    private fun renderFiltered() {
        val activeStatuses = setOf("WAITING", "CALLED", "PREPARING", "READY")
        val filtered = if (showOnlyActive) {
            latestAllItems.filter { it.status in activeStatuses }
        } else {
            latestAllItems
        }
        adapter.submitList(filtered)
        binding.tvEmptyActivities.isVisible = filtered.isEmpty()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
