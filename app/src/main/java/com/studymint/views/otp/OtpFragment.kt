package com.example.salostop.views.otp

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.studymint.R
import com.studymint.Utils
import com.studymint.databinding.FragmentOtpBinding
import com.studymint.models.User
import com.studymint.viewmodels.AuthViewModel
import com.studymint.views.MainActivity
import com.studymint.views.onetimeinfo.FirstTimeActivity
import kotlinx.coroutines.launch


class OtpFragment : Fragment() {
    private val viewModel: AuthViewModel by viewModels()
    private lateinit var binding: FragmentOtpBinding
    private lateinit var userNumber: String
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentOtpBinding.inflate(layoutInflater)
        getUserNumber()
        customizeOtp()
        onBackBtnClick()
        onLoginClick()
        sendOtp()
        return binding.root
    }

    private fun onLoginClick() {
        binding.btnLogin.setOnClickListener {
            Utils.showDialog(requireContext(), "Signing you...")
            val editTexts = arrayOf(
                binding.etOtp1,
                binding.etOtp2,
                binding.etOtp3,
                binding.etOtp4,
                binding.etOtp5,
                binding.etOtp6
            )
            val otp = editTexts.joinToString("") {
                it.text.toString()
            }
            if (otp.length < editTexts.size) {
                Utils.hideDialog()
                Utils.showToast(requireContext(), "Please enter right otp")
            } else {
                editTexts.forEach { it.text?.clear(); it.clearFocus() }
                verifyOtp(otp)
            }
        }
    }

    private fun verifyOtp(otp: String) {
        val user = User(
            uid = "",
            name = "",
            bio = "",
            earnings = 0.0,
            deviceToken = "",
            downloadCount = 0,
            emailId = null,
            profileImage = "",
            created = "",
            role = "",
            numofuploadedFiles = 0,
        )

        viewModel.signInWithPhoneAuthCredential(otp, userNumber, user)

        lifecycleScope.launch {
            viewModel.isSignedInSuccess.collect { isSuccess ->
                if (isSuccess) {
                    Utils.hideDialog()
                    Utils.showToast(requireContext(), "Logged In...")
                    viewModel.saveLoginState(requireContext(), true)
                    viewModel.checkIfUserExists(userNumber)
                        .observe(viewLifecycleOwner) { userExists ->
                            if (userExists) {
                                // User is already registered, navigate to MainActivity
                                val intent =
                                    Intent(requireActivity(), MainActivity::class.java).apply {
                                        putExtra("USER_NUMBER", userNumber)
                                    }
                                startActivity(intent)
                                requireActivity().finish()
                            } else {
                                // Navigate to FirstTimeActivity for new users
                                val intent =
                                    Intent(requireActivity(), FirstTimeActivity::class.java).apply {
                                        putExtra("USER_NUMBER", userNumber)
                                    }
                                startActivity(intent)
                                requireActivity().finish()
                            }
                        }
                }
            }
        }
    }


    private fun sendOtp() {
        Utils.showDialog(requireContext(), "Sending OTP...")
        viewModel.sendOTP(userNumber, requireActivity())
        viewModel.apply {
            sendOTP(userNumber, requireActivity())
            lifecycleScope.launch {
                otpSent.collect {
                    if (it) {
                        Utils.hideDialog()
                        Utils.showToast(requireContext(), "OTP sent..")
                    }
                }
            }

        }
    }

    private fun onBackBtnClick() {
        binding.OTPFragment.setNavigationOnClickListener {
            findNavController().navigate(R.id.action_otpFragment_to_loginFragment)
        }
    }

    private fun customizeOtp() {
        val editTexts = arrayOf(
            binding.etOtp1,
            binding.etOtp2,
            binding.etOtp3,
            binding.etOtp4,
            binding.etOtp5,
            binding.etOtp6
        )
        for (i in editTexts.indices) {
            editTexts[i].addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }

                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }

                override fun afterTextChanged(s: Editable?) {
                    if (s?.length == 1) {
                        if (i < editTexts.size - 1) {
                            editTexts[i + 1].requestFocus()
                        }

                    } else if (s?.length == 0) {
                        if (i > 0) {
                            editTexts[i - 1].requestFocus()
                        }
                    }
                }

            })
        }
    }

    private fun getUserNumber() {
        val bundle = arguments
        userNumber = bundle?.getString("number").toString()
        binding.tvUserNumber.text = userNumber
    }

}