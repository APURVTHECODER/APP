package com.example.salostop.gmail

import android.app.AlertDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.getColor
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.salostop.R
import com.example.salostop.Utils
import com.example.salostop.databinding.FragmentGmailBinding
import com.example.salostop.viewmodels.AuthViewModel
import com.example.salostop.views.MainActivity
import com.example.salostop.views.login.LoginActivity
import com.example.salostop.views.onetimeinfo.FirstTimeActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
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

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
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
    Terms and Conditions

    Eligibility for Payouts:
    - Users undergo a 12-week profile analysis period to determine eligibility.
    - Minimum of 12 accepted uploads required.

    Coin Awards:
    - Coins awarded at the company’s discretion; methods and calculations will not be disclosed.
    - Users will receive the number of coins equivalent to their local currency at payout.

    Payout Qualification:
    - Users are eligible for payouts if any uploads exceed 1,000 views, downloads, or shares.

    UPI ID Responsibility:
    - Users are responsible for providing an accurate UPI ID.
    - Mistakes in submission may result in withheld transactions for up to 2 weeks.
    - The company is not liable for payments sent to incorrect UPI IDs.

    Changes to Policies:
    - The company reserves the right to update these terms at any time.
    - Users will be notified of significant changes.

    User Conduct:
    - Users must engage respectfully and abide by community guidelines.
    - Violations may lead to disqualification from the payout system.

    Intellectual Property:
    - All content and features are the exclusive property of the company and protected by intellectual property laws.
    - Users may not reproduce, modify, or distribute content without written consent.

    Limitations of Liability:
    - The company is not liable for any direct, indirect, incidental, special, consequential, or punitive damages from app usage or payment processing errors.
    - Users agree to use the app at their own risk.

    Indemnification:
    - Users agree to indemnify and hold harmless the company from any claims, losses, or damages arising from app use or violations of these terms.

    Governing Law:
    - These terms are governed by the laws of [Your Jurisdiction].
    - Disputes will be resolved exclusively in the courts of [Your Jurisdiction].

    Data Privacy and Security:
    - Data Collection: Personal information may be collected during registration and usage.
    - Use of Personal Data: Data will be used for service provision, payment processing, and communication.
    - Data Security: Appropriate measures will be implemented to protect user data, but no method is 100% secure.
    - User Rights: Users can access, correct, or delete their personal information and withdraw consent for data processing.
    - Cookies and Tracking Technologies: The app may use cookies; users can manage preferences via browser settings.
    - Data Retention: Personal information will be retained only as long as necessary or required by law.
    - Changes to Privacy Policy: The company may update the privacy policy, with notifications for significant changes.
    - Contact Information: Users can contact the company with any privacy-related questions or concerns.

    By using the app, users agree to these terms and conditions. Thank you for your understanding and cooperation.

    Community Guidelines

    Content Quality:
    - Users are encouraged to upload high-quality, original notes and PDFs that provide value to the community.
    - Content should be well-organized, clearly presented, and free from significant errors.

    Allowed Content:
    - Educational materials, study guides, summaries, and reference documents related to various subjects.
    - Creative works, such as essays, articles, and research papers that adhere to academic standards.
    - Informational content that promotes learning and knowledge-sharing without infringing on copyright.

    Prohibited Content:
    - Political Propaganda: Content that promotes political parties, candidates, or agendas is not allowed.
    - Hate Speech: Any material that promotes hatred, violence, or discrimination against individuals or groups based on race, ethnicity, nationality, religion, gender, sexual orientation, or disability.
    - Harassment and Bullying: Content that targets or bullies individuals or groups will not be tolerated.
    - Misleading Information: Any content that spreads false or misleading information, including conspiracy theories or unfounded claims.
    - Adult Content: Pornographic or sexually explicit materials are strictly prohibited.
    - Violent Content: Graphic content that promotes violence or glorifies harm against individuals or animals.

    Respect for Intellectual Property:
    - Users must ensure that all uploaded content is either their own original work or properly cited with permission from the original creators.
    - Plagiarism will not be tolerated; users must credit sources appropriately.

    Privacy and Confidentiality:
    - Users must not upload any content that violates the privacy of individuals or discloses confidential information without consent.
    - Personal data or identifiable information about others should not be shared.

    Respectful Engagement:
    - Users should engage respectfully with others in comments and discussions. Disrespectful or inflammatory remarks will not be tolerated.
    - Constructive criticism is welcome, but personal attacks or inflammatory language will lead to disciplinary action.

    Compliance with Laws:
    - All content must comply with applicable laws and regulations. Users are responsible for ensuring their submissions are legal and ethical.

    Reporting Violations:
    - Users are encouraged to report any content or behavior that violates these guidelines. The company will investigate and take appropriate action.

    Consequences of Violations:
    - Violations of these guidelines may result in removal of content, temporary or permanent suspension from the platform, or other actions deemed necessary by the company.

    Updates to Guidelines:
    - The company reserves the right to update these guidelines as needed. Users will be notified of significant changes.
    - By following these community guidelines, users contribute to a positive and enriching environment for all. Thank you for your cooperation!
"""

        AlertDialog.Builder(requireContext())
            .setTitle("Terms and Conditions")
            .setMessage(termsText)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .create()
            .show()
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
                        if(username!=null){
                            viewModel.userInfo(requireContext(),true)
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
                        val intent = Intent(requireActivity(), FirstTimeActivity::class.java).apply {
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
            statusBarColor = getColor(requireContext(), R.color.grey)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
        }
    }
}

