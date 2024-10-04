package com.example.salostop.models

data class Notes(
    val uid: String,
    val nid: String,
    val title: String,
    val status: String,
    val category: String,
    val description: String,
    val sharableLink: String,
    val pdf: String,
    val likes: Int,
    val views: Int,
    val downloads: Int,
    val username: String,
    val tags: List<String>,
    val created: String,
    val likedBy: HashMap<String, Boolean> = hashMapOf("dummyUserId" to false)

)
