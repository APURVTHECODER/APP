package com.studymint.coins

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.studymint.R
import com.studymint.Utils
import com.studymint.databinding.FragmentCoinsBinding
import com.studymint.databinding.PopupInfoBinding
import com.studymint.notification.Notification
import com.studymint.notification.NotificationApi
import com.studymint.notification.NotificationData
import com.studymint.viewmodels.RedeemViewModel
import com.studymint.views.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CoinsFragment : Fragment() {
    private lateinit var binding: FragmentCoinsBinding
    private lateinit var viewModel: RedeemViewModel
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentCoinsBinding.inflate(layoutInflater)
        viewModel = ViewModelProvider(this).get(RedeemViewModel::class.java)
        // Retrieve arguments with nullable types

        val coin = arguments?.getDouble("earnings") ?: 0.0 // Default to 0.0 if null
        val upi = ""
        val trans = arguments?.getString("transaction")
        val id = arguments?.getString("user_uid")
        val verification = arguments?.getString("verification")
        val name = arguments?.getString("user_name")
        val number = arguments?.getString("user_mobile_number")
        val email = arguments?.getString("user_email")
        val redeemText = arguments?.getString("eligibility")
        val token = arguments?.getString("token")
        // Set text views with null safety
        binding.eligibility.text = redeemText ?: "Not Available"
        binding.transac.text = trans ?: "Not Available"
        binding.earn.text = coin.toString()
        setupEligibleIcon()
        setupTransactionIcon()
//        upiInfoIcon()
        redeemInfo()
        // Set up the redeem button with null checks
        setupRedeemClick(
            coin, upi, id, name, number, Utils.getEmailId(), redeemText, verification, trans
        )
        (activity as? MainActivity)?.hideAd()
        // Handle upi text
//        binding.upi.text = if (upi.isNullOrEmpty()) "Not Available" else upi
        onBackButton()
        setupnetEarnInfo()
        if (coin > 500) {
            sendNotification(token!!, "Hurray", "Now redeem coins to get your hard earned money!!")
        }
        setStatusBarColor()
        return binding.root


    }

    private fun setStatusBarColor() {
        activity?.window?.apply {
            // Set status bar color directly
            val color = ContextCompat.getColor(requireContext(), R.color.greenblue)
            this.statusBarColor = color // Directly assign the color to the status bar

            // If the Android version is M or higher, change the status bar icons to light color
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
        }
    }

    private fun setupnetEarnInfo() {
        binding.imageView.setOnClickListener { view ->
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
            popupBinding.popupText.text = "Your net earnings."

            // Close the PopupWindow if clicked inside
            popupBinding.root.setOnClickListener {
                popupWindow.dismiss() // Dismiss the popup when clicked inside
            }
        }
    }

    private fun sendNotification(rectoken: String, send: String, mess: String) {
        lifecycleScope.launch(Dispatchers.IO) { // Switch to IO dispatcher for network operation
            val notification = Notification(
                message = NotificationData(
                    token = rectoken, hashMapOf("title" to "$send", "body" to "$mess")
                )
            )

            try {
                val response = NotificationApi.create().sendNotification(notification)
                    .execute() // Synchronous call
                if (response.isSuccessful) {
                    Log.d("Notification", "Sent successfully!")
                } else {
                    Log.e(
                        "Notification",
                        "Failed to send notification: ${response.errorBody()?.string()}"
                    )
                }
            } catch (e: Exception) {
                Log.e("Notification", "Error sending notification: ${e.message}")
            }
        }
    }

    private fun redeemInfo() {
        binding.info.setOnClickListener {
            // Show an AlertDialog when the 'eligible' icon is clicked
            AlertDialog.Builder(requireContext()).setTitle("Important Information")
                .setMessage("Clicking this field will initiate a request if all requirements meet")
                .setCancelable(true) // Allow the dialog to be dismissed when clicking outside
                .show()
        }

    }

//    private fun upiInfoIcon() {
//        binding.upiId.setOnClickListener {
//            // Show an AlertDialog when the 'eligible' icon is clicked
//            AlertDialog.Builder(requireContext()).setTitle("UPI-ID Information")
//                .setMessage("This field shows your current UPI-ID that will be submitted for this request and cannot be changed further")
//                .setCancelable(true) // Allow the dialog to be dismissed when clicking outside
//                .show()
//        }
//    }

    private fun setupTransactionIcon() {
        binding.transaction.setOnClickListener {
            // Show an AlertDialog when the 'eligible' icon is clicked
            AlertDialog.Builder(requireContext()).setTitle("Transaction Information")
                .setMessage("This field shows your transaction status if any transaction is ongoing it will show PENDING TRANSACTION and if no transaction is taking place or the previous one is completed it will show NO TRANSACTION")
                .setCancelable(true) // Allow the dialog to be dismissed when clicking outside
                .show()
        }
    }

    private fun setupEligibleIcon() {
        binding.eligible.setOnClickListener {
            // Show an AlertDialog when the 'eligible' icon is clicked
            AlertDialog.Builder(requireContext()).setTitle("Eligibility Information")
                .setMessage("This field shows your eligibility to redeem coins.")
                .setCancelable(true) // Allow the dialog to be dismissed when clicking outside
                .show()
        }
    }


    private fun onBackButton() {
        binding.OTPFragment.setNavigationOnClickListener {
            findNavController().navigate(R.id.action_coinsFragment_to_navigation_notifications)
            (activity as? MainActivity)?.showBottomNavigationView()
        }
    }

    private fun setupRedeemClick(
        coin: Double?,
        upi: String?,
        id: String?,
        name: String?,
        number: String?,
        email: String?,
        eligibility: String?,
        verification: String?,
        trans: String?,
    ) {
        // Ensure `coin` is not null before proceeding
        if (coin != null) {
            if (eligibility == "ELIGIBLE" && verification == "VERIFIED" && trans == "NO TRANSACTION") {
                if ((coin * 0.20) > 100) {
                    binding.redeem.setOnClickListener {
                        // Create an EditText for the UPI ID input
                        val editText = EditText(requireContext()).apply {
                            hint = "Enter your UPI ID"
                            setPadding(40, 40, 40, 40)  // Apply padding to the EditText
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            )
                        }

                        // Create a LinearLayout to contain the EditText and add padding
                        val linearLayout = LinearLayout(requireContext()).apply {
                            orientation = LinearLayout.VERTICAL
                            setPadding(40, 40, 40, 40)
                            addView(editText)
                        }

                        // Show the MaterialAlertDialog to confirm redeem and enter UPI ID
                        val dialog = MaterialAlertDialogBuilder(requireContext())
                            .setTitle("Confirm Redeem")
                            .setMessage("Are you sure you want to redeem your coins? You won't be able to change any information afterward.")
                            .setView(linearLayout) // Set the custom LinearLayout as the dialog's view
                            .setPositiveButton("Submit") { dialog, _ ->
                                // Validate UPI ID input
                                val upi = editText.text.toString()
                                if (upi.isNotEmpty()) {
                                    val amount = coin * 0.20
                                    if (id != null && name != null && number != null && email != null) {
                                        // Call ViewModel to save redeem request with UPI
                                        viewModel.saveRedeemRequest(
                                            id,
                                            name,
                                            amount,
                                            Utils.getCurrentDate(),
                                            "PENDING",
                                            number,
                                            email,
                                            upi
                                        )
                                        viewModel.updateTransactionStatus(id)

                                        // Show success dialog after redeem request is saved
                                        AlertDialog.Builder(requireContext())
                                            .setTitle("Redeem Request Successful")
                                            .setMessage("Note: The current UPI-ID will be considered as final and no further changes will be accepted for this request. Please wait until the transaction is processed and avoid raising multiple requests as it can delay the process.")
                                            .setPositiveButton("OK") { dialog, _ ->
                                                dialog.dismiss()
                                            }.setCancelable(false).show()
                                    } else {
                                        // Handle case where details are missing
                                        Toast.makeText(
                                            requireContext(),
                                            "Details Missing",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    dialog.dismiss() // Close the dialog after redeem request is processed
                                } else {
                                    Toast.makeText(
                                        requireContext(),
                                        "Please enter a valid UPI ID",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                            .setNegativeButton("Later") { dialog, _ ->
                                dialog.dismiss() // Dismiss the dialog if "No" is clicked
                            }
                            .setCancelable(false) // Prevent closing the dialog outside of button clicks
                            .show()
                        val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                        val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

                        positiveButton.setTextColor(
                            ContextCompat.getColor(
                                requireContext(),
                                R.color.teal
                            )
                        ) // Replace withyour desired color
                        negativeButton.setTextColor(
                            ContextCompat.getColor(
                                requireContext(),
                                R.color.red
                            )
                        )
                    }
                } else {
                    binding.redeem.setOnClickListener {
                        // Show a toast message if the balance is insufficient
                        Toast.makeText(
                            requireContext(), "Insufficient balance to redeem", Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } else if (trans == "PENDING TRANSACTION") {
                binding.redeem.setOnClickListener {
                    Toast.makeText(
                        requireContext(),
                        "Previous Transaction is still pending kindly wait before proceeding for next transaction.",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } else if (eligibility != "ELIGIBLE") {
                binding.redeem.setOnClickListener {
                    Toast.makeText(
                        requireContext(),
                        "You will be eligible once you earn more than 500 coins",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else {
                binding.redeem.setOnClickListener {
                    // Show a toast message if required fields are null
                    Toast.makeText(
                        requireContext(),
                        "Complete your Profile Verification",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }


    override fun onResume() {
        super.onResume()
        // Ensure BottomNavigationView is hidden when fragment is visible
        (activity as? MainActivity)?.hideBottomNavigationView()
    }

    override fun onStart() {
        super.onStart()
        // Set up the back press callback when fragment is visible
        (activity as? MainActivity)?.setupBackPressCallback()
    }
}
