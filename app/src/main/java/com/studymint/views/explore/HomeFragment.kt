package com.studymint.views.explore

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.studymint.R
import com.studymint.adapters.MenuAdapter
import com.studymint.databinding.FragmentHomeBinding
import com.studymint.databinding.ItemMenuBinding
import com.studymint.models.MenuItem
import com.studymint.viewmodels.MenuViewModel
import com.studymint.views.MainActivity

class HomeFragment : Fragment() {
    private lateinit var binding: FragmentHomeBinding
    private lateinit var bindingItem: ItemMenuBinding
    private lateinit var menuadapter: MenuAdapter
    private var menuItemsList: List<MenuItem> = emptyList()
    private val viewModel: MenuViewModel by viewModels()

    //    private var currentIndex = 0
//    private val fullText = "What are you looking for today?"
//    private var isAnimating = false
//    private val handler = Handler(Looper.getMainLooper())
    // Multiple emojis
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = FragmentHomeBinding.inflate(layoutInflater)
        bindingItem = ItemMenuBinding.inflate(layoutInflater)
        observeMenuItems()
        (activity as? MainActivity)?.showAd()
//        if (!isAnimating) { // Only start animation if it's not already running
//            animateText()
//        }
        setStatusBarColor()
        return binding.root
    }

    private fun setStatusBarColor() {
        activity?.window?.apply {
            // Set status bar color directly
            val color = ContextCompat.getColor(requireContext(), R.color.white)
            this.statusBarColor = color // Directly assign the color to the status bar

            // If the Android version is M or higher, change the status bar icons to light color
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
        }
    }
//    private fun animateText() {
//        binding.searchTitle.text = "" // Clear text initially
//        currentIndex = 0
//        isAnimating = true
//        handler.post(object : Runnable {
//            override fun run() {
//                if (currentIndex < fullText.length) {
//                    binding.searchTitle.append(fullText[currentIndex++].toString()) // Add next character
//                    handler.postDelayed(this, 100) // Delay between each character
//                } else {
//                    // Reset and start over
//                    handler.postDelayed({
//                        animateText()
//                    }, 500) // Delay before restarting
//                }
//            }
//        })
//    }
//    override fun onDestroyView() {
//        super.onDestroyView()
//        isAnimating = false // Reset flag when view is destroyed
//        handler.removeCallbacksAndMessages(null) // Stop any running animations
//        binding.searchTitle.text = "" // Clear the text when fragment is destroyed
//    }

    private fun observeMenuItems() {
        viewModel.menuItems.observe(viewLifecycleOwner) { items ->
            menuadapter = MenuAdapter(requireContext(), ::onOrderItemViewClicked, "All")
            menuItemsList = items
            binding.recyclerViewMenu.adapter = menuadapter
            menuadapter.differ.submitList(menuItemsList)// Update the adapter
            menuadapter.setItems(menuItemsList)
//            searchProduct()
        }
    }

    //    private fun searchProduct() {
//        binding.searchEt.addTextChangedListener(object : TextWatcher {
//            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
//            }
//
//            override fun onTextChanged(s: CharSequence?, p1: Int, p2: Int, p3: Int) {
//                val query = s.toString().trim()
//
//                menuadapter.filter?.filter(query)
//            }
//
//            override fun afterTextChanged(p0: Editable?) {
//
//            }
//
//        })
//    }
    private fun onOrderItemViewClicked(category: String) {
//        Utils.showToast(requireContext(),category)
        val bundle = Bundle().apply {
            putString("category_name_previous", category)
        }
        findNavController().navigate(R.id.action_navigation_home_to_secondMenuFragment, bundle)
    }

}