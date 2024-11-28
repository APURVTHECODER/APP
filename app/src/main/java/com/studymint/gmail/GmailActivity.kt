package com.studymint.gmail

import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.studymint.R
import com.studymint.views.MainActivity
import com.studymint.views.onetimeinfo.FirstTimeActivity

class GmailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gmail)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
//        setStatusBarColor()
        saveUserInfo()
        setStatusBarColor()
        if (isUserLoggedIn() && saveUserInfo()) {
            // Navigate to MainActivity
            startActivity(Intent(this, MainActivity::class.java))
            finish() // Finish GmailActivity to remove it from the back stack
            return
        } else if (isUserLoggedIn() && !saveUserInfo()) {
            startActivity(Intent(this, FirstTimeActivity::class.java))
            finish() // Finish GmailActivity to remove it from the back stack
            return
        }


    }

    private fun setStatusBarColor() {
        window?.apply {
            val statusBarColors = ContextCompat.getColor(this@GmailActivity, R.color.white)
            statusBarColor = statusBarColors
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
        }

    }

    private fun isUserLoggedIn(): Boolean {
        // Check login status in SharedPreferences
        val sharedPreferences = getSharedPreferences("appPrefs", MODE_PRIVATE)
        return sharedPreferences.getBoolean("isLoggedIn", false)
    }

    private fun saveUserInfo(): Boolean {
        val sharedPreferences = getSharedPreferences("appPrefs", MODE_PRIVATE)
        return sharedPreferences.getBoolean("info", false)
    }
}