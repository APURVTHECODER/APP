package com.studymint.views.upload

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.studymint.R
import com.studymint.databinding.FragmentRealUploadBinding
import com.studymint.views.MainActivity

class DashboardFragment : Fragment() {
    private lateinit var binding: FragmentRealUploadBinding

    //    private var currentIndex = 0
//    private val fullText = "Click here to Upload"
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentRealUploadBinding.inflate(layoutInflater)
        upload()
        setStatusBarColor()
        (activity as? MainActivity)?.hideAd()
//        animateText()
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
//        binding.upload.text = "" // Clear text initially
//        currentIndex = 0
//
//        val handler = Handler(Looper.getMainLooper())
//        handler.post(object : Runnable {
//            override fun run() {
//                if (currentIndex < fullText.length) {
//                    binding.upload.append(fullText[currentIndex++].toString()) // Add next character
//                    handler.postDelayed(this, 80) // Delay between each character
//                } else {
//                    // Reset and start over
//                    handler.postDelayed({
//                        animateText()
//                    }, 500) // Delay before restarting
//                }
//            }
//        })
//    }
    private fun upload() {
        binding.addFileBtn.setOnClickListener {
            findNavController().navigate(R.id.action_navigation_dashboard_to_realUploadFragment)
        }
    }

}
