package com.example.salostop.models

data class Bug(
    val id: Int,                    // Unique identifier for the bug
    val title: String,              // Short title or summary of the bug
    val description: String,        // Detailed description of the bug
    val status: String,          // Current status of the bug (e.g., Open, In Progress, Resolved)
    val reportedById: String,         // User who reported the bug
    val reportedByName: String,
)
