package com.example.salostop.views.onetimeinfo

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.example.salostop.R
import com.example.salostop.Utils
import com.example.salostop.databinding.ActivityFirstTimeBinding
import com.example.salostop.views.MainActivity
import com.example.salostop.viewmodels.FirstTimeInfoViewModel
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class FirstTimeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFirstTimeBinding
    private lateinit var viewModel: FirstTimeInfoViewModel
    private var name: String? = null
    private var bio: String? = null
    private var domain: String? = null
    private var linkedin: String? = null
    private var about: String? = null
    private lateinit var email: String
    private lateinit var userNumber: String
    private lateinit var deviceToken: String
    private lateinit var progressLayout: FrameLayout

    private var selectedImageUri: Uri? = null // Store selected image URI

    private val selectedImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it // Store the selected image URI
            // Load the image using Glide in a circular format
            binding.hintTextView.visibility=View.GONE
            Glide.with(binding.btnImage.context)
                .load(selectedImageUri)
                .transform(CircleCrop()) // This transforms the image into a circle
                .into(binding.btnImage) // Show selected image

            enableUploadButton() // Enable the upload button if all fields are filled
        }
    }

    private fun onContinueClick() {
        name = binding.username.text.toString()
        bio = binding.bio.text.toString()
        // Other fields can also be read here if necessary
    }

    private fun enableUploadButton() {
        binding.uploadButton.isEnabled = !name.isNullOrEmpty() && !bio.isNullOrEmpty() && selectedImageUri != null
    }
    private fun saveUserInfo(context: Context, info: Boolean) {
        val sharedPreferences = context.getSharedPreferences("appPrefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putBoolean("info", info)
        editor.apply()
    }
    private fun uploadDetails() {
        // Retrieve values from input fields
        val phoneNumber = binding.phone.text.toString()
        val linkedinUrl = binding.linkedin.text.toString()
        val aboutText = binding.about.text.toString() // Get about text
        val domainText = binding.domain.text.toString() // Get domain text

        if (selectedImageUri != null && !name.isNullOrEmpty() && !bio.isNullOrEmpty()) {
            progressLayout.visibility = View.VISIBLE
            setInputFieldsEnabled(false)
            // Start a coroutine for delay
            CoroutineScope(Dispatchers.Main).launch {
                delay(1000) // Wait for 1 second before proceeding

                val userUid = Utils.getCurrentUserId()
                viewModel.uploadFileToStorage(selectedImageUri!!, userUid, name!!, bio!!, phoneNumber, deviceToken, domainText, linkedinUrl, aboutText, email)
                    .addOnCompleteListener { task ->
                        progressLayout.visibility = View.GONE
                        setInputFieldsEnabled(true)
                        if (task.isSuccessful) {
                            startActivity(Intent(this@FirstTimeActivity, MainActivity::class.java))
                        } else {
                            Utils.showToast(this@FirstTimeActivity, "Upload failed: ${task.exception?.message}")
                        }
                    }
            }
        } else {
            Utils.showToast(this, "Please fill all fields and select an image before uploading.")
        }
    }

    private fun setInputFieldsEnabled(isEnabled: Boolean) {
        binding.username.isEnabled = isEnabled
        binding.bio.isEnabled = isEnabled
        binding.phone.isEnabled = isEnabled
        binding.linkedin.isEnabled = isEnabled
        binding.about.isEnabled = isEnabled
        binding.domain.isEnabled = isEnabled
        binding.btnImage.isEnabled = isEnabled
        binding.uploadButton.isEnabled = isEnabled
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFirstTimeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this).get(FirstTimeInfoViewModel::class.java)
        getDeviceToken()

        userNumber = intent.getStringExtra("USER_NUMBER").toString()
        email = intent.getStringExtra("EMAIL").toString()
        progressLayout = findViewById(R.id.progressLayout)
        // Add TextWatchers for the input fields
        setupTextWatchers()

        binding.btnImage.setOnClickListener { selectedImage.launch("image/*") }
        binding.uploadButton.setOnClickListener {
            saveUserInfo(this,true)
            uploadDetails() } // Trigger upload on button click
    }

    private fun setupTextWatchers() {
        binding.username.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { name = s.toString(); enableUploadButton() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.bio.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { bio = s.toString(); enableUploadButton() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Add other TextWatchers similarly for domain, linkedin, about, and phone...
    }

    private fun getDeviceToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                deviceToken = task.result ?: ""
                Log.d("FCM Token", "Token: $deviceToken")
            } else {
                Log.w("FCM Token", "Fetching FCM registration token failed", task.exception)
            }
        }
    }
}

