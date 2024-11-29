package com.studymint.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference

class DeleteViewModel : ViewModel() {

    private val databaseRef = FirebaseDatabase.getInstance().getReference("Files")
    private val userDatabaseRef =
        FirebaseDatabase.getInstance().getReference("AllUsers/Users")
    private val storageRef = FirebaseStorage.getInstance().reference
    private val userDatabaseRefRedeem = FirebaseDatabase.getInstance().getReference("Redeems")
    private val userDatabaseRefBug = FirebaseDatabase.getInstance().getReference("Bugs")


    fun deleteUserDataChain(userUid: String, callback: (Boolean) -> Unit) {
        deleteUserNotes(userUid) { isNotesDeleted ->
            if (isNotesDeleted) {
                // Step 2: Delete user redeems
                deleteUserRedeems(userUid) { isRedeemsDeleted ->
                    if (isRedeemsDeleted) {
                        // Step 3: Delete user bugs
                        deleteUserBugs(userUid) { isBugsDeleted ->
                            if (isBugsDeleted) {
                                // Step 4: Delete user folder from Firebase Storage
                                deleteUserFolderFromStorage(userUid) { isFolderDeleted ->
                                    if (isFolderDeleted) {
                                        // Step 5: Delete user metadata (profile)
                                        deleteUserMetadata(userUid) { isMetadataDeleted ->
                                            if (isMetadataDeleted) {
                                                Log.d(
                                                    "DeleteUserDataChain",
                                                    "User data deleted successfully."
                                                )
                                                callback(true) // All deletions were successful
                                            } else {
                                                Log.e(
                                                    "DeleteUserDataChain",
                                                    "Failed to delete user metadata."
                                                )
                                                callback(false) // Metadata deletion failed
                                            }
                                        }
                                    } else {
                                        Log.e(
                                            "DeleteUserDataChain",
                                            "Failed to delete user folder from Firebase Storage."
                                        )
                                        callback(false) // Folder deletion failed
                                    }
                                }
                            } else {
                                Log.e("DeleteUserDataChain", "Failed to delete user bugs.")
                                callback(false) // Bugs deletion failed
                            }
                        }
                    } else {
                        Log.e("DeleteUserDataChain", "Failed to delete user redeems.")
                        callback(false) // Redeems deletion failed
                    }
                }
            } else {
                Log.e("DeleteUserDataChain", "Failed to delete user notes.")
                callback(false) // Notes deletion failed
            }
        }
    }


    // Function to delete the user's notes from Firebase Realtime Database
// Function to delete the user's notes (entire UID and all associated nids) from Firebase Realtime Database
    fun deleteUserNotes(userUid: String, callback: (Boolean) -> Unit) {
        Log.d("DeleteNotes", "Attempting to delete notes for user UID: $userUid")

        // Reference to the user's notes under "Files"
        val userNotesRef = databaseRef.child(userUid)

        // Attempt to remove the entire user node and all its children (nids)
        userNotesRef.removeValue()
            .addOnSuccessListener {
                Log.d(
                    "DeleteNotes",
                    "All notes and data for user UID: $userUid deleted successfully."
                )
                callback(true) // Successfully deleted all notes for the user
            }
            .addOnFailureListener { exception ->
                Log.e(
                    "DeleteNotes",
                    "Failed to delete notes for user UID: $userUid. Error: ${exception.message}"
                )
                callback(false) // Failure to delete
            }
    }

    fun deleteUserRedeems(userUid: String, callback: (Boolean) -> Unit) {
        Log.d("DeleteNotes", "Attempting to delete notes for user UID: $userUid")

        // Reference to the user's notes under "Files"
        val userNotesRef = userDatabaseRefRedeem.child(userUid)

        // Attempt to remove the entire user node and all its children (nids)
        userNotesRef.removeValue()
            .addOnSuccessListener {
                Log.d(
                    "DeleteNotes",
                    "All notes and data for user UID: $userUid deleted successfully."
                )
                callback(true) // Successfully deleted all notes for the user
            }
            .addOnFailureListener { exception ->
                Log.e(
                    "DeleteNotes",
                    "Failed to delete notes for user UID: $userUid. Error: ${exception.message}"
                )
                callback(false) // Failure to delete
            }
    }

    fun deleteUserBugs(userUid: String, callback: (Boolean) -> Unit) {
        Log.d("DeleteNotes", "Attempting to delete notes for user UID: $userUid")

        // Reference to the user's notes under "Files"
        val userNotesRef = userDatabaseRefBug.child(userUid)

        // Attempt to remove the entire user node and all its children (nids)
        userNotesRef.removeValue()
            .addOnSuccessListener {
                Log.d(
                    "DeleteNotes",
                    "All notes and data for user UID: $userUid deleted successfully."
                )
                callback(true) // Successfully deleted all notes for the user
            }
            .addOnFailureListener { exception ->
                Log.e(
                    "DeleteNotes",
                    "Failed to delete notes for user UID: $userUid. Error: ${exception.message}"
                )
                callback(false) // Failure to delete
            }
    }

    // Function to delete the user's metadata (profile) from Firebase Realtime Database
    fun deleteUserMetadata(userUid: String, callback: (Boolean) -> Unit) {
        Log.d("DeleteUser", "Attempting to delete user metadata for UID: $userUid")

        // Delete the user from the AllUsers/Users node in Firebase Realtime Database
        userDatabaseRef.child(userUid).removeValue()
            .addOnSuccessListener {
                Log.d("DeleteUser", "User metadata for UID: $userUid deleted successfully.")
                callback(true)
            }
            .addOnFailureListener { exception ->
                Log.e(
                    "DeleteUser",
                    "Failed to delete user metadata for UID: $userUid. Error: ${exception.message}"
                )
                callback(false)
            }
    }

    // Function to delete a user account entirely (metadata + notes)
    fun deleteUserAccount(userUid: String, callback: (Boolean) -> Unit) {
        Log.d("DeleteUserAccount", "Attempting to delete user account with UID: $userUid")

        // Step 1: Delete user's notes from the Realtime Database
        deleteUserNotes(userUid) { isNotesDeleted ->
            if (isNotesDeleted) {
                Log.d("DeleteUserAccount", "User's notes deleted successfully.")
                // Step 2: Finally, delete user metadata (profile) from Realtime Database
                deleteUserMetadata(userUid) { isUserDeleted ->
                    if (isUserDeleted) {
                        Log.d("DeleteUserAccount", "User metadata deleted successfully.")
                        callback(true)
                    } else {
                        Log.e("DeleteUserAccount", "Failed to delete user metadata.")
                        callback(false)
                    }
                }
            } else {
                Log.e("DeleteUserAccount", "Failed to delete user's notes.")
                callback(false)  // If notes deletion fails, stop the process
            }
        }
    }

    fun deleteUserFolderFromStorage(userUid: String, callback: (Boolean) -> Unit) {
        Log.d(
            "DeleteUserFolder",
            "Attempting to delete user folder in Firebase Storage for UID: $userUid"
        )

        // Reference to the user's folder in Firebase Storage under "upload/uid"
        val userFolderRef: StorageReference = storageRef.child("uploads/$userUid")

        // List all the items in the folder (all files under that UID)
        userFolderRef.listAll()
            .addOnSuccessListener { listResult ->
                // If the folder contains files, proceed to delete them
                val itemsToDelete = listResult.items
                Log.d(
                    "DeleteUserFolder",
                    "Found ${itemsToDelete.size} items to delete in the folder."
                )

                if (itemsToDelete.isEmpty()) {
                    Log.d("DeleteUserFolder", "No items found for UID: $userUid")
                    callback(true)  // No items to delete, treat as success
                    return@addOnSuccessListener
                }

                var deletionSuccess = true
                // Delete all the items inside the folder
                for (item in itemsToDelete) {
                    item.delete()
                        .addOnSuccessListener {
                            Log.d("DeleteUserFolder", "File deleted successfully: ${item.name}")
                        }
                        .addOnFailureListener { exception ->
                            Log.e(
                                "DeleteUserFolder",
                                "Failed to delete file ${item.name}: ${exception.message}"
                            )
                            deletionSuccess = false
                        }
                }

                // After deleting all files, we can assume the folder is effectively deleted
                // Return success or failure
                callback(deletionSuccess)
            }
            .addOnFailureListener { exception ->
                Log.e(
                    "DeleteUserFolder",
                    "Failed to list items in the folder for UID: $userUid. Error: ${exception.message}"
                )
                callback(false)  // Failure to list or access the folder
            }
    }
}
