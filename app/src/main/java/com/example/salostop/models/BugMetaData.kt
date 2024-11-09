package com.example.salostop.models

data class BugMetaData(
    val id: String,                    // Unique identifier for the bug
    val url: String,
    val title: String,              // Short title or summary of the bug
    val reportedById: String,
    val reportedByName: String,
    val description: String,        // Detailed description of the bug
    val status: String,          // Current status of the bug (e.g., Open, In Progress, Resolved)
)
