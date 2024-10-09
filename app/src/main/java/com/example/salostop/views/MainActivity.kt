package com.example.salostop.views

import android.content.Context
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.salostop.R
import com.example.salostop.Utils
import com.example.salostop.databinding.ActivityMainBinding
import com.example.salostop.viewmodels.FirstTimeInfoViewModel
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks
import kotlinx.coroutines.launch
import android.content.Intent
import com.example.salostop.gmail.GmailFragment
import com.example.salostop.views.login.LoginActivity
import com.example.salostop.views.onetimeinfo.FirstTimeActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: FirstTimeInfoViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!isUserAuthenticated()) {
            // Redirect to LoginActivity if not authenticated
            startActivity(Intent(this, GmailFragment::class.java))
            finish() // Call finish to prevent going back to this activity
            return // Exit this method
        }
        if(!userInfo()){
            startActivity(Intent(this, FirstTimeActivity::class.java))
            finish() // Call finish to prevent going back to this activity
            return
        }
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setStatusBarColor()
        val navView: BottomNavigationView = binding.navView
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.activity_main) as NavHostFragment
        val navController = navHostFragment.navController

        // Set up the bottom navigation view with the nav controller
        navView.setupWithNavController(navController)

        // Set the item icon and text colors programmatically
        val colorSelected = ContextCompat.getColor(this, R.color.ocean_blue) // Replace with your selected color
        val colorUnselected = ContextCompat.getColor(this, R.color.real_grey) // Replace with your unselected color
        lifecycleScope.launch {
            val token = Utils.getDeviceToken() // Now this is a suspend call
            viewModel.updateDeviceToken(Utils.getCurrentUserId(), token)
        }

        // Create a ColorStateList for the bottom navigation items
        val colorStateList = ColorStateList(
            arrayOf(
                intArrayOf(android.R.attr.state_checked), // Selected state
                intArrayOf(-android.R.attr.state_checked) // Unselected state
            ),
            intArrayOf(colorSelected, colorUnselected) // Colors corresponding to the states
        )

        // Apply the ColorStateList to the bottom navigation view
        navView.itemIconTintList = colorStateList
        navView.itemTextColor = colorStateList

        // ATTENTION: This was auto-generated to handle app links
    }


    fun hideBottomNavigationView() {
        binding.navView.visibility = View.GONE
    }

    fun showBottomNavigationView() {
        binding.navView.visibility = View.VISIBLE
    }
    private fun isUserAuthenticated(): Boolean {
        // Implement your authentication check here
        // For example, checking SharedPreferences
        val sharedPreferences = getSharedPreferences("appPrefs", MODE_PRIVATE)
        return sharedPreferences.getBoolean("isLoggedIn", false) // Assuming you store a boolean for login state
    }
    private fun setStatusBarColor(){
        window?.apply {
            val statusBarColors = ContextCompat.getColor(this@MainActivity, R.color.purple_700)
            statusBarColor = statusBarColors
            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M){
                decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
        }

    }
    private fun userInfo(): Boolean {
        // Check login status in SharedPreferences
        val sharedPreferences = getSharedPreferences("appPrefs", MODE_PRIVATE)
        return sharedPreferences.getBoolean("info", false)
    }
    public fun setupBackPressCallback() {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val navController = findNavController(R.id.activity_main)
                if (navController.currentDestination?.id == R.id.notesFragment || navController.currentDestination?.id == R.id.noteStatusFragment || navController.currentDestination?.id == R.id.secondMenuFragment || navController.currentDestination?.id == R.id.realUploadFragment) {
                    showBottomNavigationView()
                    navController.popBackStack() // Navigate back
                } else {
                    isEnabled = false // Disable this callback
                    onBackPressedDispatcher.onBackPressed() // Call default back press behavior
                }
            }
        }
        onBackPressedDispatcher.addCallback(this, callback)
    }
}