package com.example.salostop.views.upload.realupload

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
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
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabel
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.IOException


class RealUploadFragment : Fragment() {
    private lateinit var progressBar: ProgressBar
    private lateinit var binding: FragmentDashboardBinding
    private lateinit var viewModel: UploadViewModel
    private var selectedImageUri: Uri? = null
    private lateinit var token: String// Store selected image URI
    private val selectedImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it // Store the selected image URI
            val pdfName = getFileName(it) // Get the file name
            binding.pdf.text = pdfName
            binding.imageInCard.visibility = View.GONE
            binding.pdf.visibility = View.VISIBLE
            processImageOrPdf(it)
            // Optionally, you can display a preview of the image here
        }
    }
    private fun processImageOrPdf(uri: Uri) {
        val fileType = requireContext().contentResolver.getType(uri) // Check MIME type

        if (fileType?.startsWith("image") == true) {
            // Process image
            processImage(uri)
        } else if (fileType?.startsWith("application/pdf") == true) {
            // Process PDF (render pages to Bitmap and recognize text)
            processPdf(uri)
        } else {
            // Handle unsupported file types
            Utils.showToast(requireContext(), "Unsupported file type")
        }
    }
    private fun processImage(uri: Uri) {
        try {
            val inputImage = InputImage.fromFilePath(requireContext(), uri)
            recognizeText(inputImage)
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
    // Classify image using Firebase's Image Labeling model


    private fun processPdf(uri: Uri) {
        try {
            val fileDescriptor = requireContext().contentResolver.openFileDescriptor(uri, "r")
            val renderer = PdfRenderer(fileDescriptor!!)
            val page = renderer.openPage(0) // Get the first page

            // Render PDF page to Bitmap
            val bitmap = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

            // Pass the bitmap to the ML Kit Text Recognition API
            val inputImage = InputImage.fromBitmap(bitmap, 0)
            recognizeText(inputImage)
            page.close()
            renderer.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    private fun recognizeText(inputImage: InputImage) {
        // Initialize TextRecognizer with options
        val recognizerOptions = TextRecognizerOptions.Builder().build()
        val recognizer: TextRecognizer = TextRecognition.getClient(recognizerOptions)

        recognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                // Extracted text
                val recognizedText = visionText.text
                extractTextBlocks(visionText)
            }
            .addOnFailureListener { e ->
                e.printStackTrace()
            }
    }
    private fun extractTextBlocks(visionText: Text) {
        // Set the full recognized text to the TextView (UI) for debugging purposes (optional)
        val recognizedText = visionText.text

        // Define your keywords list
        val keywords = listOf(
            "Middle school", "High School", "Engineering", "Law", "Medicine", "Humanity", "Management",
            "Sciences", "JEE", "NEET", "CLAT", "CAT", "UPSC", "GMAT/GRE", "GATE", "TOEFL", "DEFENCE",
            "DSA/CODING", "AI/ML", "Full Stack", "Data Analytics", "Aptitude", "Electronics core", "Other"
        )

        // Function to extract the title based on keywords
        fun extractTitleFromText(text: String, keywords: List<String>): String {
            // Convert the recognized text to lowercase to handle case insensitivity
            val lowerCaseText = text.toLowerCase()

            // Check if any keyword is present in the recognized text
            val matchingKeywords = keywords.filter { keyword ->
                lowerCaseText.contains(keyword.toLowerCase())  // Case-insensitive match
            }

            // If any keyword is found, join them and return as title
            return if (matchingKeywords.isNotEmpty()) {
                matchingKeywords.joinToString(" ")
            } else {
                ""  // Return empty string if no keyword found
            }
        }

        // Get the title based on recognized text
        val title = extractTitleFromText(recognizedText, keywords)

        // Set the extracted title to the EditText, if a valid title exists
            binding.etDescription.setText(recognizedText)
        // Optional: Analyze text block structure
        for (block in visionText.textBlocks) {
            val blockText = block.text
            val blockCornerPoints = block.cornerPoints
            val blockFrame = block.boundingBox

            // Process lines and elements within each block
            for (line in block.lines) {
                val lineText = line.text
                val lineCornerPoints = line.cornerPoints
                val lineFrame = line.boundingBox

                for (element in line.elements) {
                    val elementText = element.text
                    val elementCornerPoints = element.cornerPoints
                    val elementFrame = element.boundingBox

                    for (symbol in element.symbols) {
                        val symbolText = symbol.text
                        // You can process individual symbols if needed
                    }
                }
            }
        }

        // Optional: Display the full recognized text in a Toast for debugging
        Utils.showToast(requireContext(), recognizedText)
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
