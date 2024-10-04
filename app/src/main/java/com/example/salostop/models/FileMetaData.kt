package com.example.salostop.models

data class FileMetadata(
    val uid: String = "",
    val url: String = "",
    val nid: String? = null,
    val name: String? = null,
    val cat: String = "",
    val desc: String = "",
    val author: String = "",
    val type: String?,
    val status: String,
    val viewCount: Long,
    val downloadCount: Long,
    val likesCount: Long,
    val likedBy: HashMap<String, Boolean>,
)

