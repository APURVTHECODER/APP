package com.example.salostop.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.firebase.database.FirebaseDatabase
data class RedeemRequest(
    val id: String,
    val name: String,
    val amount: Double,
    val Date: String, // Or use timestamp if preferred
    val status: String, // Pending, Approved, etc.
    val number: String,
    val email: String
)

class RedeemViewModel : ViewModel() {

    private val database = FirebaseDatabase.getInstance()

    // Function to save the redeem request to the database
    fun saveRedeemRequest(
        Id: String,
        name: String,
        amount: Double,
        Date: String,
        status: String,
        number: String,
        email: String
    ) {
        // Creating a RedeemRequest object with the provided details
        val redeemRequest = RedeemRequest(
            Id,
            name,
            amount,
            Date,
            status,
            number,
            email,
        )

        // Reference to the "Redeems" node in the Realtime Database
        val reference = database.getReference("Redeems").child(Id).child(name)

        // Save the redeem request object to the database
        reference.setValue(redeemRequest)
            .addOnSuccessListener {
                Log.d("RedeemViewModel", "Redeem request saved successfully.")
            }
            .addOnFailureListener { exception ->
                Log.e("RedeemViewModel", "Error saving redeem request: ${exception.message}")
            }
    }
}