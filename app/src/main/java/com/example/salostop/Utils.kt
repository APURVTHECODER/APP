package com.example.salostop

import android.content.Context
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.salostop.databinding.ProgressDialogBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import kotlin.random.Random


object Utils
{
    private var dialog : AlertDialog? = null
    private lateinit var result:String
    fun showDialog(context: Context, message: String){
        val progress = ProgressDialogBinding.inflate(LayoutInflater.from(context))
        progress.tvMessage.text = message
        dialog = AlertDialog.Builder(context).setView(progress.root).setCancelable(false).create()
        dialog!!.show()
    }
    fun hideDialog(){
        dialog?.dismiss()
    }
    fun showToast(context: Context, message : String){
        Toast.makeText(context,message,Toast.LENGTH_SHORT).show()
    }
    private var firebaseAuthInstance: FirebaseAuth? =null
    fun getAuthInstance(): FirebaseAuth {
        if(firebaseAuthInstance == null){
            firebaseAuthInstance = FirebaseAuth.getInstance()
        }
        return firebaseAuthInstance!!
    }
    fun getCurrentUserId() : String{
        return FirebaseAuth.getInstance().currentUser?.uid.toString()
    }
    fun getEmailId(): String{
        return FirebaseAuth.getInstance().currentUser?.email.toString()
    }
    fun generateRandomNoteId(length: Int = 10): String {
        val chars = ('a'..'z') + ('A'..'Z') + ('0'..'9')
        return (1..length)
            .map { Random.nextInt(0, chars.size) }
            .map(chars::get)
            .joinToString("")
    }

    fun getCurrentDate() : String{
        val currentData = LocalDate.now()
        val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
        return currentData.format(formatter)
    }
    suspend fun getDeviceToken(): String {
        return suspendCoroutine { continuation ->
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val token = task.result
                    Log.d("FCM Token", "Token: $token")
                    continuation.resume(token)
                } else {
                    Log.w("FCM Token", "Fetching FCM registration token failed", task.exception)
                    continuation.resume("null") // Or handle it appropriately
                }
            }
        }
    }
    fun isUserLoggedIn(context: Context): Boolean {
        val sharedPreferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        return sharedPreferences.getBoolean("isLoggedIn", false)
    }

}