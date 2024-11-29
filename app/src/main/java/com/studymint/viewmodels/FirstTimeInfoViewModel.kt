package com.studymint.viewmodels

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.android.gms.tasks.Task
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import com.studymint.models.Notes
import kotlinx.coroutines.flow.MutableStateFlow

class FirstTimeInfoViewModel : ViewModel() {
    private val storageRef = FirebaseStorage.getInstance().reference
    private val databaseRef = FirebaseDatabase.getInstance().getReference("AllUsers/Users")
    private val _profileImageUrl = MutableStateFlow<String?>(null)
    val profileImageUrl = _profileImageUrl

    fun uploadFileToStorage(
        uri: Uri,
        userUid: String,
        name: String,
        bio: String,
        number: String,
        deviceToken: String,
        domain: String,
        linkedin: String,
        about: String,
        email: String,
        eligibility: String,
        upi: String,
        transaction: String,
        verificationStatus: String
    ): Task<Uri> {
        val imageRef = storageRef.child("/uploads/$userUid/$userUid.jpg")

        return imageRef.putFile(uri).continueWithTask { task ->
            if (!task.isSuccessful) {
                throw task.exception ?: Exception("Upload failed")
            }
            imageRef.downloadUrl // This returns a Task<Uri>
        }.addOnSuccessListener { downloadUri ->
            val profileImageUrl = downloadUri.toString()
            Log.d("Upload", "Profile image uploaded: $profileImageUrl")
            _profileImageUrl.value = profileImageUrl
            saveUserMetadata(
                userUid,
                profileImageUrl,
                name,
                bio,
                number,
                deviceToken,
                domain,
                linkedin,
                about,
                email,
                eligibility,
                upi,
                transaction,
                verificationStatus
            )
        }
    }

    fun fetchProfileImageUrl(userUid: String, callback: (String?) -> Unit) {
        databaseRef.child(userUid).child("profileImage").addListenerForSingleValueEvent(object :
            ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val imageUrl = snapshot.getValue(String::class.java)
                callback(imageUrl)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("Database", "Failed to fetch profile image URL: ${error.message}")
                callback(null)
            }
        })
    }

    private fun saveUserMetadata(
        userUid: String,
        profileImageUrl: String,
        name: String,
        bio: String,
        number: String,
        deviceToken: String,
        domain: String,
        linkedin: String,
        about: String,
        email: String,
        eligibility: String,
        upi: String,
        transaction: String,
        verificationStatus: String,
    ) {
        getNumOfUploadedFiles(userUid) { numFiles ->
            getEarnings(userUid) { earnings ->
                getDownloadCount(userUid) { downloadCount ->
                    getEligible(userUid) { dbEligibility ->
                        getTransaction(userUid) { dbtransaction ->
                            getPaid(userUid) { dbpaid ->

                                // Determine the values for numofuploadedFiles, earnings, and downloadCount
                                val numofUploadedFiles = numFiles ?: 0
                                val totalEarnings = earnings ?: 0
                                val totalDownloadCount = downloadCount ?: 0
                                val paid = dbpaid ?: 0.0
                                val finalEligibility = if (dbEligibility == "ELIGIBLE") {
                                    dbEligibility // Keep the existing eligibility
                                } else {
                                    "NOT ELIGIBLE" // Change to NOT ELIGIBLE
                                }
                                val finalTransact = if (dbtransaction == transaction) {
                                    transaction // Keep the existing eligibility
                                } else if (dbtransaction?.trim()
                                        ?.isEmpty() == true || dbtransaction.isNullOrEmpty()
                                ) {
                                    transaction
                                } else {
                                    dbtransaction // Change to NOT ELIGIBLE
                                }
                                val userMetadata = mapOf(
                                    "bio" to bio,
                                    "created" to System.currentTimeMillis().toString(),
                                    "deviceToken" to deviceToken,
                                    "downloadCount" to totalDownloadCount,
                                    "earnings" to totalEarnings,
                                    "mobileNumber" to number,
                                    "name" to name,
                                    "uploadedFiles" to listOf<Notes>(),
                                    "numofuploadedFiles" to numofUploadedFiles,
                                    "profileImage" to profileImageUrl,
                                    "role" to "USER",
                                    "uid" to userUid,
                                    "domain" to domain,
                                    "linkedin" to linkedin,
                                    "about" to about,
                                    "email" to email,
                                    "eligibility" to finalEligibility,
                                    "upi" to upi,
                                    "transaction" to finalTransact,
                                    "verificationStatus" to verificationStatus,
                                    "paidEarnings" to paid
                                )

                                // Save the metadata to the database
                                databaseRef.child(userUid).setValue(userMetadata)
                                    .addOnSuccessListener {
                                        Log.d("Database", "User metadata saved successfully.")
                                    }
                                    .addOnFailureListener { exception ->
                                        Log.e(
                                            "Database",
                                            "Failed to save user metadata: ${exception.message}"
                                        )
                                    }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun getEarnings(userUid: String, callback: (Int?) -> Unit) {
        databaseRef.child(userUid).child("earnings")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val earnings = snapshot.getValue(Int::class.java)
                    callback(earnings)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("Database", "Failed to fetch earnings: ${error.message}")
                    callback(null)
                }
            })
    }

    private fun getVerification(userUid: String, callback: (String?) -> Unit) {
        databaseRef.child(userUid).child("verificationStatus")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val earnings = snapshot.getValue(String::class.java)
                    callback(earnings)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("Database", "Failed to fetch earnings: ${error.message}")
                    callback(null)
                }
            })
    }

    // Function to retrieve download count from the database
    private fun getDownloadCount(userUid: String, callback: (Int?) -> Unit) {
        databaseRef.child(userUid).child("downloadCount")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val downloadCount = snapshot.getValue(Int::class.java)
                    callback(downloadCount)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("Database", "Failed to fetch download count: ${error.message}")
                    callback(null)
                }
            })
    }

    private fun getPaid(userUid: String, callback: (Double?) -> Unit) {
        databaseRef.child(userUid).child("paidEarnings")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val downloadCount = snapshot.getValue(Double::class.java)
                    callback(downloadCount)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("Database", "Failed to fetch download count: ${error.message}")
                    callback(null)
                }
            })
    }

    private fun getTransaction(userUid: String, callback: (String?) -> Unit) {
        databaseRef.child(userUid).child("transaction")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val downloadCount = snapshot.getValue(String::class.java)
                    callback(downloadCount)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("Database", "Failed to fetch download count: ${error.message}")
                    callback(null)
                }
            })
    }

    private fun getEligible(userUid: String, callback: (String?) -> Unit) {
        databaseRef.child(userUid).child("eligibility")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val downloadCount = snapshot.getValue(String::class.java)
                    callback(downloadCount)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("Database", "Failed to fetch download count: ${error.message}")
                    callback(null)
                }
            })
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

    fun updateUserMetadata(
        userUid: String,
        name: String? = null,
        bio: String? = null,
        number: String? = null,
        deviceToken: String? = null,
        domain: String? = null,
        linkedin: String? = null,
        about: String? = null,
        email: String? = null,
        upi: String? = null,
        verificationStatus: String?
    ) {
        val updates = mutableMapOf<String, Any>()

        name?.let { updates["name"] = it }
        bio?.let { updates["bio"] = it }
        number?.let { updates["mobileNumber"] = it }
        deviceToken?.let { updates["deviceToken"] = it }
        domain?.let { updates["domain"] = it }
        linkedin?.let { updates["linkedin"] = it }
        about?.let { updates["about"] = it }
        email?.let { updates["email"] = it }
        upi?.let { updates["upi"] = it }
        verificationStatus?.let { updates["verificationStatus"] = it }

        if (updates.isNotEmpty()) {
            databaseRef.child(userUid).updateChildren(updates)
                .addOnSuccessListener {
                    Log.d("Database", "User metadata updated successfully.")
                }
                .addOnFailureListener { exception ->
                    Log.e("Database", "Failed to update user metadata: ${exception.message}")
                }
        } else {
            Log.d("Database", "No fields to update.")
        }
    }

    fun getNumOfUploadedFiles(userUid: String, callback: (Int?) -> Unit) {
        databaseRef.child(userUid).child("numofuploadedFiles")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val numFiles = snapshot.getValue(Int::class.java)
                    callback(numFiles)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("Database", "Failed to fetch number of uploaded files: ${error.message}")
                    callback(null)
                }
            })
    }


}

