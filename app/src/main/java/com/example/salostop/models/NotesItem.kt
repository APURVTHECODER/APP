package com.example.salostop.models;

data class NotesItem(
        val title: String,
        val category: String,
        val uploadedBy: String,
        val downloadUrl: String,
        val imageUrl: String,
        val type: String,
        val status: String,
        val desc: String,
        val bio: String,
        val domain: String,
        val linkedin: String,
        val about: String,
        val viewCount: Long,
        val downloadCount: Long,
        val likesCount: Long,
        val nid: String,
        val uid: String,
        val likedBy: HashMap<String, Boolean> = hashMapOf("dummyUserId" to false) // Initialize with a dummy ID
)
