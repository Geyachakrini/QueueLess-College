package com.queueless.college.ui.staff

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
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.queueless.college.R
import com.queueless.college.data.local.entity.AdminTokenEntity
import com.queueless.college.databinding.FragmentStaffShellBinding
import com.queueless.college.ui.admin.AdminActionEvent
import com.queueless.college.ui.admin.AdminViewModel
import com.queueless.college.ui.auth.AuthViewModel
import com.queueless.college.ui.canteen.CanteenEvent
import com.queueless.college.ui.canteen.CanteenViewModel
import com.queueless.college.ui.library.LibraryEvent
import com.queueless.college.ui.library.LibraryViewModel
import kotlinx.coroutines.launch

class StaffShellFragment : Fragment() {

    private var _binding: FragmentStaffShellBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()
    private val adminViewModel: AdminViewModel by activityViewModels()
    private val canteenViewModel: CanteenViewModel by activityViewModels()
    private val libraryViewModel: LibraryViewModel by activityViewModels()

    private var showTokenHistory = false
    private var showOrderHistory = false
    private var latestTokens: List<AdminTokenEntity> = emptyList()
    private var latestOrders: List<com.queueless.college.data.local.entity.CanteenOrderEntity> = emptyList()
    private lateinit var tokenAdapter: StaffTokenAdapter
    private lateinit var orderAdapter: StaffOrderAdapter

    private val qrScannerLauncher = registerForActivityResult(ScanContract()) { result ->
        val contents = result.contents
        if (!contents.isNullOrBlank()) {
            binding.etVerifyToken.setText(contents)
            verifyCodeForActiveTab(contents)
        } else {
            Snackbar.make(
                binding.root,
                "No QR code detected. Try again or enter manually.",
                Snackbar.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStaffShellBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tokenAdapter = StaffTokenAdapter(
            onSkipOrRecallClick = { token ->
                if (token.tokenStatus == "SKIPPED") {
                    adminViewModel.recallToken(token.tokenId)
                } else {
                    adminViewModel.skipToken(token.tokenId)
                }
            },
            onCompleteClick = { token ->
                adminViewModel.completeToken(token.tokenId)
            }
        )
        binding.rvStaffTokens.layoutManager = LinearLayoutManager(requireContext())
        binding.rvStaffTokens.adapter = tokenAdapter

        orderAdapter = StaffOrderAdapter(
            onAdvanceStatus = { order, nextStatus ->
                canteenViewModel.updateOrderStatus(order.orderId, nextStatus)
            },
            onRejectOrder = { order ->
                canteenViewModel.updateOrderStatus(order.orderId, "REJECTED")
            }
        )
        binding.rvStaffOrders.layoutManager = LinearLayoutManager(requireContext())
        binding.rvStaffOrders.adapter = orderAdapter

        binding.chipShowCompletedTokens.setOnCheckedChangeListener { _, isChecked ->
            showTokenHistory = isChecked
            renderTokens()
        }

        binding.chipShowCompletedOrders.setOnCheckedChangeListener { _, isChecked ->
            showOrderHistory = isChecked
            renderOrders()
        }

        val reservationAdapter = StaffReservationAdapter(
            onIssueBook = { res -> libraryViewModel.issueBook(res.reservationId) },
            onReturnBook = { res -> libraryViewModel.returnBook(res.reservationId) }
        )
        binding.rvStaffLibrary.layoutManager = LinearLayoutManager(requireContext())
        binding.rvStaffLibrary.adapter = reservationAdapter

        binding.chipGroupStaffMode.setOnCheckedStateChangeListener { _, checkedIds ->
            val isQueue = checkedIds.contains(R.id.chipStaffQueueMode)
            val isCanteen = checkedIds.contains(R.id.chipStaffCanteenMode)
            val isLibrary = checkedIds.contains(R.id.chipStaffLibraryMode)
            binding.layoutStaffQueueSection.isVisible = isQueue
            binding.layoutStaffCanteenSection.isVisible = isCanteen
            binding.layoutStaffLibrarySection.isVisible = isLibrary
            binding.tilVerifyCode.hint = when {
                isCanteen -> "Verify Order # or QR code"
                isLibrary -> "Verify Reservation # or QR code"
                else -> "Verify Token # or QR code"
            }
        }

        binding.btnCallNextToken.setOnClickListener {
            adminViewModel.callNextToken()
        }

        binding.btnScanQr.setOnClickListener {
            val prompt = when {
                binding.chipStaffCanteenMode.isChecked -> "Scan Canteen Order QR Pass"
                binding.chipStaffLibraryMode.isChecked -> "Scan Library Reservation QR Pass"
                else -> "Scan Student Queue Pass QR"
            }
            val options = ScanOptions().apply {
                setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                setPrompt(prompt)
                setBeepEnabled(true)
                setOrientationLocked(false)
            }
            qrScannerLauncher.launch(options)
        }

        binding.btnVerifyToken.setOnClickListener {
            val code = binding.etVerifyToken.text?.toString().orEmpty()
            if (code.isBlank()) {
                Snackbar.make(binding.root, "Enter a code or scan a QR pass.", Snackbar.LENGTH_SHORT).show()
            } else {
                verifyCodeForActiveTab(code)
            }
        }

        binding.btnSignOutStaff.setOnClickListener {
            authViewModel.signOut()
            findNavController().navigate(R.id.action_staff_to_login)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    authViewModel.currentUser.collect { user ->
                        if (user != null) {
                            binding.tvStaffName.text = user.name
                            binding.tvStaffDepartment.text = "${user.studentId} • ${user.department}"
                        }
                    }
                }
                launch {
                    adminViewModel.allTokens.collect { tokens ->
                        latestTokens = tokens
                        val serving = tokens.lastOrNull { it.tokenStatus == "CALLED" }
                        val waiting = tokens.count { it.tokenStatus == "WAITING" }
                        val done = tokens.count { it.tokenStatus == "COMPLETED" }

                        binding.tvStaffServing.text = serving?.tokenNumber ?: "—"
                        binding.tvStaffWaitingCount.text = waiting.toString()
                        binding.tvStaffDoneCount.text = done.toString()
                        renderTokens()
                    }
                }
                launch {
                    canteenViewModel.allOrders.collect { orders ->
                        latestOrders = orders
                        renderOrders()
                    }
                }
                launch {
                    libraryViewModel.reservations.collect { list ->
                        reservationAdapter.submitList(
                            list.filter { it.status in setOf("RESERVED", "WAITLISTED", "ISSUED") }
                        )
                    }
                }
                launch {
                    libraryViewModel.events.collect { event ->
                        when (event) {
                            is LibraryEvent.Message -> {
                                Snackbar.make(binding.root, event.text, Snackbar.LENGTH_SHORT).show()
                                libraryViewModel.clearEvent()
                            }
                            is LibraryEvent.VerifiedReservation -> {
                                val r = event.reservation
                                val builder = MaterialAlertDialogBuilder(requireContext())
                                    .setTitle("Verified: ${r.reservationCode}")
                                    .setMessage(
                                        "Student: ${r.studentName} (${r.studentId})\n" +
                                            "Book: ${r.bookTitle}\n" +
                                            "Shelf: ${r.shelfLocation}\n" +
                                            "Status: ${r.status}"
                                    )
                                    .setNegativeButton("Close", null)
                                when (r.status) {
                                    "RESERVED" -> builder.setPositiveButton("Issue Book") { _, _ ->
                                        libraryViewModel.issueBook(r.reservationId)
                                    }
                                    "ISSUED" -> builder.setPositiveButton("Mark Returned") { _, _ ->
                                        libraryViewModel.returnBook(r.reservationId)
                                    }
                                }
                                builder.show()
                                libraryViewModel.clearEvent()
                            }
                            null -> Unit
                        }
                    }
                }
                launch {
                    adminViewModel.events.collect { event ->
                        when (event) {
                            is AdminActionEvent.Message -> {
                                Snackbar.make(binding.root, event.text, Snackbar.LENGTH_SHORT).show()
                                adminViewModel.clearEvent()
                            }
                            is AdminActionEvent.VerifiedToken -> {
                                val t = event.token
                                MaterialAlertDialogBuilder(requireContext())
                                    .setTitle("Verified: ${t.tokenNumber}")
                                    .setMessage(
                                        "Student: ${t.studentName} (${t.studentId})\n" +
                                            "Service: ${t.serviceName}\n" +
                                            "Token Status: ${t.tokenStatus}\n" +
                                            "Application: ${t.applicationStatus}"
                                    )
                                    .setPositiveButton("Mark Completed") { _, _ ->
                                        adminViewModel.completeToken(t.tokenId)
                                    }
                                    .setNegativeButton("Close", null)
                                    .show()
                                adminViewModel.clearEvent()
                            }
                            else -> Unit
                        }
                    }
                }
                launch {
                    canteenViewModel.events.collect { event ->
                        when (event) {
                            is CanteenEvent.Message -> {
                                Snackbar.make(binding.root, event.text, Snackbar.LENGTH_SHORT).show()
                                canteenViewModel.clearEvent()
                            }
                            is CanteenEvent.VerifiedOrder -> {
                                val o = event.order
                                val nextStatus = when (o.orderStatus) {
                                    "PLACED" -> "ACCEPTED"
                                    "ACCEPTED" -> "PREPARING"
                                    "PREPARING" -> "READY"
                                    "READY" -> "COLLECTED"
                                    else -> null
                                }
                                val actionLabel = when (nextStatus) {
                                    "ACCEPTED" -> "Accept Order"
                                    "PREPARING" -> "Mark Preparing"
                                    "READY" -> "Mark Ready"
                                    "COLLECTED" -> "Mark Collected"
                                    else -> null
                                }
                                val builder = MaterialAlertDialogBuilder(requireContext())
                                    .setTitle("Verified: Order ${o.orderNumber}")
                                    .setMessage(
                                        "Student: ${o.studentName} (${o.studentId})\n" +
                                            "Items: ${o.itemsSummary}\n" +
                                            "Slot: ${o.pickupSlot}\n" +
                                            "Total: ₹${o.totalAmountInr}\n" +
                                            "Status: ${o.orderStatus}"
                                    )
                                    .setNegativeButton("Close", null)
                                if (nextStatus != null && actionLabel != null) {
                                    builder.setPositiveButton(actionLabel) { _, _ ->
                                        canteenViewModel.updateOrderStatus(o.orderId, nextStatus)
                                    }
                                }
                                builder.show()
                                canteenViewModel.clearEvent()
                            }
                            else -> Unit
                        }
                    }
                }
            }
        }
    }

    private fun verifyCodeForActiveTab(code: String) {
        when {
            binding.chipStaffCanteenMode.isChecked -> canteenViewModel.verifyOrder(code)
            binding.chipStaffLibraryMode.isChecked -> libraryViewModel.verifyReservation(code)
            else -> adminViewModel.verifyTokenCode(code)
        }
    }

    private fun renderTokens() {
        val visible = if (showTokenHistory) {
            latestTokens
        } else {
            latestTokens.filter { it.tokenStatus in setOf("CALLED", "WAITING", "SKIPPED") }
        }
        val ordered = visible.sortedWith(
            compareBy<AdminTokenEntity> {
                when (it.tokenStatus) {
                    "CALLED" -> 0
                    "WAITING" -> 1
                    "SKIPPED" -> 2
                    else -> 3
                }
            }.thenBy { it.createdAt }
        )
        tokenAdapter.submitList(ordered)
    }

    private fun renderOrders() {
        val visible = if (showOrderHistory) {
            latestOrders
        } else {
            latestOrders.filter { it.orderStatus in setOf("PLACED", "ACCEPTED", "PREPARING", "READY") }
        }
        orderAdapter.submitList(visible)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
