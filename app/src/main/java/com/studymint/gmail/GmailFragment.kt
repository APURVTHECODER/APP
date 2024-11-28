package com.studymint.gmail

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.Html
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat.getColor
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.ktx.auth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import com.studymint.R
import com.studymint.databinding.FragmentGmailBinding
import com.studymint.viewmodels.AuthViewModel
import com.studymint.views.MainActivity
import com.studymint.views.onetimeinfo.FirstTimeActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class GmailFragment : Fragment() {

    private val RC_SIGN_IN: Int = 123
    private val TAG = "SignInActivity Tag"
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private lateinit var binding: FragmentGmailBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentGmailBinding.inflate(inflater, container, false)
        setupTermsClickListener()
        return binding.root
    }

    private fun setupTermsClickListener() {
        binding.termsTextView.setOnClickListener {
            showTermsDialog() // Show the dialog when terms are clicked
        }
    }

    private fun showTermsDialog() {
        val termsText = """
        <h2><b>Terms and Conditions</b></h2>
        <br>
        <h3><b>User Registration</b></h3>
        <br>
        <ol>
            <li>Users must sign up using Google. The following information is required during registration:
                <ul>
                    <li>Gmail ID</li>
                    <li>Name</li>
                    <li>Phone Number</li>
                    <li>Profile Image</li>
                    <li>Domain/Sector</li>
                    <li>Designation</li>
                </ul>
            </li>
            <li>Optional data includes social media links and profile bios.</li>
        </ol>
        <br>
        <h3><b>Content Upload Guidelines</b></h3>
        <br>
        <ol>
            <li><b>Prohibition of Plagiarism:</b> Only upload original work or content with proper citations.</li>
            <li><b>No Offensive or Inappropriate Content:</b> Avoid hateful, explicit, or discriminatory materials.</li>
            <li><b>Compliance with Laws and Policies:</b> Ensure uploaded content adheres to applicable laws and does not violate intellectual property rights.</li>
            <li><b>Clarity and Relevance:</b> Uploads must be organized, accurate, and beneficial to the community.</li>
            <li><b>No Malware or Harmful Links:</b> Ensure all files are free from malicious software or harmful links.</li>
        </ol>
        <br>
        <h3><b>Allowed Content</b></h3>
        <br>
        <ol>
            <li>Educational materials, study guides, summaries, and reference documents related to various subjects.</li>
            <li>Creative works, such as essays, articles, and research papers that adhere to academic standards.</li>
            <li>Informational content that promotes learning and knowledge-sharing without infringing on copyright.</li>
        </ol>
        <br>
        <h3><b>Coin Rewards and Redemption</b></h3>
        <br>
        <ol>
            <li>Users earn one coin for each PDF downloaded by others.</li>
            <li>Redemption is allowed upon reaching a minimum of 500 coins.</li>
            <li>At the time of redemption, users must provide their UPI ID for payment processing.</li>
            <li>Payments are made directly to the UPI ID provided. The company is not liable for delays or errors caused by incorrect UPI ID submission.</li>
        </ol>
        <br>
        <h3><b>Eligibility for Payouts</b></h3>
        <br>
        <ol>
            <li>Users must meet the minimum redemption goal of more than 500 coins to request a payout.</li>
            <li>The company reserves the right to investigate and withhold payouts in case of policy violations.</li>
        </ol>
        <br>
        <h3><b>Data Privacy and Security</b></h3>
        <br>
        <ol>
            <li><b>Data Collection:</b> Personal information is collected during registration and app usage.</li>
            <li><b>Data Usage:</b> The collected data will be used for service provision, communication, and payment processing.</li>
            <li><b>User Rights:</b> Users can access, modify, or delete their personal data and withdraw consent for data processing.</li>
            <li><b>Data Retention:</b> Personal data will be retained only as necessary or as required by law.</li>
            <li><b>Security Measures:</b> Reasonable measures are implemented to safeguard user data, though absolute security cannot be guaranteed.</li>
        </ol>
        <br>
        <h3><b>Changes to Terms and Conditions</b></h3>
        <br>
        <ol>
            <li>The company reserves the right to modify these terms at any time.</li>
            <li>Users will be notified of significant changes, and continued use of the app implies acceptance of the updated terms.</li>
        </ol>
        <br>
        <h3><b>User Conduct</b></h3>
        <br>
        <ol>
            <li>Users must adhere to community guidelines and interact respectfully.</li>
            <li>Violations may result in content removal, suspension, or disqualification from the payout system.</li>
            <li>Users are encouraged to report any content or behavior that violates these guidelines. The company will investigate and take appropriate action.</li>
        </ol>
        <br>
        <h3><b>Community Guidelines</b></h3>
        <br>
        <ol>
            <li><b>Content Quality:</b> Upload high-quality, well-organized notes that add value to the community.</li>
            <li><b>Prohibited Content:</b> Avoid political propaganda, hate speech, harassment, misleading information, adult or violent content.</li>
            <li><b>Respect Intellectual Property:</b> Upload only original work or properly cited content. Plagiarism is strictly prohibited.</li>
            <li><b>Privacy and Confidentiality:</b> Do not upload content that violates others' privacy or confidentiality.</li>
            <li><b>Respectful Engagement:</b> Engage constructively and avoid inflammatory or disrespectful remarks.</li>
        </ol>
        <br>
        <p><b>Violations of these guidelines may result in account suspension, content removal, or other actions deemed appropriate by the company.</b></p>
    """.trimIndent()

        // Use MaterialAlertDialogBuilder to create the dialog
        MaterialAlertDialogBuilder(requireContext())
            .setMessage(
                Html.fromHtml(
                    termsText,
                    Html.FROM_HTML_MODE_COMPACT
                )
            ) // Set HTML formatted message
            .setCancelable(true) // Allows dialog to be dismissed by tapping outside
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss() // Dismiss dialog on "OK" click
            }
            .show().apply {
                // Customize the "OK" button color to black
                getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.BLACK)
            }
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(requireContext().getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(requireActivity(), gso)
        auth = Firebase.auth
        setStatusBarColor()

        // Initialize the database reference
        database = Firebase.database.reference.child("AllUsers").child("Users")

        binding.signInButton.setOnClickListener {
            signIn()
        }
    }

    override fun onStart() {
        super.onStart()
        val currentUser = auth.currentUser
        updateUI(currentUser)
    }

    private fun signIn() {
        val signInIntent = googleSignInClient.signInIntent
        startActivityForResult(signInIntent, RC_SIGN_IN)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == RC_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            handleSignInResult(task)
        }
    }

    private fun handleSignInResult(completedTask: Task<GoogleSignInAccount>) {
        try {
            val account = completedTask.getResult(ApiException::class.java)!!
            Log.d(TAG, "firebaseAuthWithGoogle:" + account.id)
            firebaseAuthWithGoogle(account.idToken!!)
        } catch (e: ApiException) {
            Log.w(TAG, "signInResult:failed code=" + e.statusCode)
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        showProgressBar() // Show progress bar before signing in
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val authResult = auth.signInWithCredential(credential).await()
                val firebaseUser = authResult.user
                withContext(Dispatchers.Main) {
                    hideProgressBar() // Hide progress bar after signing in
                    updateUI(firebaseUser)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Authentication failed: ${e.message}")
                withContext(Dispatchers.Main) {
                    hideProgressBar() // Hide progress bar in case of failure
                    updateUI(null)
                }
            }
        }
    }

    private fun updateUI(firebaseUser: FirebaseUser?) {
        if (firebaseUser != null) {
            // Update the login status in shared preferences
            val email = firebaseUser.email.toString()
            viewModel.saveLoginState(requireContext(), true)
            val userRef = database.child(firebaseUser.uid).child("name")
            userRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        val username = snapshot.getValue(String::class.java)
                        if (username != null) {
                            viewModel.userInfo(requireContext(), true)
                        }
                        val intent = if (username != null) {
                            Intent(requireActivity(), MainActivity::class.java)


                        } else {
                            Intent(requireActivity(), FirstTimeActivity::class.java).apply {
                                putExtra("EMAIL", firebaseUser.email.toString())
                            }
                        }
                        startActivity(intent)
                        requireActivity().finish()
                    } else {
                        val intent =
                            Intent(requireActivity(), FirstTimeActivity::class.java).apply {
                                putExtra("EMAIL", firebaseUser.email.toString())
                            }
                        startActivity(intent)
                        requireActivity().finish()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e(TAG, "Failed to read username: ${error.message}")
                }
            })
        }
    }

    private fun showProgressBar() {
        binding.progressLayout.visibility = View.VISIBLE
        binding.progressLayout.postDelayed({
            binding.progressLayout.visibility = View.GONE
        }, 5000) // Minimum 3000 ms delay
    }

    private fun hideProgressBar() {
        binding.progressLayout.visibility = View.GONE
    }

    private fun setStatusBarColor() {
        // Set status bar color
        activity?.window?.apply {
            statusBarColor = getColor(requireContext(), R.color.white)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
        }
    }
}

