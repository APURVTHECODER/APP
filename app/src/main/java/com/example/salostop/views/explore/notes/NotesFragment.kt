package com.example.salostop.views.explore.notes

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SearchView
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.salostop.R
import com.example.salostop.Utils
import com.example.salostop.adapters.NotesAdapter
import com.example.salostop.databinding.FragmentNotesBinding
import com.example.salostop.models.NotesItem
import com.example.salostop.viewmodels.NotesViewModel
import com.example.salostop.views.MainActivity

class NotesFragment : Fragment() {
    private lateinit var binding : FragmentNotesBinding
    private lateinit var notesAdapter: NotesAdapter
    private var notesItemsList: List<NotesItem> = emptyList()
    private val viewModel : NotesViewModel by viewModels()
    private lateinit var categoryName: String
    private lateinit var prev_categoryName: String
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding =  FragmentNotesBinding.inflate(layoutInflater)
        observeMenuItems()
        arguments?.let {
            categoryName = it.getString("category_name", "")
        }
        arguments?.let {
            prev_categoryName = it.getString("category_name_previous", "")
        }
        binding.toolbar.title=categoryName
        onBackButton()

        return binding.root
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
    private fun onBackButton() {
        binding.toolbar.setNavigationOnClickListener {
            val bundle = Bundle().apply {
                putString("category_name_previous", prev_categoryName)
            }
            findNavController().navigate(R.id.action_notesFragment_to_secondMenuFragment,bundle)
        }
    }


    private fun observeMenuItems() {
        viewModel.notesItems.observe(viewLifecycleOwner) { items ->
            notesAdapter = NotesAdapter(requireContext(), categoryName) // Pass categoryName
            binding.recyclerView.adapter = notesAdapter
            notesAdapter.submitFilteredList(items) // Submit filtered list based on category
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