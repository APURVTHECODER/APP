package com.studymint.models

data class User(
    var uid: String = "",
    val name: String = "",
    val bio: String = "",
    val earnings: Double = 0.0,
    val mobileNumber: String = "",
    val uploadedFileIds: HashMap<String, String> = HashMap(),
    val numofuploadedFiles: Int = 0, // Default value for number of uploaded files
    val deviceToken: String = "",
    val downloadCount: Int = 0,
    val emailId: String? = null,
    val role: String = "USER",
    var profileImage: String = "",
    val created: String = "",
    val linkedin: String = "",
    val about: String = "",
    val domain: String = "",
    val eligibility: String = "",
    val upi: String = "",
    val transaction: String = "",
    val verificationStatus: String = "",
    val paidEarnings: Double = 0.0,
    val totalDownloadCount: Int = 0,
) {
    // No-argument constructor
    constructor() : this(
        "",
        "",
        "",
        0.0,
        "",
        HashMap(),
        0,
        "",
        0,
        null,
        "USER",
        "",
        System.currentTimeMillis().toString(),
        "",
        "",
        "",
        "",
        "",
        "",
        "",
        0.0,
        0
    )
}
