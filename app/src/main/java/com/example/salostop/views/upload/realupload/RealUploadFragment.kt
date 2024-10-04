package com.example.salostop.views.upload.realupload

import android.net.Uri
import android.os.Bundle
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

import com.example.salostop.viewmodels.UploadViewModel
import com.example.salostop.views.MainActivity


class RealUploadFragment : Fragment() {

    private lateinit var binding: FragmentDashboardBinding
    private lateinit var viewModel: UploadViewModel
    private val selectedImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val userUid = Utils.getCurrentUserId() // Replace with actual user UID

            fun sanitizeNoteId(noteId: String): String {
                return noteId.replace(Regex("[^a-zA-Z0-9]"), "")
            }

            val noteId = Utils.generateRandomNoteId()
            val sanitizedNoteId = sanitizeNoteId(noteId) // Replace with actual note ID

            // Get input values
            val title = binding.etProductTitle.text.toString().trim()
            val category = binding.etProductType.text.toString().trim()
            val description = binding.etDescription.text.toString().trim()

            // Validate inputs
            if (title.length < 10) {
                Utils.showToast(requireContext(), "Title must contain at least 10 words.")
                return@let
            }

            if (category.length < 2) {
                Utils.showToast(requireContext(), "Category must contain at least 1 word.")
                return@let
            }

            if (description.length < 25) {
                Utils.showToast(requireContext(), "Description must contain at least 25 words.")
                return@let
            }

            if (title.isEmpty() || category.isEmpty() || description.isEmpty()) {
                Utils.showToast(requireContext(), "Upload, Title, category, and description must not be empty.")
                return@let
            }

            // Determine the file type based on the URI's MIME type
            val mimeType = requireContext().contentResolver.getType(it)
            val fileType = when {
                mimeType?.startsWith("image/jpeg") == true -> "IMAGE"
                mimeType?.startsWith("image/png") == true -> "IMAGE"
                mimeType?.startsWith("application/pdf") == true -> "PDF"
                else -> {
                    Utils.showToast(requireContext(), "Unsupported file type.")
                    return@let
                }
            }

            // Call uploadFileToStorage with the determined file type
            viewModel.uploadFileToStorage(requireContext(), it, userUid, sanitizedNoteId, title, category, description, fileType,"WAITING",0,0,0,hashMapOf("dummyUserId" to false)

            )
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentDashboardBinding.inflate(layoutInflater)
        viewModel = ViewModelProvider(this).get(UploadViewModel::class.java)
        onImageSelectClicked()
// Setting up the product types
        val productTypes = resources.getStringArray(R.array.product_types)
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, productTypes)
        binding.etProductType.setAdapter(adapter)

// Set a threshold for the dropdown to appear
        binding.etProductType.setThreshold(1) // Start showing suggestions after typing 1 character

// Make the dropdown menu only allow selection from the predefined values
        binding.etProductType.setOnItemClickListener { parent, view, position, id ->
            binding.etProductType.setText(adapter.getItem(position), false) // Set the selected item
        }

// Prevent manual entry of values not in the dropdown
        binding.etProductType.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val inputValue = binding.etProductType.text.toString()
                if (!productTypes.contains(inputValue)) {
                    binding.etProductType.setText("") // Clear the input if not in the dropdown
                    Utils.showToast(requireContext(), "Please select a valid category") // Optional: Notify user
                }
            }
        }

// Optional: Prevent manual entry while typing
        binding.etProductType.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Optionally, you can disable the text input if it doesn't match
                if (!productTypes.contains(s.toString())) {
                    // Handle the case where the input does not match
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

// Apply input filters for the title and description fields
        binding.etProductTitle.filters = arrayOf(InputFilter.LengthFilter(30))
        binding.etDescription.filters = arrayOf(InputFilter.LengthFilter(300))
        onBackButton()
        return binding.root

    }

    private fun onBackButton() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigate(R.id.action_realUploadFragment_to_navigation_dashboard)
            (activity as? MainActivity)?.showBottomNavigationView()
        }

    }

    private fun onImageSelectClicked() {
        binding.inside.setOnClickListener {
//            selectedImage.launch("application/pdf")
            selectedImage.launch("*/*")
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