package com.example.salostop.views.onetimeinfo

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.example.salostop.R
import com.example.salostop.Utils
import com.example.salostop.databinding.ActivityFirstTimeBinding
import com.example.salostop.views.MainActivity
import com.example.salostop.viewmodels.FirstTimeInfoViewModel
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FirstTimeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFirstTimeBinding
    private lateinit var viewModel: FirstTimeInfoViewModel
    private var name: String? = null
    private var bio: String? = null
    private  var domain: String? =null
    private  var linkedin: String? =null
    private  var about: String?= null
    private lateinit var userNumber: String
    private lateinit var deviceToken: String

    private val selectedImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val userUid = Utils.getCurrentUserId() // Replace with actual user UID
            if (!name.isNullOrEmpty() && !bio.isNullOrEmpty()) {
                viewModel.uploadFileToStorage(it, userUid, name!!, bio!!,userNumber,deviceToken,domain!!,linkedin!!,about!!) // Pass name and bio here
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
            } else {
                Utils.showToast(this,"Name and Bio must be filled before uploading an image")
                Log.e("FirstTimeActivity", "Name and Bio must be filled before uploading an image.")
            }
        }
    }

    private fun onContinueClick() {
            name = binding.username.text.toString() // Get name from EditText
            bio = binding.bio.text.toString() // Get bio from EditText

    }

    private fun observeProfileImage() {
        CoroutineScope(Dispatchers.Main).launch {
            viewModel.profileImageUrl.collect { imageUrl ->
                imageUrl?.let {
                    Glide.with(this@FirstTimeActivity)
                        .load(it)
                        .into(binding.btnImage) // Ensure this matches the ID in your XML
                }
            }
        }
    }
    private fun getDeviceToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                 deviceToken = task.result
                Log.d("FCM Token", "Token: $deviceToken")
                // Pass the token to the ViewModel when uploading user data
            } else {
                Log.w("FCM Token", "Fetching FCM registration token failed", task.exception)
            }
        }
    }
    private fun enableImageSelection() {
        binding.btnImage.isEnabled = !name.isNullOrEmpty() && !bio.isNullOrEmpty()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFirstTimeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this).get(FirstTimeInfoViewModel::class.java)
        observeProfileImage()
        onContinueClick()
        getDeviceToken()
        userNumber = intent.getStringExtra("USER_NUMBER").toString()
        // Add TextWatchers to monitor changes
        binding.username.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                name = s.toString()
                enableImageSelection()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        binding.bio.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                bio = s.toString()
                enableImageSelection()
            }

            override fun afterTextChanged(s: Editable?) {}
        })
        binding.domain.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                domain = s.toString()
                enableImageSelection()
            }

            override fun afterTextChanged(s: Editable?) {}
        })
        binding.linkedin.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                linkedin = s.toString()
                enableImageSelection()
            }

            override fun afterTextChanged(s: Editable?) {}
        })
        binding.about.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                about = s.toString()
                enableImageSelection()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        onImageSelectClicked()
    }

    private fun onImageSelectClicked() {
        binding.btnImage.setOnClickListener {
            selectedImage.launch("image/*")
        }
    }
}
