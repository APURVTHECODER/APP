package com.studymint.views.explore.secondmenu

import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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
import com.studymint.adapters.MenuAdapter
import com.studymint.databinding.FragmentSecondMenuBinding
import com.studymint.databinding.ItemMenuBinding
import com.studymint.models.MenuItem
import com.studymint.viewmodels.SecondMenuViewModel
import com.studymint.views.MainActivity


class SecondMenuFragment : Fragment() {
    private lateinit var binding: FragmentSecondMenuBinding
    private lateinit var bindingItem: ItemMenuBinding
    private lateinit var menuadapter: MenuAdapter
    private var menuItemsList: List<MenuItem> = emptyList()
    private lateinit var categoryName: String
    private val viewModel: SecondMenuViewModel by viewModels()
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = FragmentSecondMenuBinding.inflate(layoutInflater)
        bindingItem = ItemMenuBinding.inflate(layoutInflater)
        observeMenuItems()
        (activity as? MainActivity)?.showAd()
        arguments?.let {
            categoryName = it.getString("category_name_previous", "")
        }
        binding.toolbar.title = categoryName
        onBackButton()
        setStatusBarColor()
        (activity as MainActivity).setAdVisibility(true)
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
            findNavController().navigate(R.id.action_secondMenuFragment_to_navigation_home)
            (activity as? MainActivity)?.showBottomNavigationView()
        }
    }

    private fun observeMenuItems() {
        viewModel.menuItems.observe(viewLifecycleOwner) { items ->
            menuadapter = MenuAdapter(requireContext(), ::onOrderItemViewClicked, categoryName)
            menuItemsList = items
            binding.recyclerViewMenu.adapter = menuadapter
            menuadapter.setItems(menuItemsList) // Set the full list initially
            // Filter items based on the selected category
            // Delay the display of the RecyclerView
            menuadapter.filterItems(categoryName)
            Handler(Looper.getMainLooper()).postDelayed({
                // Show RecyclerView after 2 seconds
                binding.recyclerViewMenu.visibility = View.VISIBLE
                // Filter items based on the selected category

            }, 0) // 2000 milliseconds = 2 seconds

            searchProduct()
        }
    }

    private fun searchProduct() {
        binding.searchEt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun onTextChanged(s: CharSequence?, p1: Int, p2: Int, p3: Int) {
                val query = s.toString().trim()

                menuadapter.filter?.filter(query)
            }

            override fun afterTextChanged(p0: Editable?) {

            }

        })
    }

    private fun onOrderItemViewClicked(category: String) {
//        Utils.showToast(requireContext(),category)
        val bundle = Bundle().apply {
            putString("category_name", category)
            putString("category_name_previous", categoryName) // Add the previous category
        }
        findNavController().navigate(R.id.action_secondMenuFragment_to_notesFragment, bundle)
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