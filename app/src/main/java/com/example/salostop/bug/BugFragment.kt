package com.example.salostop.views.bugreport

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ProgressBar
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.salostop.R
import com.example.salostop.Utils
import com.example.salostop.databinding.FragmentBugBinding
import com.example.salostop.viewmodels.BugsViewModel
import com.example.salostop.views.MainActivity

class BugFragment : Fragment() {
    private lateinit var binding: FragmentBugBinding
    private lateinit var viewModel: BugsViewModel
    private var selectedImageUri: Uri? = null
    private lateinit var progressBar: ProgressBar

    private val selectedImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            val fileName = getFileName(it)
            binding.pdf.text = fileName
            binding.pdf.visibility = View.VISIBLE
            binding.imageInCard.visibility= View.GONE
        }
    }

    private fun getFileName(uri: Uri): String {
        var fileName: String? = null
        val returnCursor = requireContext().contentResolver.query(uri, null, null, null, null)
        returnCursor?.use {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            it.moveToFirst()
            fileName = it.getString(nameIndex)
        }
        return fileName ?: uri.lastPathSegment ?: "Unknown File"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentBugBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(this).get(BugsViewModel::class.java)

        progressBar = binding.progressBar
        binding.inside.setOnClickListener { selectedImage.launch("image/*") }
        val name = arguments?.getString("name")
        binding.btnAddNotes.setOnClickListener { uploadBug(name!!) }
        onBackButton()
        (activity as? MainActivity)?.hideAd()
        return binding.root
    }

    private fun onBackButton() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigate(R.id.action_bugFragment_to_navigation_notifications)
            (activity as? MainActivity)?.showBottomNavigationView()
        }
    }
    private fun uploadBug(name: String) {
        val userId = Utils.getCurrentUserId()
        val bugId = Utils.generateRandomNoteId()
        val title = binding.etProductTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()

        // Validate inputs
        if (title.isEmpty()) {
            Utils.showToast(requireContext(), "Title cannot be empty.")
            return
        }
        if (description.isEmpty()) {
            Utils.showToast(requireContext(), "Description cannot be empty.")
            return
        }
        if (selectedImageUri == null) {
            Utils.showToast(requireContext(), "Please select an image.")
            return
        }

        progressBar.visibility = View.VISIBLE

        viewModel.uploadBugToStorage(
            requireContext(),
            selectedImageUri!!,
            bugId,
            title,
            description,
            "WAITING", // Replace with actual status
            userId,
            name // Assume this function returns the current user's name
        ).addOnCompleteListener { task ->
            progressBar.visibility = View.GONE
            if (task.isSuccessful) {
                Utils.showToast(requireContext(), "Bug report submitted successfully!")
                findNavController().navigate(R.id.action_bugFragment_to_navigation_notifications)
                (activity as? MainActivity)?.showBottomNavigationView()
            } else {
                Utils.showToast(requireContext(), "Upload failed: ${task.exception?.message}")
            }
        }
    }
    override fun onResume() {
        super.onResume()
        // Ensure BottomNavigationView is hidden when fragment is visible
        (activity as? MainActivity)?.hideBottomNavigationView()
    }

    override fun onStart() {
        super.onStart()
        // Set up the back press callback when fragment is visible
        (activity as? MainActivity)?.setupBackPressCallback()
    }
}
