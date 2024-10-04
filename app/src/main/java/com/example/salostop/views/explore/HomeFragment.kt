package com.example.salostop.views.explore

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.salostop.R
import com.example.salostop.Utils
import com.example.salostop.adapters.MenuAdapter
import com.example.salostop.databinding.FragmentHomeBinding
import com.example.salostop.databinding.ItemMenuBinding
import com.example.salostop.models.MenuItem
import com.example.salostop.viewmodels.MenuViewModel

class HomeFragment : Fragment() {
    private lateinit var binding : FragmentHomeBinding
    private lateinit var bindingItem : ItemMenuBinding
    private lateinit var menuadapter: MenuAdapter
    private var menuItemsList: List<MenuItem> = emptyList()
    private val viewModel : MenuViewModel by viewModels()
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding =  FragmentHomeBinding.inflate(layoutInflater)
        bindingItem = ItemMenuBinding.inflate(layoutInflater)
        observeMenuItems()
        return binding.root
    }
    private fun observeMenuItems() {
        viewModel.menuItems.observe(viewLifecycleOwner) { items ->
            menuadapter = MenuAdapter(::onOrderItemViewClicked, "All")
            menuItemsList = items
            binding.recyclerViewMenu.adapter=menuadapter
            menuadapter.differ.submitList(menuItemsList)// Update the adapter
        }
    }
    private fun onOrderItemViewClicked(category: String){
//        Utils.showToast(requireContext(),category)
        val bundle = Bundle().apply {
            putString("category_name_previous", category)
        }
        findNavController().navigate(R.id.action_navigation_home_to_secondMenuFragment,bundle)
    }

}