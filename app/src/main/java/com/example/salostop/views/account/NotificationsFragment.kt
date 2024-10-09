package com.example.salostop.views.account

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.example.salostop.R
import com.example.salostop.Utils
import com.example.salostop.databinding.FragmentNotificationsBinding
import com.example.salostop.gmail.GmailActivity
import com.example.salostop.gmail.GmailFragment
import com.example.salostop.viewmodels.AuthViewModel
import com.example.salostop.viewmodels.NotificationsViewModel
import com.example.salostop.views.MainActivity
import com.example.salostop.views.login.LoginActivity

class NotificationsFragment : Fragment() {

    private lateinit var binding: FragmentNotificationsBinding
    private lateinit var viewModel: NotificationsViewModel
    private val viewModelAuth: AuthViewModel by viewModels()
    private val selectedImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val userUid = Utils.getCurrentUserId() // Replace with actual user UID
            showProgressBar()
            // Removed the checks for name and bio since they're no longer required
            viewModel.uploadFileToStorage(it, userUid) // Only pass the URI and user UID
            val intent = Intent(requireContext(), MainActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentNotificationsBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(this).get(NotificationsViewModel::class.java)

        val userUid = Utils.getCurrentUserId() // Replace with actual user UID
        showProgressBar()
        viewModel.fetchUserProfile(userUid)
        observeUserProfile()
        setupLogoutButton() // Set up the logout button
        onMyUploadsClick()
        editProfile()
        return binding.root
    }
    private fun editProfile() {
        binding.btnImage.setOnClickListener {
                selectedImage.launch("image/*")
        }
    }

    private fun setupLogoutButton() {
        binding.logout.setOnClickListener {
            // Call logout function from AuthViewModel
            viewModelAuth.logout(requireContext())
            navigateToLogin() // Navigate back to login screen
        }
    }
    private fun navigateToLogin() {
        // Start the LoginActivity
        val intent = Intent(requireActivity(), GmailActivity::class.java)
        startActivity(intent)
        requireActivity().finish() // Optionally finish the current activity
    }
    private fun observeUserProfile() {
        viewModel.userProfile.observe(viewLifecycleOwner) { userProfile ->
            userProfile?.let {
                binding.name.text = it.name
                binding.bio.text = it.bio
                binding.num.text=it.mobileNumber
                binding.upload.text= it.numofuploadedFiles.toString()
                binding.earning.text= it.earnings.toString()
                binding.download.text=it.downloadCount.toString()
                binding.link.text=it.linkedin
                Glide.with(this)
                    .load(it.profileImage)
                    .apply(RequestOptions().circleCrop()) // Use circleCrop without override
                    .into(binding.btnImage)
                    hideProgressBar()

            }
        }
    }
    private fun showProgressBar() {
        binding.progressBar.visibility = View.VISIBLE
    }

    private fun hideProgressBar() {
        binding.progressBar.visibility = View.GONE
    }


    private fun onMyUploadsClick() {
        binding.uploadButton.setOnClickListener {
            findNavController().navigate(R.id.action_navigation_notifications_to_noteStatusFragment)
        }
    }
}
