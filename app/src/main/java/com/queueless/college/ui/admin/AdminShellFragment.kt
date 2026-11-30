package com.queueless.college.ui.admin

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
import com.queueless.college.R
import com.queueless.college.core.ServiceLocator
import com.queueless.college.data.repository.AuthOutcome
import com.queueless.college.data.repository.RoomAuthRepository
import com.queueless.college.databinding.DialogAddBookBinding
import com.queueless.college.databinding.DialogCreateStaffBinding
import com.queueless.college.databinding.FragmentAdminShellBinding
import com.queueless.college.ui.auth.AuthViewModel
import com.queueless.college.ui.canteen.CanteenViewModel
import com.queueless.college.ui.library.LibraryEvent
import com.queueless.college.ui.library.LibraryViewModel
import kotlinx.coroutines.launch

class AdminShellFragment : Fragment() {

    private var _binding: FragmentAdminShellBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()
    private val adminViewModel: AdminViewModel by activityViewModels()
    private val canteenViewModel: CanteenViewModel by activityViewModels()
    private val libraryViewModel: LibraryViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminShellBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val counterAdapter = AdminCounterAdapter { service, isOpen ->
            adminViewModel.setCounterOpen(service.serviceId, isOpen)
        }
        binding.rvAdminCounters.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAdminCounters.adapter = counterAdapter

        val menuAdapter = AdminMenuAdapter { item, isAvailable ->
            viewLifecycleOwner.lifecycleScope.launch {
                ServiceLocator.canteenRepository.setItemAvailability(item.itemId, isAvailable)
            }
        }
        binding.rvAdminMenu.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAdminMenu.adapter = menuAdapter

        val bookAdapter = AdminBookAdapter { book, newAvailable ->
            libraryViewModel.setBookAvailableCopies(book.bookId, newAvailable)
        }
        binding.rvAdminBooks.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAdminBooks.adapter = bookAdapter

        val feedbackAdapter = AdminFeedbackAdapter()
        binding.rvAdminFeedback.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAdminFeedback.adapter = feedbackAdapter

        binding.chipGroupAdminSection.setOnCheckedStateChangeListener { _, checkedIds ->
            val isCounters = checkedIds.contains(R.id.chipAdminCounters)
            val isMenu = checkedIds.contains(R.id.chipAdminMenu)
            val isLibrary = checkedIds.contains(R.id.chipAdminLibrary)
            val isFeedback = checkedIds.contains(R.id.chipAdminFeedback)

            binding.rvAdminCounters.isVisible = isCounters
            binding.rvAdminMenu.isVisible = isMenu
            binding.btnAdminAddBook.isVisible = isLibrary
            binding.rvAdminBooks.isVisible = isLibrary
            binding.rvAdminFeedback.isVisible = isFeedback

            when {
                isMenu -> {
                    binding.tvAdminSectionTitle.text = "Canteen Menu Availability"
                    binding.tvAdminSectionSubtitle.text =
                        "Mark items Available or Sold Out — Student menu updates immediately."
                }
                isLibrary -> {
                    binding.tvAdminSectionTitle.text = "Library Inventory Controls"
                    binding.tvAdminSectionSubtitle.text =
                        "Adjust available copies or add new books — Student catalog updates immediately."
                }
                isFeedback -> {
                    binding.tvAdminSectionTitle.text = "Student Feedback"
                    binding.tvAdminSectionSubtitle.text =
                        "Ratings and comments submitted across campus services."
                }
                else -> {
                    binding.tvAdminSectionTitle.text = "Counter & Service Controls"
                    binding.tvAdminSectionSubtitle.text =
                        "Toggle any counter live — Student booking updates immediately."
                }
            }
        }

        binding.btnAdminAddBook.setOnClickListener {
            showAddBookDialog()
        }

        binding.btnCreateStaffAccount.setOnClickListener {
            showCreateStaffDialog()
        }

        binding.btnSignOutAdmin.setOnClickListener {
            authViewModel.signOut()
            findNavController().navigate(R.id.action_admin_to_login)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    authViewModel.currentUser.collect { user ->
                        if (user != null) {
                            binding.tvAdminName.text = user.name
                            binding.tvAdminEmail.text = "${user.studentId} • ${user.email}"
                        }
                    }
                }
                launch {
                    adminViewModel.services.collect { list ->
                        counterAdapter.submitList(list)
                        val openCount = list.count { it.isCounterOpen }
                        binding.tvAdminOpenCounters.text = "$openCount/${list.size}"
                    }
                }
                launch {
                    adminViewModel.allTokens.collect { tokens ->
                        val active = tokens.count { it.tokenStatus in setOf("WAITING", "CALLED") }
                        val done = tokens.count { it.tokenStatus == "COMPLETED" }
                        binding.tvAdminActiveTokens.text = active.toString()
                        binding.tvAdminCompletedTokens.text = done.toString()
                    }
                }
                launch {
                    canteenViewModel.menuItems.collect { items ->
                        menuAdapter.submitList(items)
                    }
                }
                launch {
                    libraryViewModel.books.collect { books ->
                        bookAdapter.submitList(books)
                    }
                }
                launch {
                    libraryViewModel.events.collect { event ->
                        if (event is LibraryEvent.Message) {
                            Snackbar.make(binding.root, event.text, Snackbar.LENGTH_SHORT).show()
                            libraryViewModel.clearEvent()
                        }
                    }
                }
                launch {
                    ServiceLocator.feedbackRepository.observeAllFeedback().collect { list ->
                        feedbackAdapter.submitList(list)
                    }
                }
            }
        }
    }

    private fun showAddBookDialog() {
        val dialogBinding = DialogAddBookBinding.inflate(layoutInflater)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Add Library Book")
            .setView(dialogBinding.root)
            .setPositiveButton("Add") { _, _ ->
                val title = dialogBinding.etBookTitle.text?.toString().orEmpty().trim()
                val author = dialogBinding.etBookAuthor.text?.toString().orEmpty().trim()
                val subject = dialogBinding.etBookSubject.text?.toString().orEmpty().trim()
                val shelf = dialogBinding.etBookShelf.text?.toString().orEmpty().trim()
                val copies = dialogBinding.etBookCopies.text?.toString()?.toIntOrNull() ?: 1

                if (title.isEmpty() || author.isEmpty() || subject.isEmpty() || shelf.isEmpty()) {
                    Snackbar.make(binding.root, "Fill all book fields.", Snackbar.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                libraryViewModel.addBook(title, author, subject, shelf, copies)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showCreateStaffDialog() {
        val dialogBinding = DialogCreateStaffBinding.inflate(layoutInflater)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Create Staff Account")
            .setView(dialogBinding.root)
            .setPositiveButton("Create") { _, _ ->
                val name = dialogBinding.etStaffName.text?.toString().orEmpty().trim()
                val email = dialogBinding.etStaffEmail.text?.toString().orEmpty().trim()
                val staffId = dialogBinding.etStaffId.text?.toString().orEmpty().trim()
                val dept = dialogBinding.etStaffDept.text?.toString().orEmpty().trim()
                val pass = dialogBinding.etStaffPassword.text?.toString().orEmpty()

                if (name.isEmpty() || email.isEmpty() || staffId.isEmpty() || pass.length < 6) {
                    Snackbar.make(
                        binding.root,
                        "Fill all fields (password min 6 chars).",
                        Snackbar.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }
                val repo = ServiceLocator.authRepository as? RoomAuthRepository
                if (repo == null) {
                    Snackbar.make(binding.root, "Only available in local mode.", Snackbar.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                viewLifecycleOwner.lifecycleScope.launch {
                    when (val res = repo.createStaffAccount(name, email, staffId, dept, pass)) {
                        is AuthOutcome.Success -> Snackbar.make(
                            binding.root,
                            "Staff account ${res.data.email} created! Sign in with it anytime.",
                            Snackbar.LENGTH_LONG
                        ).show()
                        is AuthOutcome.Error -> Snackbar.make(
                            binding.root,
                            res.message,
                            Snackbar.LENGTH_LONG
                        ).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
