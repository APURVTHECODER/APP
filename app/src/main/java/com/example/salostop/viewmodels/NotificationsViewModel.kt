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
import kotlinx.coroutines.tasks.await


class NotificationsViewModel: ViewModel() {
    private val databaseRef = FirebaseDatabase.getInstance().getReference("AllUsers/Users")
    private val databaseRefFiles = FirebaseDatabase.getInstance().getReference("Files")
    private val _userProfile = MutableLiveData<User?>()
    val userProfile: MutableLiveData<User?> get() = _userProfile
    private val storageRef = FirebaseStorage.getInstance().reference
    private val _profileImageUrl = MutableStateFlow<String?>(null)
    val profileImageUrl = _profileImageUrl
    fun getTotalDownloadCount(uid: String): LiveData<Int> {
        val totalDownloadCount = MutableLiveData<Int>()

        // Query to get all files under the specific UID
        databaseRefFiles.child(uid).get().addOnSuccessListener { snapshot ->
            // Initialize the total download count
            var totalCount = 0

            // Iterate through all files under this UID and calculate the download count
            snapshot.children.forEach { fileSnapshot ->
                // Get the downloadCount for each file
                val downloadCount =
                    fileSnapshot.child("downloadCount").getValue(Int::class.java) ?: 0
                // Add the downloadCount to the total count
                totalCount += downloadCount
            }

            // Reference to the earnings and paidEarnings nodes
            val earningsRef = databaseRef.child(uid).child("earnings")
            val prevearningsRef = databaseRef.child(uid).child("paidEarnings")
            val totalDownloadCountRef = databaseRef.child(uid)
                .child("totalDownloadCount") // Store totalDownloadCount separately
            val livecount = databaseRef.child(uid).child("downloadCount")
            val eligibilityRef = databaseRef.child(uid).child("eligibility")
            val transactionRef = databaseRef.child(uid).child("transaction")
            val paymentHistory = databaseRef.child(uid).child("paymentHistory")
            earningsRef.get().addOnSuccessListener { earningsSnapshot ->
                val earnings = earningsSnapshot.getValue(Double::class.java) ?: 0.0

                prevearningsRef.get().addOnSuccessListener { paidEarningsSnapshot ->
                    val paidEarnings = paidEarningsSnapshot.getValue(Double::class.java) ?: 0.0

                    // Calculate the difference between earnings and paidEarnings
                    val difference = earnings - paidEarnings

                    // Determine eligibility based on the difference
                    val eligibilityStatus = if (difference > 500) {
                        "ELIGIBLE"
                    } else {
                        // In the "else" block, set the transaction value to "NO TRANSACTION"
                        transactionRef.setValue("NO TRANSACTION")
                            .addOnSuccessListener {
                                Log.d(
                                    "Transaction",
                                    "Transaction status updated successfully to 'NO TRANSACTION'."
                                )
                            }
                            .addOnFailureListener { exception ->
                                Log.e(
                                    "Transaction",
                                    "Error updating transaction: ${exception.message}"
                                )
                            }

                        "NOT ELIGIBLE"

                    }

                    // Update the eligibility field in the database
                    eligibilityRef.setValue(eligibilityStatus)
                        .addOnSuccessListener {
                            Log.d("Eligibility", "Eligibility status updated successfully.")
                        }
                        .addOnFailureListener { exception ->
                            Log.e("Eligibility", "Failed to update eligibility: ", exception)
                        }
                }
            }
            // Fetch the current paid earnings value
            earningsRef.get().addOnSuccessListener { earningsSnapshot ->
                val earnings = earningsSnapshot.getValue(Double::class.java) ?: 0.0
                livecount.get().addOnSuccessListener { live ->
                    prevearningsRef.get().addOnSuccessListener { earningsSnapshot ->
                        // Get the value of paid earnings, defaulting to 0 if not found
                        val paidEarnings = earningsSnapshot.getValue(Double::class.java) ?: 0.0

                        // Check if the total download count already exists in the database
                        totalDownloadCountRef.get().addOnSuccessListener { totalCountSnapshot ->
                            // Retrieve the stored total download count from the database
                            val storedTotalDownloadCount =
                                totalCountSnapshot.getValue(Int::class.java) ?: 0

                            // Variable to store the final total download count (either calculated or stored)

                            // If the stored total download count is 0 or less than the new calculated total count
                            if (storedTotalDownloadCount < totalCount) {
                                // Calculate the new earnings (don't let earnings decrease if downloads are reduced)
                                val newEarnings =
                                    earnings - paidEarnings // Don't allow earnings to decrease

                                // Update the earnings in the database
                                earningsRef.setValue(newEarnings)

                                // Update the total download count and earnings in the database
                                totalDownloadCountRef.setValue(totalCount)
                            }
                            livecount.setValue(totalCount)
                            // Post the final total download count to LiveData (can be used for UI updates)
                            totalDownloadCount.postValue(storedTotalDownloadCount)
                        }
                    }
                        .addOnFailureListener { exception ->
                            Log.e(
                                "YourViewModel",
                                "Error fetching totalDownloadCount: ${exception.message}"
                            )
                        }
                }.addOnFailureListener { exception ->
                    Log.e("YourViewModel", "Error fetching paid earnings: ${exception.message}")
                }
            }.addOnFailureListener { exception ->
                // Handle failure when fetching the download counts
                Log.e("YourViewModel", "Error fetching download counts: ${exception.message}")
                totalDownloadCount.postValue(0) // Post 0 in case of error
            }
        }

        return totalDownloadCount
    }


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
