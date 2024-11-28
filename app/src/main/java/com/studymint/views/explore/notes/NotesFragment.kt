package com.studymint.views.explore.notes

import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.studymint.LoadAd
import com.studymint.R
import com.studymint.adapters.NotesAdapter
import com.studymint.databinding.FragmentNotesBinding
import com.studymint.models.NotesItem
import com.studymint.viewmodels.NotesViewModel
import com.studymint.views.MainActivity

class NotesFragment : Fragment(), LoadAd {
    private lateinit var binding: FragmentNotesBinding
    private var notesAdapter: NotesAdapter? = null // Use nullable type for the adapter
    private var notesItemsList: List<NotesItem> = emptyList()
    private var mInterstitialAd: InterstitialAd? = null
    private val viewModel: NotesViewModel by viewModels()
    private lateinit var categoryName: String
    private lateinit var prev_categoryName: String


    // Store RecyclerView's scroll state
    private var recyclerViewState: Parcelable? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentNotesBinding.inflate(layoutInflater)
        binding.shimmerLayout.visibility = View.VISIBLE
        // Restore the RecyclerView scroll state if available
        recyclerViewState = savedInstanceState?.getParcelable("recyclerViewState")

        observeMenuItems()

        arguments?.let {
            categoryName = it.getString("category_name", "")
            prev_categoryName = it.getString("category_name_previous", "")
        }
        binding.toolbar.title = categoryName
        onBackButton()

        (activity as? MainActivity)?.showAd()
        // Show the ad
        (activity as MainActivity).setAdVisibility(true)
        setStatusBarColor()
        // Change ad position (for example, to center horizontally)
        (activity as MainActivity).setAdPosition(-1.0f, 5.0f)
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

    private fun searchProduct() {
        binding.searchEt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun onTextChanged(s: CharSequence?, p1: Int, p2: Int, p3: Int) {
                val query = s.toString().trim()
                notesAdapter?.filter?.filter(query)
            }

            override fun afterTextChanged(p0: Editable?) {}
        })
    }

    private fun onBackButton() {
        binding.toolbar.setNavigationOnClickListener {
            val bundle = Bundle().apply {
                putString("category_name_previous", prev_categoryName)
            }
            findNavController().navigate(R.id.action_notesFragment_to_secondMenuFragment, bundle)
        }
    }

    private fun observeMenuItems() {
        viewModel.notesItems.observe(viewLifecycleOwner) { items ->
            // Initialize the adapter only once
            if (notesAdapter == null) {
                notesAdapter =
                    NotesAdapter(requireContext(), categoryName, this) // Pass categoryName
                binding.recyclerView.adapter = notesAdapter
            }

            // Update the adapter's data without reinitializing it
            notesAdapter?.submitFilteredList(items) // Submit filtered list based on category
            notesItemsList = items
//            binding.shimmerLayout.stopShimmer()  // Stop shimmer animation
            binding.shimmerLayout.visibility = View.GONE // Hide shimmer
            binding.recyclerView.visibility = View.VISIBLE // Show RecyclerView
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

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        // Save the RecyclerView's scroll position
        recyclerViewState = binding.recyclerView.layoutManager?.onSaveInstanceState()
        outState.putParcelable("recyclerViewState", recyclerViewState)
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)

        // Restore RecyclerView scroll position
        savedInstanceState?.let {
            recyclerViewState = it.getParcelable("recyclerViewState")
        }
    }

    override fun loadAd(onAdCompleted: () -> Unit) {
        val adRequest = AdRequest.Builder().build()

        // Load the interstitial ad
        InterstitialAd.load(
            requireContext(),
            "ca-app-pub-5109313279104968/7357421934",
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    mInterstitialAd = null
                    Log.d("MainActivity", "Ad failed to load: ${adError.message}")
                    // Call the callback immediately if the ad fails to load
                    onAdCompleted()
                }

                override fun onAdLoaded(interstitialAd: InterstitialAd) {
                    mInterstitialAd = interstitialAd
                    // Show the ad
                    mInterstitialAd?.show(requireActivity())

                    // Listen for when the ad is dismissed (ad completed)
                    mInterstitialAd?.fullScreenContentCallback =
                        object : FullScreenContentCallback() {
                            override fun onAdDismissedFullScreenContent() {
                                super.onAdDismissedFullScreenContent()
                                // Ad is dismissed, now execute the callback
                                onAdCompleted()
                            }

                            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                                super.onAdFailedToShowFullScreenContent(adError)
                                // Handle failure to show the ad and proceed with the callback
                                Log.d("MainActivity", "Ad failed to show: ${adError.message}")
                                onAdCompleted()
                            }
                        }
                }
            })
    }


//    override fun loadAd() {
//        val adRequest = AdRequest.Builder().build()
//        InterstitialAd.load(requireContext(), "ca-app-pub-3940256099942544/1033173712", adRequest, object : InterstitialAdLoadCallback() {
//            override fun onAdFailedToLoad(adError: LoadAdError) {
//                mInterstitialAd = null
//                Log.d("MainActivity", "Ad failed to load: ${adError.message}")
//            }
//
//            override fun onAdLoaded(interstitialAd: InterstitialAd) {
//                mInterstitialAd = interstitialAd
//                // Optionally show the ad immediately or at a later time
//                mInterstitialAd?.show(requireActivity())
//            }
//        })
//    }


}
