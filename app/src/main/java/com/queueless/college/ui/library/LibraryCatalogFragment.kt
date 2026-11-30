package com.queueless.college.ui.library

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.queueless.college.data.local.entity.BookEntity
import com.queueless.college.databinding.FragmentLibraryCatalogBinding
import com.queueless.college.ui.auth.AuthViewModel
import kotlinx.coroutines.launch

class LibraryCatalogFragment : Fragment() {

    private var _binding: FragmentLibraryCatalogBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()
    private val libraryViewModel: LibraryViewModel by activityViewModels()
    private var latestBooks: List<BookEntity> = emptyList()
    private var queryText: String = ""
    private lateinit var adapter: BookAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLibraryCatalogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = BookAdapter { book ->
            val user = authViewModel.currentUser.value ?: return@BookAdapter
            libraryViewModel.reserveOrWaitlist(user, book.bookId)
        }
        binding.rvLibraryBooks.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLibraryBooks.adapter = adapter

        binding.btnBackLibrary.setOnClickListener { findNavController().popBackStack() }
        binding.etLibrarySearch.doAfterTextChanged { text ->
            queryText = text?.toString().orEmpty().trim()
            renderBooks()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    libraryViewModel.books.collect { list ->
                        latestBooks = list
                        renderBooks()
                    }
                }
                launch {
                    libraryViewModel.events.collect { event ->
                        if (event is LibraryEvent.Message) {
                            Snackbar.make(binding.root, event.text, Snackbar.LENGTH_LONG).show()
                            libraryViewModel.clearEvent()
                        }
                    }
                }
            }
        }
    }

    private fun renderBooks() {
        val filtered = if (queryText.isEmpty()) {
            latestBooks
        } else {
            latestBooks.filter {
                it.title.contains(queryText, ignoreCase = true) ||
                    it.author.contains(queryText, ignoreCase = true) ||
                    it.subject.contains(queryText, ignoreCase = true)
            }
        }
        adapter.submitList(filtered)
        binding.tvEmptyBooks.isVisible = filtered.isEmpty()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
