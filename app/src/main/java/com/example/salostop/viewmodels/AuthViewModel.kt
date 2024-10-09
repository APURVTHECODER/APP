package com.example.salostop.viewmodels

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.appcompat.app.AppCompatActivity.MODE_PRIVATE
import androidx.core.net.toUri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.salostop.Utils
import com.example.salostop.models.User
import com.google.firebase.FirebaseException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

class AuthViewModel : ViewModel() {

    private val _verificationId = MutableStateFlow<String?>(null)
    private val _otpSent = MutableStateFlow(false)
    val otpSent = _otpSent
    private val _isSignedInSuccess = MutableStateFlow(false)
    val isSignedInSuccess = _isSignedInSuccess
    private val _isCurrentUser = MutableStateFlow(false)
    val isCurrentUser = _isCurrentUser
    val storage = FirebaseStorage.getInstance()
    val storageRef = storage.reference
    private val databaseRef = FirebaseDatabase.getInstance().getReference("AllUsers/Users")

    init {
        Utils.getAuthInstance().currentUser?.let {
            _isCurrentUser.value = true
        }
    }
    fun userInfo(context: Context, isLoggedIn: Boolean) {
        val sharedPreferences = context.getSharedPreferences("appPrefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putBoolean("info", isLoggedIn)
        editor.apply()
    }
    fun saveLoginState(context: Context, isLoggedIn: Boolean) {
        val sharedPreferences = context.getSharedPreferences("appPrefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putBoolean("isLoggedIn", isLoggedIn)
        editor.apply()
    }
//    suspend fun addUserInfoGoogle(user: User, email: String) {
//        val token = Utils.getDeviceToken()
//        val userInfoReference = databaseRef.child(user.uid!!)
//        val userInfo = mapOf(
//            "uid" to user.uid,
//            "email" to email,
//            "deviceToken" to token,
//        )
//        println("BCCCCCCCC"+email)
//        userInfoReference.updateChildren(userInfo).await()
//    }
    fun isUserLoggedIn(context: Context): Boolean {
        val sharedPreferences = context.getSharedPreferences("appPrefs", Context.MODE_PRIVATE)
        return sharedPreferences.getBoolean("isLoggedIn", false)
    }
    fun sendOTP(userNumber: String, activity: Activity) {
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                Log.d("Auth", "Verification completed")
            }

            override fun onVerificationFailed(e: FirebaseException) {
                Log.e("Auth", "Verification failed: ${e.message}")
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken,
            ) {
                _verificationId.value = verificationId
                _otpSent.value = true
                Log.d("Auth", "Code sent: $verificationId")
            }
        }

        val options = PhoneAuthOptions.newBuilder(Utils.getAuthInstance())
            .setPhoneNumber("+91$userNumber") // Phone number to verify
            .setTimeout(60L, TimeUnit.SECONDS) // Timeout and unit
            .setActivity(activity) // Activity (for callback binding)
            .setCallbacks(callbacks) // OnVerificationStateChangedCallbacks
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    fun signInWithPhoneAuthCredential(otp: String, userNumber: String, user: User) {
        val credential = PhoneAuthProvider.getCredential(_verificationId.value.toString(), otp)

        Utils.getAuthInstance().signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    user.uid = Utils.getCurrentUserId()
                    Log.d("Auth", "Sign-in successful, UID: ${user.uid}")
                    updateUserInDatabase(user)
                    _isSignedInSuccess.value = true
                } else {
                    Log.e("Auth", "Sign-in failed: ${task.exception?.message}")
                    _isSignedInSuccess.value = false
                }
            }
    }

    private fun updateUserInDatabase(user: User) {
        val userRef = FirebaseDatabase.getInstance().getReference("AllUsers/Users/${Utils.getCurrentUserId()}")
        userRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) {
                    // Only write data if it doesn't exist
                    userRef.setValue(user).addOnSuccessListener {
                        Log.d("Database", "User data added successfully for UID: ${user.uid}")
                    }.addOnFailureListener { exception ->
                        Log.e("Database", "Failed to add user data: ${exception.message}")
                    }
                } else {
                    Log.d("Database", "User data already exists for UID: ${user.uid}. No changes made.")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("Database", "Failed to check if user data exists: ${error.message}")
            }
        })
    }
    fun checkIfUserExists(phoneNumber: String): LiveData<Boolean> {
        val result = MutableLiveData<Boolean>()

        databaseRef.orderByChild("mobileNumber").equalTo(phoneNumber).addListenerForSingleValueEvent(object :
            ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                result.value = snapshot.exists() // true if user exists
            }

            override fun onCancelled(error: DatabaseError) {
                result.value = false // Default to false on error
            }
        })

        return result
    }

    fun logout(context: Context) {
        // Clear the login state in SharedPreferences
        Utils.getAuthInstance().signOut()
        saveLoginState(context, false)
        // Optionally, perform Firebase logout if needed
        // Utils.getAuthInstance().signOut()
    }



}
