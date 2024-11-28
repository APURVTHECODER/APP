package com.studymint.views.onetimeinfo

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.google.firebase.messaging.FirebaseMessaging
import com.studymint.R
import com.studymint.Utils
import com.studymint.databinding.ActivityFirstTimeBinding
import com.studymint.viewmodels.FirstTimeInfoViewModel
import com.studymint.views.MainActivity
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
    private var userNumber: String? = null
    private lateinit var deviceToken: String
    private lateinit var progressLayout: FrameLayout

    private var selectedImageUri: Uri? = null // Store selected image URI
    private val handler =
        Handler(Looper.getMainLooper()) // Handler to execute tasks on the main thread

    private val reminderRunnable = object : Runnable {
        override fun run() {
            // Show prompt every 10 seconds if image is not uploaded
            if (selectedImageUri == null) {
                Utils.showToast(this@FirstTimeActivity, "Upload Image & Fill Details")
            }
            // Repeat every 10 seconds
            handler.postDelayed(this, 90000)
        }
    }
    private val selectedImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                selectedImageUri = it // Store the selected image URI
                // Load the image using Glide in a circular format
//            binding.hintTextView.visibility=View.GONE
                Glide.with(binding.btnImage.context)
                    .load(selectedImageUri)
                    .transform(CircleCrop()) // This transforms the image into a circle
                    .into(binding.btnImage) // Show selected image

                // Enable the upload button if all fields are filled
            }
        }

    private fun startReminder() {
        handler.post(reminderRunnable) // Start the reminder task
    }


    private fun saveUserInfo(context: Context, info: Boolean) {
        val sharedPreferences = context.getSharedPreferences("appPrefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putBoolean("info", info)
        editor.apply()
    }

    fun clickNew(v: View?) {
        selectedImage.launch("image/*")
    }

    private fun uploadDetails() {
        // Retrieve values from input fields
        val phoneNumber = binding.phone.text.toString()
        val linkedinUrl = binding.linkedin.text.toString()
        val aboutText = binding.about.text.toString() // Get about text
        val domainText = binding.domain.text.toString() // Get domain text
        val upi = ""

        // The image must be selected and all other fields must be filled
        if (selectedImageUri != null && !name.isNullOrEmpty() && !bio.isNullOrEmpty() && !userNumber.isNullOrEmpty() && !domain.isNullOrEmpty()) {
            progressLayout.visibility = View.VISIBLE
            setInputFieldsEnabled(false)
//            Utils.showToast(this,userNumber.toString())
            // Start a coroutine for delay
            CoroutineScope(Dispatchers.Main).launch {
                delay(1000) // Wait for 1 second before proceeding

                val userUid = Utils.getCurrentUserId()
                viewModel.uploadFileToStorage(
                    selectedImageUri!!,
                    userUid,
                    name!!,
                    bio!!,
                    phoneNumber,
                    deviceToken,
                    domainText,
                    linkedinUrl,
                    aboutText,
                    Utils.getEmailId(),
                    "NOT ELIGIBLE",
                    "",
                    "NO TRANSACTION",
                    "NOT VERIFIED"
                )
                    .addOnCompleteListener { task ->
                        progressLayout.visibility = View.GONE
                        setInputFieldsEnabled(true)
                        if (task.isSuccessful) {
                            startActivity(Intent(this@FirstTimeActivity, MainActivity::class.java))
                        } else {
                            viewModel.updateUserMetadata(
                                userUid,
                                name = name,
                                bio = bio,
                                number = userNumber,
                                deviceToken = deviceToken,
                                domain = domainText,
                                linkedin = linkedinUrl,
                                about = aboutText,
                                email = Utils.getEmailId(),
                                upi = upi,
                                verificationStatus = "NOT VERIFIED"
                            )
                            startActivity(Intent(this@FirstTimeActivity, MainActivity::class.java))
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

    private fun setStatusBarColor() {
        window?.apply {
            val statusBarColors = ContextCompat.getColor(this@FirstTimeActivity, R.color.greenblue)
            statusBarColor = statusBarColors
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFirstTimeBinding.inflate(layoutInflater)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        setContentView(binding.root)
        viewModel = ViewModelProvider(this).get(FirstTimeInfoViewModel::class.java)
        getDeviceToken()
        setStatusBarColor()
        val userUid = intent.getStringExtra("user_uid") ?: ""
        val userName = intent.getStringExtra("user_name") ?: ""
        val userBio = intent.getStringExtra("user_bio") ?: ""
        val userPhone = intent.getStringExtra("user_mobile_number") ?: ""
        val userLinkedin = intent.getStringExtra("user_linkedin") ?: ""
        val userAbout = intent.getStringExtra("user_about") ?: ""
        val userDomain = intent.getStringExtra("user_domain") ?: ""
        val userimg = intent.getStringExtra("user_uri") ?: ""
        val useremail = Utils.getEmailId()
//        Utils.showToast(this,useremail)
        // Set text to fields and update variables
        binding.username.setText(userName)
        name = userName // Update variable
        binding.bio.setText(userBio)
        bio = userBio // Update variable
        binding.phone.setText(userPhone)
        email = useremail
        startReminder()
        binding.linkedin.setText(userLinkedin)
        linkedin = userLinkedin
        binding.about.setText(userAbout)
        about = userAbout
        binding.domain.setText(userDomain)
        domain = userDomain
        binding.phone.setText(userPhone)
        userNumber = userPhone
        if (!userimg.isNullOrEmpty()) {
            Glide.with(this)
                .load(userimg) // Load the image from the URL
                .transform(CircleCrop()) // Use CircleCrop if you want a circular image
                .into(binding.btnImage)
            selectedImageUri = Uri.parse(userimg)// Set the image into your ImageView
        }
        email = intent.getStringExtra("EMAIL").toString()
        progressLayout = findViewById(R.id.progressLayout)
        // Add TextWatchers for the input fields
        setupTextWatchers()


        binding.btnImage.setOnClickListener {
            // Image upload can happen any time
            selectedImage.launch("image/*") // Let the user choose an image without restrictions
        }

        binding.uploadButton.setOnClickListener {
            saveUserInfo(this, true)
            uploadDetails()
        } // Trigger upload on button click
    }

    private fun setupTextWatchers() {
        binding.username.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                name = s.toString();
                if (name!!.trim().isEmpty()) {
                    binding.username.error =
                        "Cannot be empty" // Show error if not 10 digits
                } else {
                    binding.username.error = null // Clear the error if valid
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.bio.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                bio = s.toString();
                // Validate the phone number
                if (bio!!.trim().isEmpty()) {
                    binding.bio.error =
                        "Cannot be empty" // Show error if not 10 digits
                } else {
                    binding.bio.error = null // Clear the error if valid
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.phone.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                userNumber = s.toString()

                // Validate the phone number
                if (userNumber?.length != 10) {
                    binding.phone.error =
                        "Phone number must be 10 digits" // Show error if not 10 digits
                } else {
                    binding.phone.error = null // Clear the error if valid
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.domain.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                domain = s.toString();
                if (domain!!.trim().isEmpty()) {
                    binding.domain.error =
                        "Cannot be empty" // Show error if not 10 digits
                } else {
                    binding.domain.error = null // Clear the error if valid
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Add other TextWatchers for domain, linkedin, about, and phone...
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

