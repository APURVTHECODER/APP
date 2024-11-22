package com.example.salostop.coins

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.salostop.R
import com.example.salostop.Utils
import com.example.salostop.databinding.FragmentCoinsBinding
import com.example.salostop.databinding.PopupInfoBinding
import com.example.salostop.notification.Notification
import com.example.salostop.notification.NotificationApi
import com.example.salostop.notification.NotificationData
import com.example.salostop.viewmodels.RedeemViewModel
import com.example.salostop.views.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CoinsFragment : Fragment() {
    private lateinit var binding: FragmentCoinsBinding
    private lateinit var viewModel: RedeemViewModel
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentCoinsBinding.inflate(layoutInflater)
        viewModel = ViewModelProvider(this).get(RedeemViewModel::class.java)
        // Retrieve arguments with nullable types

        val coin = arguments?.getDouble("earnings") ?: 0.0 // Default to 0.0 if null
        val upi = arguments?.getString("upi")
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
        upiInfoIcon()
        redeemInfo()
        // Set up the redeem button with null checks
        setupRedeemClick(coin, upi, id, name, number, Utils.getEmailId(),redeemText,verification,trans)
        (activity as? MainActivity)?.hideAd()
        // Handle upi text
        binding.upi.text = if (upi.isNullOrEmpty()) "Not Available" else upi
        onBackButton()
        setupnetEarnInfo()
        if(coin>500){
            sendNotification(token!!,"Hurray","Now redeem coins to get your hard earned money!!")
        }
        return binding.root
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
            popupBinding.popupText.text = "This field displays your net earnings."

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
    private fun redeemInfo() {
        binding.info.setOnClickListener {
            // Show an AlertDialog when the 'eligible' icon is clicked
            AlertDialog.Builder(requireContext())
                .setTitle("Important Information")
                .setMessage("Clicking this field will initiate a request if all requirements meet")
                .setPositiveButton("OK") { dialog, _ ->
                    dialog.dismiss()
                }
                .setCancelable(true) // Allow the dialog to be dismissed when clicking outside
                .show()
        }
    }

    private fun upiInfoIcon() {
        binding.upiId.setOnClickListener {
            // Show an AlertDialog when the 'eligible' icon is clicked
            AlertDialog.Builder(requireContext())
                .setTitle("UPI-ID Information")
                .setMessage("This field shows your current UPI-ID that will be submitted for this request and cannot be changed further")
                .setPositiveButton("OK") { dialog, _ ->
                    dialog.dismiss()
                }
                .setCancelable(true) // Allow the dialog to be dismissed when clicking outside
                .show()
        }
    }

    private fun setupTransactionIcon() {
        binding.transaction.setOnClickListener {
            // Show an AlertDialog when the 'eligible' icon is clicked
            AlertDialog.Builder(requireContext())
                .setTitle("Transaction Information")
                .setMessage("This field shows your transaction status if any transaction is ongoing it will show PENDING TRANSACTION and if no transaction is taking place or the previous one is completed it will show NO TRANSACTION")
                .setPositiveButton("OK") { dialog, _ ->
                    dialog.dismiss()
                }
                .setCancelable(true) // Allow the dialog to be dismissed when clicking outside
                .show()
        }
    }

    private fun setupEligibleIcon() {
        binding.eligible.setOnClickListener {
            // Show an AlertDialog when the 'eligible' icon is clicked
            AlertDialog.Builder(requireContext())
                .setTitle("Eligibility Information")
                .setMessage("This field shows your eligibility to redeem coins.")
                .setPositiveButton("OK") { dialog, _ ->
                    dialog.dismiss()
                }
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
        trans:String?,
    ) {
        // Ensure `coin` is not null and `upi` is not null before proceeding
        if (upi != null) {
            if (coin != null && upi.isNotEmpty() && eligibility=="ELIGIBLE" && verification=="VERIFIED") {
                if ((coin * 0.20) > 100) {
                    binding.redeem.setOnClickListener {
                        // Calculate redeem amount and call ViewModel to save request
                        val amount = coin * 0.20
                        if (id != null && name != null && number != null && email != null) {
                            viewModel.saveRedeemRequest(id, name, amount, Utils.getCurrentDate(), "PENDING", number, email,upi)
                            viewModel.updateTransactionStatus(id)
                            // Show a success dialog
                            AlertDialog.Builder(requireContext())
                                .setTitle("Redeem Request Successful")
                                .setMessage("Note: The current UPI-ID will be considered as final and no further changes will be accepted for this request, you can wait until the transaction is processed and avoid raising multiple request as it can delay the process!!")
                                .setPositiveButton("OK") { dialog, _ ->
                                    dialog.dismiss()
                                }
                                .setCancelable(false)
                                .show()
                        } else {
                            // Handle the case where required data is missing
                            Toast.makeText(requireContext(), "Details Missing" , Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    binding.redeem.setOnClickListener {
                        // Show a toast message if the balance is insufficient
                        Toast.makeText(requireContext(), "Insufficient balance to redeem", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            else if(trans=="PENDING TRANSACTION")
            {
                binding.redeem.setOnClickListener {
                    Toast.makeText(
                        requireContext(),
                        "Already a transaction in process please wait",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            }
            else {
                binding.redeem.setOnClickListener {
                    // Show a toast message if required fields are null
                    Toast.makeText(requireContext(), "Make sure to give UPI-id , profile is verified & eligible", Toast.LENGTH_SHORT).show()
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
