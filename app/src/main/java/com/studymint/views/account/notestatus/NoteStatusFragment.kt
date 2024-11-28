package com.studymint.views.account.notestatus

import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.studymint.R
import com.studymint.Utils
import com.studymint.adapters.StatusAdapter
import com.studymint.databinding.FragmentNoteStatusBinding
import com.studymint.models.NotesItem
import com.studymint.viewmodels.NoteStatusViewModel
import com.studymint.views.MainActivity


class NoteStatusFragment : Fragment() {
    private lateinit var binding: FragmentNoteStatusBinding
    private lateinit var notesAdapter: StatusAdapter
    private var notesItemsList: List<NotesItem> = emptyList()
    private val viewModel: NoteStatusViewModel by viewModels()
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentNoteStatusBinding.inflate(layoutInflater)
        binding.shimmerLayout.visibility = View.VISIBLE
        observeMenuItems()
        val verify = arguments?.getString("verification")
        if (verify != "VERIFIED") {
            Utils.showToast(requireContext(), "Please get your profile verified & wait 24 hours")
        }
        (activity as? MainActivity)?.hideAd()
        onBackButton()
        setStatusBarColor()
        return binding.root
    }

    private fun setStatusBarColor() {
        activity?.window?.apply {
            // Set status bar color directly
            val color = ContextCompat.getColor(requireContext(), R.color.greenblue)
            this.statusBarColor = color // Directly assign the color to the status bar

            // If the Android version is M or higher, change the status bar icons to light color
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
        }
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
            binding.recyclerViewMenu.adapter = notesAdapter
            notesAdapter.submitFilteredList(notesItemsList)// Update the adapter
            binding.shimmerLayout.visibility = View.GONE // Hide shimmer
            binding.recyclerViewMenu.visibility = View.VISIBLE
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