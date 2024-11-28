package com.studymint.views.onetimeinfo

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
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
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.messaging.FirebaseMessaging
import com.studymint.R
import com.studymint.Utils
import com.studymint.databinding.ActivityFirstTimeEditBinding
import com.studymint.viewmodels.FirstTimeInfoViewModel
import com.studymint.views.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class FirstTimeActivityEdit : AppCompatActivity() {
    private lateinit var binding: ActivityFirstTimeEditBinding
    private lateinit var viewModel: FirstTimeInfoViewModel
    private var initialName: String? = null
    private var initialBio: String? = null
    private var initialDomain: String? = null
    private var initialLinkedin: String? = null
    private var initialUpiId: String? = null
    private var initialAbout: String? = null
    private var initialNumber: String? = null
    private var name: String? = null
    private var bio: String? = null
    private var domain: String? = null
    private var linkedin: String? = null
    private var upiId: String? = null
    private lateinit var email: String
    private var userNumber: String? = null
    private lateinit var deviceToken: String
    private lateinit var progressLayout: FrameLayout
    private var initialImageUri: String = ""

    private var selectedImageUri: Uri? = null // Store selected image URI

    private val selectedImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                selectedImageUri = it
                Glide.with(binding.btnImage.context)
                    .load(selectedImageUri)
                    .transform(CircleCrop()) // Use CircleCrop to display circular image
                    .into(binding.btnImage) // Display the selected image
                enableUploadButton() // Enable the upload button if any change is made
            }
        }

    private fun enableUploadButton() {
        val nameChanged = binding.username.text.toString() != (initialName ?: "")
        val bioChanged = binding.bio.text.toString() != (initialBio ?: "")
        val domainChanged = binding.domain.text.toString() != (initialDomain ?: "")
        val linkedinChanged = binding.linkedin.text.toString() != (initialLinkedin ?: "")
        val upiChanged = ""
        val imageChanged = selectedImageUri?.toString() != initialImageUri
        val isNameEmpty = binding.username.text.toString().trim().isEmpty()
        val isBioEmpty = binding.bio.text.toString().trim().isEmpty()
        val isDomainEmpty = binding.domain.text.toString().trim().isEmpty()
        val isNumEmpty = binding.phone.text.toString().trim().isEmpty()
        val isPhoneEmpty = binding.phone.text.toString() != (initialNumber ?: "")
        val isAboutEmpty = binding.about.text.toString() != (initialAbout ?: "")
        // Enable the "Save" button if any of the fields or the image has changed
        binding.uploadButton.isEnabled =
            !(isNameEmpty || isBioEmpty || isDomainEmpty || isNumEmpty) &&
                    (nameChanged || bioChanged || domainChanged || linkedinChanged || imageChanged || isPhoneEmpty || isAboutEmpty)

        // For debugging, you can print out the result
//        Utils.showToast(this, "domainChanged=$isPhoneEmpty, linkedinChanged=$isAboutEmpty")
    }


    private fun saveUserInfo(context: Context, info: Boolean) {
        val sharedPreferences = context.getSharedPreferences("appPrefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putBoolean("info", info)
        editor.apply()
    }

    private fun uploadDetails() {
        val phoneNumber = binding.phone.text.toString()
        val linkedinUrl = binding.linkedin.text.toString()
        val aboutText = binding.about.text.toString() // Get about text
        val domainText = binding.domain.text.toString() // Get domain text
        val upi = ""
        val currname = binding.username.text.toString() ?: ""
        val currbio = binding.bio.text.toString() ?: ""

        if (selectedImageUri != null && !name.isNullOrEmpty() && !bio.isNullOrEmpty() && !userNumber.isNullOrEmpty()) {
            progressLayout.visibility = View.VISIBLE
            binding.OTPFragment.setNavigationOnClickListener(null);
            setInputFieldsEnabled(false)
            // Start a coroutine for delay
            CoroutineScope(Dispatchers.Main).launch {
                delay(1000) // Wait for 1 second before proceeding

                val userUid = Utils.getCurrentUserId()
                viewModel.uploadFileToStorage(
                    selectedImageUri!!,
                    userUid,
                    currname,
                    currbio,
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

                            startActivity(
                                Intent(
                                    this@FirstTimeActivityEdit,
                                    MainActivity::class.java
                                )
                            )
                        } else {
                            viewModel.updateUserMetadata(
                                userUid,
                                name = currname,
                                bio = currbio,
                                number = userNumber,
                                deviceToken = deviceToken,
                                domain = domainText,
                                linkedin = linkedinUrl,
                                about = aboutText,
                                email = Utils.getEmailId(),
                                upi = upi,
                                verificationStatus = "NOT VERIFIED"
                            )
                            startActivity(
                                Intent(
                                    this@FirstTimeActivityEdit,
                                    MainActivity::class.java
                                )
                            )
//                            Utils.showToast(this@FirstTimeActivity, "Upload failed: ${task.exception?.message}")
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
        binding = ActivityFirstTimeEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this).get(FirstTimeInfoViewModel::class.java)
        getDeviceToken()
        val userUid = intent.getStringExtra("user_uid") ?: ""
        val userName = intent.getStringExtra("user_name") ?: ""
        val userBio = intent.getStringExtra("user_bio") ?: ""
        val userPhone = intent.getStringExtra("user_mobile_number") ?: ""
        val userLinkedin = intent.getStringExtra("user_linkedin") ?: ""
        val userAbout = intent.getStringExtra("user_about") ?: ""
        val userDomain = intent.getStringExtra("user_domain") ?: ""
        val userimg = intent.getStringExtra("user_uri") ?: ""
        val upi = ""
        val useremail = Utils.getEmailId()
//        Utils.showToast(this,useremail)
        initialImageUri = userimg
        initialName = intent.getStringExtra("user_name") ?: "" // Use empty string if null
        initialBio = intent.getStringExtra("user_bio") ?: ""
        initialDomain = intent.getStringExtra("user_domain") ?: ""
        initialLinkedin = intent.getStringExtra("user_linkedin") ?: ""
        initialUpiId = ""
        initialNumber = intent.getStringExtra("user_mobile_number") ?: ""
        initialAbout = intent.getStringExtra("user_about") ?: ""
        // Set text to fields and update variables
        binding.username.setText(userName)
        name = userName // Update variable
        binding.bio.setText(userBio)
        bio = userBio // Update variable
        binding.phone.setText(userPhone)
        email = useremail
        binding.linkedin.setText(userLinkedin)
        binding.about.setText(userAbout)
        binding.domain.setText(userDomain)
//        binding.upi.setText(upi)
        binding.name.text = userName
        binding.num.text = userPhone
//        upiId = upi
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
        enableUploadButton()
        setupBackClick()
        setStatusBarColor()
        binding.pic.setOnClickListener {
            selectedImage.launch("image/*")
        }
        binding.uploadButton.setOnClickListener {
            // Create the MaterialAlertDialogBuilder
            val builder = MaterialAlertDialogBuilder(this)
            builder.setTitle("Important")
                .setMessage("Are you sure you want to edit your details? It will require re-verification for updated details.")
                .setCancelable(false) // Prevent dismissing by tapping outside
                .setPositiveButton("Yes") { dialog, _ ->
                    // User clicked Yes, proceed with saving the user info and uploading details
                    saveUserInfo(this, true)
                    uploadDetails()
                    dialog.dismiss() // Dismiss the dialog after confirmation
                }
                .setNegativeButton("No") { dialog, _ ->
                    // User clicked No, just dismiss the dialog without any action
                    dialog.dismiss()
                }

            // Show the dialog
            val alert = builder.create()
            alert.show()

            // Customize the button colors
            val positiveButton = alert.getButton(AlertDialog.BUTTON_POSITIVE)
            val negativeButton = alert.getButton(AlertDialog.BUTTON_NEGATIVE)

            // Set custom colors for Yes (Green) and No (Red) buttons
            positiveButton.setTextColor(
                ContextCompat.getColor(
                    this,
                    R.color.teal
                )
            ) // Set the color for "Yes"
            negativeButton.setTextColor(
                ContextCompat.getColor(
                    this,
                    R.color.red
                )
            )   // Set the color for "No"
        }

// Trigger upload on button click
    }

    private fun setStatusBarColor() {
        window?.apply {
            val statusBarColors =
                ContextCompat.getColor(this@FirstTimeActivityEdit, R.color.greenblue)
            statusBarColor = statusBarColors
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
        }

    }

    fun clickNew(v: View?) {
        selectedImage.launch("image/*")
    }

    private fun setupBackClick() {
        binding.OTPFragment.setNavigationOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun setupTextWatchers() {
        binding.username.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                enableUploadButton() // Recheck if the fields are modified
                name = s.toString()
                // Validate the phone number
                if (name!!.trim().isEmpty()) {
                    binding.username.error = "Cannot be empty" // Show error if not 10 digits
                } else {
                    binding.username.error = null // Clear the error if valid
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
        binding.phone.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                userNumber = s.toString()
                enableUploadButton()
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
        binding.bio.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                enableUploadButton() // Recheck if the fields are modified
                bio = s.toString()
                // Validate the phone number
                if (bio!!.trim().isEmpty()) {
                    binding.bio.error = "Cannot be empty" // Show error if not 10 digits
                } else {
                    binding.bio.error = null // Clear the error if valid
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.domain.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                enableUploadButton() // Recheck if the fields are modified
                domain = s.toString()
                // Validate the phone number
                if (domain!!.trim().isEmpty()) {
                    binding.domain.error = "Cannot be empty" // Show error if not 10 digits
                } else {
                    binding.domain.error = null // Clear the error if valid
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.linkedin.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                enableUploadButton() // Recheck if the fields are modified
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
        binding.about.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                enableUploadButton() // Recheck if the fields are modified
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
//        binding.upi.addTextChangedListener(object : TextWatcher {
//            override fun afterTextChanged(s: Editable?) {
//                enableUploadButton() // Recheck if the fields are modified
//            }
//
//            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
//            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
//        })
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

