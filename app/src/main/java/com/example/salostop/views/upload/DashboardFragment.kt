package com.example.salostop.views.upload

import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.salostop.R
import com.example.salostop.Utils
import com.example.salostop.databinding.FragmentDashboardBinding
import com.example.salostop.databinding.FragmentRealUploadBinding

import com.example.salostop.viewmodels.UploadViewModel
import com.example.salostop.views.MainActivity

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
    (activity as? MainActivity)?.hideAd()
//        animateText()
        return binding.root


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
