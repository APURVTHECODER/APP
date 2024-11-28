package com.studymint.views

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.net.ConnectivityManager
import android.net.NetworkInfo
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize.BANNER
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.studymint.R
import com.studymint.Utils
import com.studymint.databinding.ActivityMainBinding
import com.studymint.gmail.GmailFragment
import com.studymint.viewmodels.FirstTimeInfoViewModel
import com.studymint.views.onetimeinfo.FirstTimeActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {
    //    , LoadAd
    private lateinit var binding: ActivityMainBinding
    private val MIN_ACCEPTABLE_SPEED_KBPS = 100 // 100 kbps (can be adjusted)

    //    private var mInterstitialAd: InterstitialAd? = null
    private val viewModel: FirstTimeInfoViewModel by viewModels()
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()

    private val handler = Handler(Looper.getMainLooper())
    private val checkInterval: Long = 5000 // Check every 5 seconds


    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                // Permission granted, you can handle any post-permission logic here
            } else {
                // Permission denied, handle accordingly
                Utils.showToast(this, "Notification permission denied.")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        // Check for internet connection on app launch
        lifecycleScope.launch {
            checkInternetSpeed()
        }
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        if (!isInternetAvailable()) {
            showNoInternetDialog()  // Show dialog if no internet
        }
        setContentView(binding.root)
        val adView = AdView(this)
        adView.adUnitId = "ca-app-pub-5109313279104968/2102231416" +
                "" // Corrected the ad unit ID
        adView.setAdSize(BANNER) // Ensure to import AdSize

        // Replace ad container with new ad view.
        binding.adcontainer.removeAllViews()
        binding.adcontainer.addView(adView)

        val backgroundScope = CoroutineScope(Dispatchers.IO)
        backgroundScope.launch {
            // Initialize the Google Mobile Ads SDK on a background thread.
            MobileAds.initialize(this@MainActivity) {}
        }

        val adRequest = AdRequest.Builder().build()
        adView.loadAd(adRequest)
        if (!isUserAuthenticated()) {
            // Redirect to LoginActivity if not authenticated
            startActivity(Intent(this, GmailFragment::class.java))
            finish() // Call finish to prevent going back to this activity
            return // Exit this method
        }
        if (!userInfo()) {
            startActivity(Intent(this, FirstTimeActivity::class.java))
            finish() // Call finish to prevent going back to this activity
            return
        }


//        setStatusBarColor()
        val navView: BottomNavigationView = binding.navView
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.activity_main) as NavHostFragment
        val navController = navHostFragment.navController

        // Set up the bottom navigation view with the nav controller
        navView.setupWithNavController(navController)

        // Set the item icon and text colors programmatically
        val colorSelected =
            ContextCompat.getColor(this, R.color.ocean_blue) // Replace with your selected color
        val colorUnselected =
            ContextCompat.getColor(this, R.color.real_grey) // Replace with your unselected color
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
//        Handler(Looper.getMainLooper()).postDelayed({
//            loadAd() // Load ad after 5 seconds
//        }, 5000)
        // ATTENTION: This was auto-generated to handle app links
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                )
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)

        val bottomNavigationView = binding.navView
        val states = arrayOf(
            intArrayOf(android.R.attr.state_checked),
            intArrayOf(-android.R.attr.state_checked)
        ) // As defined before
        val colors = intArrayOf(
            ContextCompat.getColor(this, R.color.dark_blue),
            ContextCompat.getColor(this, R.color.black)
        )// As defined before
        val colorStateList = ColorStateList(states, colors)
        bottomNavigationView.itemIconTintList = colorStateList
        bottomNavigationView.itemTextColor = colorStateList
    }

    private suspend fun checkInternetSpeed() {
        // Network operation should run on a background thread
        withContext(Dispatchers.IO) {
            val cm =
                applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val nc = cm.getNetworkCapabilities(cm.activeNetwork)

            // Check if network capabilities are available
            if (nc != null) {
                val downSpeed = nc.linkDownstreamBandwidthKbps / 1000 // Downspeed in Mbps
                val upSpeed = nc.linkUpstreamBandwidthKbps / 1000     // Upspeed in Mbps

                // Show the result in a Toast on the main thread
                runOnUiThread {


                    // If speed is low, show an alert dialog
                    if (downSpeed < 5) {
                        showLowSpeedDialog()
                    }
                }
            }
        }
    }

    fun showNoInternetDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("No Internet")
            .setMessage("You are not connected to the internet. The app will close.")
            .setCancelable(false)
            .setPositiveButton("OK") { dialog, id ->
                // Close the app when user clicks "OK"
                finish()  // Close the app
            }
        val alert = builder.create()
        alert.show()
    }

    fun isInternetAvailable(): Boolean {
        val connectivityManager =
            getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetwork: NetworkInfo? = connectivityManager.activeNetworkInfo
        return activeNetwork?.isConnected == true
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
        return sharedPreferences.getBoolean(
            "isLoggedIn",
            false
        ) // Assuming you store a boolean for login state
    }


    private fun userInfo(): Boolean {
        // Check login status in SharedPreferences
        val sharedPreferences = getSharedPreferences("appPrefs", MODE_PRIVATE)
        return sharedPreferences.getBoolean("info", false)
    }

    private suspend fun checkSpeedOnBackgroundThread(): Boolean {
        val url =
            "https://www.google.com/images/branding/googlelogo/1x/googlelogo_light_color_92x30dp.png" // Small image URL
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 5000 // 5 seconds timeout
        connection.readTimeout = 5000
        connection.requestMethod = "HEAD"

        val startTime = System.currentTimeMillis()
        val responseCode = connection.responseCode
        val endTime = System.currentTimeMillis()

        if (responseCode == HttpURLConnection.HTTP_OK) {
            val downloadTime = endTime - startTime // Time taken in milliseconds
            val downloadSpeedKbps = (1024 * 8) / downloadTime // Speed in kbps

            return downloadSpeedKbps >= MIN_ACCEPTABLE_SPEED_KBPS // Return whether the speed is sufficient
        } else {
            return false // Return false if we couldn't get a valid response
        }
    }

    private fun showLowSpeedDialog() {
        Utils.showToast(this, "Low internet connectivity")
    }

    public fun setupBackPressCallback() {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {

                val navController = findNavController(R.id.activity_main)
                if (navController.currentDestination?.id == R.id.notesFragment || navController.currentDestination?.id == R.id.noteStatusFragment || navController.currentDestination?.id == R.id.secondMenuFragment || navController.currentDestination?.id == R.id.realUploadFragment || navController.currentDestination?.id == R.id.coinsFragment || navController.currentDestination?.id == R.id.bugFragment) {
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

    fun setAdVisibility(isVisible: Boolean) {
        binding.adcontainer.visibility = if (isVisible) View.VISIBLE else View.GONE
    }

    fun hideAd() {
        binding.adcontainer.visibility = View.GONE
    }

    fun showAd() {
        binding.adcontainer.visibility = View.VISIBLE
    }

    fun setAdPosition(horizontalBias: Float, verticalBias: Float) {
        val layoutParams = binding.adcontainer.layoutParams as ConstraintLayout.LayoutParams

        // Set horizontal and vertical bias
        layoutParams.horizontalBias = horizontalBias // between 0 (left) and 1 (right)
        layoutParams.verticalBias = verticalBias; // between 0 (top) and 1 (bottom)

        binding.adcontainer.layoutParams = layoutParams
    }

    private val checkInternetRunnable = object : Runnable {
        override fun run() {
            if (!isInternetAvailable()) {
                showNoInternetDialog() // Show dialog if no internet
            } else {
                handler.postDelayed(this, checkInterval) // Recheck after 5 seconds
            }
        }
    }

    override fun onResume() {
        super.onResume()
        handler.post(checkInternetRunnable) // Start checking internet when the activity is in the foreground
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(checkInternetRunnable) // Stop checking when the activity is paused
    }

}