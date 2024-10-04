package com.example.salostop.viewmodels

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.salostop.models.Notes
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow

class FirstTimeInfoViewModel : ViewModel() {
    private val storageRef = FirebaseStorage.getInstance().reference
    private val databaseRef = FirebaseDatabase.getInstance().getReference("AllUsers/Users")
    private val _profileImageUrl = MutableStateFlow<String?>(null)
    val profileImageUrl = _profileImageUrl

    fun uploadFileToStorage(uri: Uri, userUid: String, name: String, bio: String,number: String,deviceToken: String,domain: String,linkedin: String,about: String) {
        val imageRef = storageRef.child("/uploads/$userUid.jpg") // Use UID for unique filename

        imageRef.putFile(uri)
            .addOnSuccessListener {
                imageRef.downloadUrl.addOnSuccessListener { downloadUri ->
                    val profileImageUrl = downloadUri.toString()
                    Log.d("Upload", "Profile image uploaded: $profileImageUrl")
                    _profileImageUrl.value = profileImageUrl
                    saveUserMetadata(userUid, profileImageUrl, name, bio,number,deviceToken,domain,linkedin,about) // Pass name and bio
                }
            }
            .addOnFailureListener { exception ->
                Log.e("Upload", "Failed to upload profile image: ${exception.message}")
            }
    }

    private fun saveUserMetadata(userUid: String, profileImageUrl: String, name: String, bio: String,number: String,deviceToken: String,domain: String,linkedin: String,about: String) {
        val userMetadata = mapOf(
            "bio" to bio, // Include profession
            "created" to System.currentTimeMillis().toString(), // Example of setting created timestamp
            "deviceToken" to deviceToken,
            "downloadCount" to 0,
            "earnings" to 0,
            "mobileNumber" to number, // Replace with actual mobile number
            "name" to name, // Include name
            "uploadedFiles" to  listOf<Notes>(),
            "numofuploadedFiles" to 0,
            "profileImage" to profileImageUrl,
            "role" to "USER",
            "uid" to userUid,
            "domain" to domain,
            "linkedin" to linkedin,
            "about" to about,
        )

        databaseRef.child(userUid).setValue(userMetadata)
            .addOnSuccessListener {
                Log.d("Database", "User metadata saved successfully.")
            }
            .addOnFailureListener { exception ->
                Log.e("Database", "Failed to save user metadata: ${exception.message}")
            }
    }
    fun updateDeviceToken(userUid: String, newDeviceToken: String) {
        databaseRef.child(userUid).child("deviceToken").setValue(newDeviceToken)
            .addOnSuccessListener {
                Log.d("Database", "Device token updated successfully.")
            }
            .addOnFailureListener { exception ->
                Log.e("Database", "Failed to update device token: ${exception.message}")
            }
    }
}

