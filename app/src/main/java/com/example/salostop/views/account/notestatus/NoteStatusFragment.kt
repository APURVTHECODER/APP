package com.example.salostop.views.account.notestatus

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.salostop.R
import com.example.salostop.Utils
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
        val verify = arguments?.getString("verification")
        if(verify!="VERIFIED"){
            Utils.showToast(requireContext(),"Please get your profile verified & wait 24 hours")
        }
        (activity as? MainActivity)?.hideAd()
        onBackButton()
        return binding.root
    }

    private fun onBackButton() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigate(R.id.action_noteStatusFragment_to_navigation_notifications)
            (activity as? MainActivity)?.showBottomNavigationView()
        }
    }
    private fun searchProduct() {
        binding.searchEt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun onTextChanged(s: CharSequence?, p1: Int, p2: Int, p3: Int) {
                val query = s.toString().trim()

                notesAdapter.filter?.filter(query)
            }

            override fun afterTextChanged(p0: Editable?) {

            }

        })
    }
    private fun observeMenuItems() {
        viewModel.notesItems.observe(viewLifecycleOwner) { items ->
            notesAdapter = StatusAdapter(requireContext()) { note ->
                // When delete button is clicked, call deleteNote in the ViewModel
                viewModel.deleteNote(note.nid, note.uid)
            }
            notesItemsList = items
            binding.recyclerViewMenu.adapter=notesAdapter
            notesAdapter.submitFilteredList(notesItemsList)// Update the adapter
            searchProduct()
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