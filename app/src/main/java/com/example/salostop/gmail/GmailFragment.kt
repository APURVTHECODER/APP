package com.example.salostop.gmail

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.getColor
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.salostop.R
import com.example.salostop.Utils
import com.example.salostop.databinding.FragmentGmailBinding
import com.example.salostop.models.User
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
        return binding.root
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

