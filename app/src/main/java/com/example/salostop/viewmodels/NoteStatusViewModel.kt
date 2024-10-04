package com.example.salostop.viewmodels;

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.salostop.models.NotesItem
import com.example.salostop.models.StatusItem
import android.util.Log
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class NoteStatusViewModel : ViewModel() {
    private val _notesItems = MutableLiveData<List<NotesItem>>()
    val notesItems: LiveData<List<NotesItem>> get() = _notesItems

    private val database = FirebaseDatabase.getInstance()

    init {
        loadNotesItems()
    }

    private fun loadNotesItems() {
        val referenceFiles = database.getReference("Files")
        val referenceUsers = database.getReference("AllUsers").child("Users")

        referenceFiles.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val notesList = mutableListOf<NotesItem>()

                for (userFolder in snapshot.children) {
                    for (noteSnapshot in userFolder.children) {
                        val title = noteSnapshot.child("name").getValue(String::class.java) ?: ""
                        val category = noteSnapshot.child("cat").getValue(String::class.java) ?: ""
                        val author = noteSnapshot.child("author").getValue(String::class.java) ?: ""
                        val url = noteSnapshot.child("url").getValue(String::class.java) ?: ""
                        val uid = noteSnapshot.child("uid").getValue(String::class.java) ?: ""
                        var imageUrl = ""
                        var bio = ""
                        var domain = ""
                        var linkedin = ""
                        var about = ""
                        val viewCount = noteSnapshot.child("viewCount").getValue(Long::class.java) ?: 0L
                        val downloadCount = noteSnapshot.child("downloadCount").getValue(Long::class.java) ?: 0L
                        val likesCount = noteSnapshot.child("likesCount").getValue(Long::class.java) ?: 0L
                        val nid = noteSnapshot.child("nid").getValue(String::class.java) ?: ""
                        val type = noteSnapshot.child("type").getValue(String::class.java) ?: ""
                        val status = noteSnapshot.child("status").getValue(String::class.java) ?: ""
                        val desc = noteSnapshot.child("desc").getValue(String::class.java) ?: ""

                        // Fetch user details in a separate listener
                        referenceUsers.addListenerForSingleValueEvent(object : ValueEventListener {
                            override fun onDataChange(userSnapshot: DataSnapshot) {
                                if (userSnapshot.exists()) {
                                    for (user in userSnapshot.children) {
                                        if (user.key == uid) {
                                            imageUrl = user.child("profileImage").getValue(String::class.java) ?: ""
                                            bio = user.child("bio").getValue(String::class.java) ?: ""
                                            domain = user.child("domain").getValue(String::class.java) ?: ""
                                            linkedin = user.child("linkedin").getValue(String::class.java) ?: ""
                                            about = user.child("about").getValue(String::class.java) ?: ""
                                            break
                                        }
                                    }
                                }

                                // Add the note to the list only if it has valid fields
                                if (title.isNotEmpty() && category.isNotEmpty() && author.isNotEmpty()) {
                                    notesList.add(
                                        NotesItem(
                                            title, category, author, url, imageUrl, type,
                                            status, desc, bio, domain, linkedin, about,
                                            viewCount, downloadCount, likesCount, nid, uid
                                        )
                                    )
                                    // Update LiveData after adding a note
                                    _notesItems.value = notesList
                                }
                            }

                            override fun onCancelled(error: DatabaseError) {
                                Log.e("Database Error", error.message)
                            }
                        })
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("Database Error", error.message)
            }
        })
    }
}


