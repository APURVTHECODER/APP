package com.example.salostop.viewmodels

import android.net.Uri
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.salostop.models.Notes
import com.example.salostop.models.User
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow


class NotificationsViewModel: ViewModel() {
    private val databaseRef = FirebaseDatabase.getInstance().getReference("AllUsers/Users")
    private val _userProfile = MutableLiveData<User?>()
    val userProfile: MutableLiveData<User?> get() = _userProfile
    private val storageRef = FirebaseStorage.getInstance().reference
    private val _profileImageUrl = MutableStateFlow<String?>(null)
    val profileImageUrl = _profileImageUrl

    fun fetchUserProfile(userUid: String) {

        databaseRef.child(userUid).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val user = snapshot.getValue(User::class.java)
                    _userProfile.value = user
                } else {
                    Log.e("Firebase", "User profile not found.")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("Firebase", "Failed to fetch user profile: ${error.message}")
            }
        })
    }
    fun uploadFileToStorage(uri: Uri, userUid: String) {
        val imageRef = storageRef.child("/uploads/$userUid.jpg") // Use UID for unique filename

        imageRef.putFile(uri)
            .addOnSuccessListener {
                imageRef.downloadUrl.addOnSuccessListener { downloadUri ->
                    val profileImageUrl = downloadUri.toString()
                    Log.d("Upload", "Profile image uploaded: $profileImageUrl")
                    _profileImageUrl.value = profileImageUrl
                    saveProfileImage(userUid, profileImageUrl) // Update only the profile image
                }
            }
            .addOnFailureListener { exception ->
                Log.e("Upload", "Failed to upload profile image: ${exception.message}")
            }
    }

    private fun saveProfileImage(userUid: String, profileImageUrl: String) {
        val updates = mapOf(
            "profileImage" to profileImageUrl
        )

        databaseRef.child(userUid).child("profileImage").setValue(profileImageUrl)
            .addOnSuccessListener {
                Log.d("Database", "Profile image updated successfully.")
            }
            .addOnFailureListener { exception ->
                Log.e("Database", "Failed to update profile image: ${exception.message}")
            }
    }

}
