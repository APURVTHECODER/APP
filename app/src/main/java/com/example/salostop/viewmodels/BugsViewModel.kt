package com.example.salostop.viewmodels

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.salostop.models.BugMetaData
import com.example.salostop.models.FileMetadata
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.TaskCompletionSource
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.MutableData
import com.google.firebase.database.Transaction
import com.google.firebase.storage.FirebaseStorage

class BugsViewModel : ViewModel()  {
    private val storage = FirebaseStorage.getInstance()
    private val database = FirebaseDatabase.getInstance()

    fun uploadBugToStorage(
        context: Context,
        uri: Uri,
        id: String,
        title: String,
        description: String,
        status: String,
        reportedById: String,
        reportedByName: String,
    ): Task<Uri> {

        // Determine the correct file extension based on the file type
        val fileExtension = when ("IMAGE") {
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
                Log.e("Upload Error", "Unsupported file type")
                return TaskCompletionSource<Uri>().apply {
                    setException(Exception("Unsupported file type"))
                }.task
            }
        }

        val fileRef = storage.reference.child("bugs/$reportedById/$id$fileExtension")

        return fileRef.putFile(uri).continueWithTask { task ->
            if (!task.isSuccessful) {
                throw task.exception ?: Exception("Upload failed")
            }
            // Return the download URL as a Task<Uri>
            fileRef.downloadUrl
        }.addOnSuccessListener { downloadUrl ->
            getUsername(id) { username ->
                saveFileMetadata(
                    downloadUrl.toString(),
                    id,
                    title,
                    description,
                    status,
                    reportedById,
                    reportedByName,
                )
            }
        }.addOnFailureListener { exception ->
            Log.e("Upload Error", "Failed to upload file: ${exception.message}")
        }
    }



    private fun getUsername(userUid: String, onComplete: (String?) -> Unit) {
        val userRef = database.getReference("AllUsers/Users/$userUid/name") // Adjust the path if necessary

        userRef.get().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val username = task.result?.getValue(String::class.java)
                println(username+"SUCCESSzzz")
                onComplete(username)
            } else {
                Log.e("Database Error", "Failed to retrieve username: ${task.exception?.message}")
                onComplete(null)
                println("FAILURESzzz")
            }
        }
    }


    private fun saveFileMetadata(
        downloadUrl: String,
        id: String,
        title: String,
        description: String,
        status: String,
        reportedById: String,
        reportedByName: String,

    ) {
        val fileMetadata = reportedByName?.let {
            BugMetaData(id,downloadUrl,title, reportedById,reportedByName, description ,status
            )
        }
        val reference = database.getReference("Bugs").child(reportedById).child(id) // Use noteId as the key

        reference.setValue(fileMetadata)
            .addOnFailureListener { exception ->
                Log.e("Database Error", "Error saving metadata: ${exception.message}")
            }
    }

}