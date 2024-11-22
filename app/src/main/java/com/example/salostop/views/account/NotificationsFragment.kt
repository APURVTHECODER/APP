package com.example.salostop.views.account


import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.example.salostop.R
import com.example.salostop.Utils
import com.example.salostop.databinding.FragmentNotificationsBinding
import com.example.salostop.databinding.PopupInfoBinding
import com.example.salostop.gmail.GmailActivity
import com.example.salostop.gmail.GmailFragment
import com.example.salostop.models.User
import com.example.salostop.notification.Notification
import com.example.salostop.notification.NotificationApi
import com.example.salostop.notification.NotificationData
import com.example.salostop.viewmodels.AuthViewModel
import com.example.salostop.viewmodels.NotificationsViewModel
import com.example.salostop.views.MainActivity
import com.example.salostop.views.login.LoginActivity
import com.example.salostop.views.onetimeinfo.FirstTimeActivity
import com.example.salostop.views.onetimeinfo.FirstTimeActivityEdit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificationsFragment : Fragment() {

    private lateinit var binding: FragmentNotificationsBinding
    private lateinit var viewModel: NotificationsViewModel
    private lateinit var token: String// Store selected image URI
    private val viewModelAuth: AuthViewModel by viewModels()
    private lateinit var dummy: User
    private val selectedImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val userUid = Utils.getCurrentUserId() // Replace with actual user UID
            showProgressBar()
            // Removed the checks for name and bio since they're no longer required
            viewModel.uploadFileToStorage(it, userUid) // Only pass the URI and user UID
            val intent = Intent(requireContext(), MainActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentNotificationsBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(this).get(NotificationsViewModel::class.java)
        lifecycleScope.launch {
            token=Utils.getDeviceToken()
        }
        val userUid = Utils.getCurrentUserId() // Replace with actual user UID
        showProgressBar()

        (activity as? MainActivity)?.hideAd()
        viewModel.fetchUserProfile(userUid)
        observeUserProfile()
        setupLogoutButton() // Set up the logout button
        onMyUploadsClick()
        setupRedeemCoin()
        setupVerifyInfo()
        editInfo()
        setupUploadInfo()
        setupDownloadInfo()
        setupCoinInfo()
//        setUpSupport()
        reportBug()
        return binding.root
    }

    private fun setupVerifyInfo() {
        binding.imageView.setOnClickListener { view ->
            // Inflate the layout for the PopupWindow using view binding
            val popupBinding = PopupInfoBinding.inflate(LayoutInflater.from(requireContext()))

            // Create the PopupWindow
            val popupWindow = PopupWindow(
                popupBinding.root, // Use the root view of the inflated layout
                resources.getDimensionPixelSize(R.dimen.popup_width), // Width
                LinearLayout.LayoutParams.WRAP_CONTENT, // Height
                true // Make the window dismissable when tapped outside
            )

            // Set a transparent background for the popup
            popupWindow.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            popupWindow.isOutsideTouchable = true
            popupWindow.isFocusable = true

            // Show the PopupWindow near the "i" button
            popupWindow.showAsDropDown(view, 0, 0)

            // Set the content inside the Popup (text or other data)
            popupBinding.popupText.text = "Profile verification status."

            // Close the PopupWindow if clicked inside
            popupBinding.root.setOnClickListener {
                popupWindow.dismiss() // Dismiss the popup when clicked inside
            }
        }
    }

    private fun setupUploadInfo() {
        binding.info3.setOnClickListener { view ->
            // Inflate the layout for the PopupWindow using view binding
            val popupBinding = PopupInfoBinding.inflate(LayoutInflater.from(requireContext()))

            // Create the PopupWindow
            val popupWindow = PopupWindow(
                popupBinding.root, // Use the root view of the inflated layout
                resources.getDimensionPixelSize(R.dimen.popup_width), // Width
                LinearLayout.LayoutParams.WRAP_CONTENT, // Height
                // Height
                true // Make the window dismissable when tapped outside
            )

            // Set a transparent background for the popup
            popupWindow.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            popupWindow.isOutsideTouchable = true
            popupWindow.isFocusable = true

            // Show the PopupWindow near the "i" button
            popupWindow.showAsDropDown(view, 0, 0)

            // Set the content inside the Popup (text or other data)
            popupBinding.popupText.text = "Your uploads."

            // Close the PopupWindow if clicked inside
            popupBinding.root.setOnClickListener {
                popupWindow.dismiss() // Dismiss the popup when clicked inside
            }
        }
    }

    private fun setupDownloadInfo() {
        binding.info.setOnClickListener { view ->
            // Inflate the layout for the PopupWindow using view binding
            val popupBinding = PopupInfoBinding.inflate(LayoutInflater.from(requireContext()))

            // Create the PopupWindow
            val popupWindow = PopupWindow(
                popupBinding.root, // Use the root view of the inflated layout
                resources.getDimensionPixelSize(R.dimen.popup_width), // Width
                LinearLayout.LayoutParams.WRAP_CONTENT, // Height
                true // Make the window dismissable when tapped outside
            )

            // Set a transparent background for the popup
            popupWindow.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            popupWindow.isOutsideTouchable = true
            popupWindow.isFocusable = true

            // Show the PopupWindow near the "i" button
            popupWindow.showAsDropDown(view, 0, 0)

            // Set the content inside the Popup (text or other data)
            popupBinding.popupText.text = "Your files downloaded by other users."

            // Close the PopupWindow if clicked inside
            popupBinding.root.setOnClickListener {
                popupWindow.dismiss() // Dismiss the popup when clicked inside
            }
        }
    }

    private fun setupCoinInfo() {
        binding.info2.setOnClickListener { view ->
            // Inflate the layout for the PopupWindow using view binding
            val popupBinding = PopupInfoBinding.inflate(LayoutInflater.from(requireContext()))

            // Create the PopupWindow
            val popupWindow = PopupWindow(
                popupBinding.root, // Use the root view of the inflated layout
                resources.getDimensionPixelSize(R.dimen.popup_width), // Width
                LinearLayout.LayoutParams.WRAP_CONTENT, // Height
                // Height
                true // Make the window dismissable when tapped outside
            )

            // Set a transparent background for the popup
            popupWindow.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            popupWindow.isOutsideTouchable = true
            popupWindow.isFocusable = true

            // Show the PopupWindow near the "i" button
            popupWindow.showAsDropDown(view, 0, 0)

            // Set the content inside the Popup (text or other data)
            popupBinding.popupText.text = "Lifetime earnings."

            // Close the PopupWindow if clicked inside
            popupBinding.root.setOnClickListener {
                popupWindow.dismiss() // Dismiss the popup when clicked inside
            }
        }
    }
//    private fun setUpSupport() {
//        binding.support.setOnClickListener {
//            // Show an AlertDialog with a blank line between two lines of text
//            AlertDialog.Builder(requireContext())
//                .setTitle("Support Information")
//                .setMessage("Mail to connect.cxo@gmail.com for any further queries\n\nPlease feel free to reach out!")  // Adding \n\n for a blank line
//                .setCancelable(true) // Allow the dialog to be dismissed when clicking outside
//                .show()
//        }
//
//    }

    private fun reportBug() {
        binding.bug.setOnClickListener {
            val bundle = Bundle().apply {
                putString("name", dummy.name) // Replace "key_name" with your key and "YourStringValue" with the string you want to pass
            }
            findNavController().navigate(R.id.action_navigation_notifications_to_bugFragment,bundle)
        }
    }

    private fun setupRedeemCoin() {
        binding.coins.setOnClickListener {
            val bundle = Bundle().apply {
                putString("upi",dummy.upi)
                putDouble("earnings",dummy.earnings-dummy.paidEarnings)
                putString("transaction", dummy.transaction)
                putString("user_uid", dummy.uid)
                putString("user_name", dummy.name)
                putString("user_email", dummy.emailId)
                putString("user_mobile_number", dummy.mobileNumber)
                putString("verification", dummy.verificationStatus)
                putString("eligibility", dummy.eligibility) // Replace "key_name" with your key and "YourStringValue" with the string you want to pass
                putString("token", token)
            }
            findNavController().navigate(R.id.action_navigation_notifications_to_coinsFragment,bundle)
        }
    }
    private fun sendNotification(rectoken: String, send: String, mess: String) {
        lifecycleScope.launch(Dispatchers.IO) { // Switch to IO dispatcher for network operation
            val notification = Notification(
                message = NotificationData(
                    token = rectoken,
                    hashMapOf("title" to "$send", "body" to "$mess")
                )
            )

            try {
                val response = NotificationApi.create().sendNotification(notification).execute() // Synchronous call
                if (response.isSuccessful) {
                    Log.d("Notification", "Sent successfully!")
                } else {
                    Log.e("Notification", "Failed to send notification: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("Notification", "Error sending notification: ${e.message}")
            }
        }
    }
    private fun editInfo() {
        binding.editProfile.setOnClickListener {
            val intent = Intent(requireActivity(), FirstTimeActivityEdit::class.java) // Replace EditInfoActivity with your target activity
            val bundle = Bundle().apply {
                putString("user_uid", dummy.uid)
                putString("user_name", dummy.name)
                putString("user_bio", dummy.bio)
                putString("user_about", dummy.about)
                putString("user_mobile_number", dummy.mobileNumber)
                putString("user_linkedin", dummy.linkedin)
                putString("user_domain", dummy.domain)
                putString("user_uri", dummy.profileImage)
                putString("user_email", dummy.emailId)
                putString("upi", dummy.upi)


            }
            intent.putExtras(bundle)
            startActivity(intent)
        }
    }




    private fun setupLogoutButton() {
        binding.logout.setOnClickListener {
            // Create an AlertDialog to confirm logout
            AlertDialog.Builder(requireContext())
                .setTitle("Confirm Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes") { dialog, _ ->
                    // If user clicks "Yes", call logout function from AuthViewModel
                    viewModelAuth.logout(requireContext())
                    navigateToLogin() // Navigate back to login screen
                    dialog.dismiss() // Dismiss the dialog
                }
                .setNegativeButton("No") { dialog, _ ->
                    // If user clicks "No", just dismiss the dialog
                    dialog.dismiss()
                }
                .show() // Display the dialog
        }
    }

    private fun navigateToLogin() {
        // Start the LoginActivity
        val intent = Intent(requireActivity(), GmailActivity::class.java)
        startActivity(intent)
        requireActivity().finish() // Optionally finish the current activity
    }
    private fun observeUserProfile() {
        viewModel.getTotalDownloadCount(Utils.getCurrentUserId()).observe(viewLifecycleOwner, Observer { totalDownloadCount ->
            // Update the TextView with the total download count
            fun formatNumber(number: Int): String {
                return if (number >= 1000) {
                    // Format the number to keep only the first digit and add "K"
                    val formattedNumber = (number / 100).toFloat() / 10 // Keeps only one digit after the decimal
                    "${formattedNumber}K"
                } else {
                    number.toString() // Return the number as is if it's less than 1000
                }
            }
//            binding.download.text =formatNumber(totalDownloadCount)
        })

        viewModel.userProfile.observe(viewLifecycleOwner) { userProfile ->
            userProfile?.let {
                dummy=userProfile
                binding.name.text = it.name
//                binding.bio.text = it.bio
                binding.num.text=it.mobileNumber
                // Function to format the number as "K" if greater than 1000
                fun formatNumber(number: Int): String {
                    return if (number >= 1000) {
                        // Format the number to keep only the first digit and add "K"
                        val formattedNumber = (number / 100).toFloat() / 10 // Keeps only one digit after the decimal
                        "${formattedNumber}K"
                    } else {
                        number.toString() // Return the number as is if it's less than 1000
                    }
                }

                // Function to format Double earnings with similar "K" logic
                fun formatEarnings(earnings: Double): String {
                    return if (earnings >= 1000) {
                        // Round to the nearest one decimal place and format it with "K"
                        val formattedEarnings = (earnings / 1000).toFloat() // Convert to 'K' scale (dividing by 1000)
                        String.format("%.1fK", formattedEarnings) // Format to 1 decimal place
                    } else {
                        earnings.toString() // Return the earnings as is if less than 1000
                    }
                }

                binding.download.text =formatNumber(it.totalDownloadCount)
// Set the formatted text for each view
                binding.upload.text = formatNumber(it.numofuploadedFiles)
                    binding.earning.text = formatEarnings(it.earnings)
                 // Use formatEarnings for Double
//
//                binding.link.text=it.linkedin
                val verificationStatus = it.verificationStatus
                val textView: TextView = binding.verification

                when (verificationStatus) {
                    "VERIFIED" -> textView.setTextColor(Color.parseColor("#46923c")) // Green color
                    "NOT VERIFIED" ->  textView.setTextColor(Color.parseColor("#D21404"))
                    else -> textView.setTextColor(Color.BLACK) // Default color for unexpected values
                }

                textView.text = verificationStatus
                Glide.with(this)
                    .load(it.profileImage)
                    .apply(RequestOptions().circleCrop()) // Use circleCrop without override
                    .into(binding.btnImage)
                    hideProgressBar()

            }
        }
    }
    private fun showProgressBar() {
        binding.progressBar.visibility = View.VISIBLE
    }

    private fun hideProgressBar() {
        binding.progressBar.visibility = View.GONE
    }


    private fun onMyUploadsClick() {
        binding.uploadButton.setOnClickListener {
            val bundle = Bundle().apply {
                putString("verification", dummy.verificationStatus)
            }
            findNavController().navigate(R.id.action_navigation_notifications_to_noteStatusFragment,bundle)
        }
    }
}
