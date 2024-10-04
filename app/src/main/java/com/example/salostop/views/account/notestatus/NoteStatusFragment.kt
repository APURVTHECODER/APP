package com.example.salostop.views.account.notestatus

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.salostop.R
import com.example.salostop.adapters.NotesAdapter
import com.example.salostop.adapters.StatusAdapter
import com.example.salostop.databinding.FragmentNoteStatusBinding
import com.example.salostop.databinding.FragmentNotesBinding
import com.example.salostop.models.NotesItem
import com.example.salostop.models.StatusItem
import com.example.salostop.viewmodels.NoteStatusViewModel
import com.example.salostop.viewmodels.NotesViewModel
import com.example.salostop.views.MainActivity


class NoteStatusFragment : Fragment() {
    private lateinit var binding : FragmentNoteStatusBinding
    private lateinit var notesAdapter: StatusAdapter
    private var notesItemsList: List<NotesItem> = emptyList()
    private val viewModel : NoteStatusViewModel by viewModels()
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding =  FragmentNoteStatusBinding.inflate(layoutInflater)
        observeMenuItems()
        onBackButton()
        return binding.root
    }

    private fun onBackButton() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigate(R.id.action_noteStatusFragment_to_navigation_notifications)
            (activity as? MainActivity)?.showBottomNavigationView()
        }
    }

    private fun observeMenuItems() {
        viewModel.notesItems.observe(viewLifecycleOwner) { items ->
            notesAdapter = StatusAdapter(requireContext())
            notesItemsList = items
            binding.recyclerView.adapter=notesAdapter
            notesAdapter.submitFilteredList(notesItemsList)// Update the adapter
        }
    }
    override fun onResume() {
        super.onResume()
        // Ensure BottomNavigationView is hidden
        (activity as? MainActivity)?.hideBottomNavigationView()
    }

    override fun onStart() {
        super.onStart()
        // Set up the back press callback when the fragment is visible
        (activity as? MainActivity)?.setupBackPressCallback()
    }

}