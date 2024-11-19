package com.example.salostop.views.upload.realupload

import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.util.Log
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
import com.example.salostop.databinding.FragmentDashboardBinding
import com.example.salostop.notification.Notification
import com.example.salostop.notification.NotificationApi
import com.example.salostop.notification.NotificationData

import com.example.salostop.viewmodels.UploadViewModel
import com.example.salostop.views.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class RealUploadFragment : Fragment() {
    private lateinit var progressBar: ProgressBar
    private lateinit var binding: FragmentDashboardBinding
    private lateinit var viewModel: UploadViewModel
    private var selectedImageUri: Uri? = null
    private lateinit var token: String// Store selected image URI

    // Image selection logic
    private val selectedImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it // Store the selected image URI
            val pdfName = getFileName(it) // Get the file name
            binding.pdf.text = pdfName
            binding.imageInCard.visibility = View.GONE
            binding.pdf.visibility = View.VISIBLE
            // Optionally, you can display a preview of the image here
        }
    }
    private fun getFileName(uri: Uri): String {
        var fileName: String? = null
        val returnCursor = requireContext().contentResolver.query(uri, null, null, null, null)
        returnCursor?.use {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            it.moveToFirst()
            fileName = it.getString(nameIndex)+" file selected successfully!!"
        }
        return fileName ?: uri.lastPathSegment ?: "Unknown File"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentDashboardBinding.inflate(layoutInflater)
        viewModel = ViewModelProvider(this).get(UploadViewModel::class.java)
        onImageSelectClicked()
        (activity as? MainActivity)?.hideAd()
        // Setting up the product types
        setupProductTypeDropdown()
            onBackButton()
        lifecycleScope.launch {
            token=Utils.getDeviceToken()
        }
        // Set up upload button click listener
        binding.btnAddNotes.setOnClickListener { uploadDetails() }
        progressBar = binding.progressBar
        return binding.root
    }
    private fun onBackButton() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigate(R.id.action_realUploadFragment_to_navigation_dashboard)
            (activity as? MainActivity)?.showBottomNavigationView()
        }
    }
    private fun uploadDetails() {
        val userUid = Utils.getCurrentUserId() // Replace with actual user UID

        fun sanitizeNoteId(noteId: String): String {
            return noteId.replace(Regex("[^a-zA-Z0-9]"), "")
        }

        val noteId = Utils.generateRandomNoteId()
        val sanitizedNoteId = sanitizeNoteId(noteId)

        // Get input values
        val title = binding.etProductTitle.text.toString().trim()
        val category = binding.etProductType.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()

        // Validate inputs
        if (title.length < 2) {
            Utils.showToast(requireContext(), "Title must contain at least 2 characters")
            return
        }

        if (description.length < 2) {
            Utils.showToast(requireContext(), "Description must contain at least 2 characters")
            return
        }

        if (selectedImageUri == null) {
            Utils.showToast(requireContext(), "Please select an image to upload")
            return
        }
        if (category.length<=0) {
            Utils.showToast(requireContext(), "Category cannot be empty")
            return
        }


        // Determine the file type based on the URI's MIME type
        val mimeType = requireContext().contentResolver.getType(selectedImageUri!!)
        val fileType = when {
            mimeType?.startsWith("image/jpeg") == true -> "IMAGE"
            mimeType?.startsWith("image/png") == true -> "IMAGE"
            mimeType?.startsWith("application/pdf") == true -> "PDF"
            else -> {
                Utils.showToast(requireContext(), "Unsupported file type.")
                return
            }
        }
        setInputFieldsEnabled(false)
        progressBar.visibility = View.VISIBLE
        // Call uploadFileToStorage with the determined file type
        viewModel.uploadFileToStorage(
            requireContext(),
            selectedImageUri!!,
            userUid,
            sanitizedNoteId,
            title,
            category,
            description,
            fileType,
            "WAITING",
            0,
            0,
            0,
            hashMapOf("dummyUserId" to false)
        ).addOnCompleteListener { task ->
            progressBar.visibility = View.GONE
            setInputFieldsEnabled(true)
            if (task.isSuccessful) {
                    sendNotification(token,"Uploaded","Now spread it among your friends!!")

                findNavController().navigate(R.id.action_realUploadFragment_to_navigation_home)
                (activity as? MainActivity)?.showBottomNavigationView()
                Utils.showToast(requireContext(), "Uploaded successfully!")
                // Optionally clear the fields or navigate away
            } else {
                Utils.showToast(requireContext(), "Upload failed: ${task.exception?.message}")
            }
        }
    }
    private fun sendNotification(rectoken: String, send: String, mess: String) {
        lifecycleScope.launch(Dispatchers.IO) { // Switch to IO dispatcher for network operation
            val notification = Notification(
                message = NotificationData(
                    token = rectoken,
                    hashMapOf("title" to "$send", "body" to "$mess")
                )
            )

            try {
                val response = NotificationApi.create().sendNotification(notification).execute() // Synchronous call
                if (response.isSuccessful) {
                    Log.d("Notification", "Sent successfully!")
                } else {
                    Log.e("Notification", "Failed to send notification: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("Notification", "Error sending notification: ${e.message}")
            }
        }
    }

    private fun setInputFieldsEnabled(isEnabled: Boolean) {
        binding.etProductTitle.isEnabled = isEnabled
        binding.etProductType.isEnabled = isEnabled
        binding.etDescription.isEnabled = isEnabled
        binding.inside.isEnabled = isEnabled // Also disable the button if needed
    }
    private fun setupProductTypeDropdown() {
        val productTypes = resources.getStringArray(R.array.product_types)
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, productTypes)
        binding.etProductType.setAdapter(adapter)

        // Set a threshold for the dropdown to appear
        binding.etProductType.setThreshold(1)

        binding.etProductType.setOnItemClickListener { parent, view, position, id ->
            binding.etProductType.setText(adapter.getItem(position), false)
        }

        binding.etProductType.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val inputValue = binding.etProductType.text.toString()
                if (!productTypes.contains(inputValue)) {
                    binding.etProductType.setText("")
                    Utils.showToast(requireContext(), "Please select a valid category")
                }
            }
        }
    }

    private fun onImageSelectClicked() {
        binding.inside.setOnClickListener {
            selectedImage.launch("*/*")
        }
    }

    override fun onResume() {
        super.onResume()
        (activity as? MainActivity)?.hideBottomNavigationView()
    }

    override fun onStart() {
        super.onStart()
        (activity as? MainActivity)?.setupBackPressCallback()
    }
}
