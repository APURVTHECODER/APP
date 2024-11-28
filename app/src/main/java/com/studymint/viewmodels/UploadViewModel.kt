package com.studymint.viewmodels

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.TaskCompletionSource
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.MutableData
import com.google.firebase.database.Transaction
import com.google.firebase.storage.FirebaseStorage
import com.studymint.models.FileMetadata

class UploadViewModel : ViewModel() {

    private val storage = FirebaseStorage.getInstance()
    private val database = FirebaseDatabase.getInstance()

    fun uploadFileToStorage(
        context: Context,
        uri: Uri,
        userUid: String,
        noteId: String,
        title: String,
        category: String,
        desc: String,
        fileType: String,
        status: String,
        viewCount: Long,
        downloadCount: Long,
        likesCount: Long,
        likedBy: HashMap<String, Boolean>
    ): Task<Uri> {

        // Determine the correct file extension based on the file type
        val fileExtension = when (fileType) {
            "PDF" -> ".pdf"
            "IMAGE" -> {
                // Check the URI's content type to determine the appropriate extension
                val mimeType = context.contentResolver.getType(uri)
                when {
                    mimeType?.startsWith("image/jpeg") == true -> ".jpeg"
                    mimeType?.startsWith("image/png") == true -> ".png"
                    else -> {
                        Log.e("Upload Error", "Unsupported image type: $mimeType")
                        return TaskCompletionSource<Uri>().apply {
                            setException(Exception("Unsupported image type"))
                        }.task
                    }
                }
            }

            else -> {
                Log.e("Upload Error", "Unsupported file type: $fileType")
                return TaskCompletionSource<Uri>().apply {
                    setException(Exception("Unsupported file type"))
                }.task
            }
        }

        val fileRef = storage.reference.child("uploads/$userUid/$noteId$fileExtension")

        return fileRef.putFile(uri).continueWithTask { task ->
            if (!task.isSuccessful) {
                throw task.exception ?: Exception("Upload failed")
            }
            // Return the download URL as a Task<Uri>
            fileRef.downloadUrl
        }.addOnSuccessListener { downloadUrl ->
            getUsername(userUid) { username ->
                saveFileMetadata(
                    downloadUrl.toString(),
                    noteId,
                    userUid,
                    title,
                    category,
                    desc,
                    username,
                    fileType,
                    status,
                    viewCount,
                    downloadCount,
                    likesCount,
                    likedBy
                )
            }
        }.addOnFailureListener { exception ->
            Log.e("Upload Error", "Failed to upload file: ${exception.message}")
        }
    }


    private fun saveFileMetadata(
        downloadUrl: String,
        noteId: String,
        userUid: String,
        title: String,
        category: String,
        desc: String,
        username: String?,
        type: String?,
        status: String,
        viewCount: Long,
        downloadCount: Long,
        likesCount: Long,
        likedBy: HashMap<String, Boolean>
    ) {
        val fileMetadata = username?.let {
            FileMetadata(
                userUid, downloadUrl, noteId, title, category, desc,
                username, type, status, viewCount, downloadCount, likesCount, likedBy
            )
        }
        val reference =
            database.getReference("Files").child(userUid).child(noteId) // Use noteId as the key

        reference.setValue(fileMetadata)
            .addOnFailureListener { exception ->
                Log.e("Database Error", "Error saving metadata: ${exception.message}")
            }

        // Update user's uploaded files count and references
        updateUserUploadedFiles(userUid, noteId)
    }

    private fun updateUserUploadedFiles(userUid: String, noteId: String) {
        val userRef = database.getReference("AllUsers/Users/$userUid")

        // Add the note ID to the uploadedFileIds list
        userRef.child("uploadedFileIds").child(noteId).setValue(noteId).addOnSuccessListener {
            // Optionally, you can also increment numofuploadedFiles
            userRef.child("numofuploadedFiles").runTransaction(object : Transaction.Handler {
                override fun doTransaction(currentData: MutableData): Transaction.Result {
                    val count = currentData.value as? Long ?: 0
                    currentData.value = count + 1
                    return Transaction.success(currentData) // Return success
                }

                override fun onComplete(
                    error: DatabaseError?,
                    committed: Boolean,
                    currentData: DataSnapshot?
                ) {
                    if (error != null) {
                        Log.e(
                            "Database Error",
                            "Failed to update user uploaded file count: ${error.message}"
                        )
                    }
                }
            })
        }
    }

    private fun getUsername(userUid: String, onComplete: (String?) -> Unit) {
        val userRef =
            database.getReference("AllUsers/Users/$userUid/name") // Adjust the path if necessary

        userRef.get().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val username = task.result?.getValue(String::class.java)
                println(username + "SUCCESSzzz")
                onComplete(username)
            } else {
                Log.e("Database Error", "Failed to retrieve username: ${task.exception?.message}")
                onComplete(null)
                println("FAILURESzzz")
            }
        }
    }

}
