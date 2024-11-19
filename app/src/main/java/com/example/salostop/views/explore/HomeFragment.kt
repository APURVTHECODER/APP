package com.example.salostop.views.explore

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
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
import com.example.salostop.views.MainActivity

class HomeFragment : Fragment() {
    private lateinit var binding : FragmentHomeBinding
    private lateinit var bindingItem : ItemMenuBinding
    private lateinit var menuadapter: MenuAdapter
    private var menuItemsList: List<MenuItem> = emptyList()
    private val viewModel : MenuViewModel by viewModels()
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

        binding =  FragmentHomeBinding.inflate(layoutInflater)
        bindingItem = ItemMenuBinding.inflate(layoutInflater)
        observeMenuItems()
    (activity as? MainActivity)?.showAd()
//        if (!isAnimating) { // Only start animation if it's not already running
//            animateText()
//        }
        return binding.root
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
            menuadapter = MenuAdapter(::onOrderItemViewClicked, "All")
            menuItemsList = items
            binding.recyclerViewMenu.adapter=menuadapter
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
    private fun onOrderItemViewClicked(category: String){
//        Utils.showToast(requireContext(),category)
        val bundle = Bundle().apply {
            putString("category_name_previous", category)
        }
        findNavController().navigate(R.id.action_navigation_home_to_secondMenuFragment,bundle)
    }

}