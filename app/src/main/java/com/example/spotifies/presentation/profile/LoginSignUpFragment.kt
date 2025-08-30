package com.example.spotifies.presentation.profile

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.ClearCredentialException
import androidx.fragment.app.Fragment
import androidx.fragment.app.replace
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthMissingActivityForRecaptchaException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import com.pro.spotifies.R
import com.pro.spotifies.databinding.FragmentLoginSignupBinding
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit


class LoginSignupFragment : Fragment() {

    private lateinit var binding :  FragmentLoginSignupBinding
    private lateinit var phoneEditText: EditText
    private lateinit var sendOtpButton: Button
    private lateinit var loginUsingGoogle :Button
    private lateinit var request: GetCredentialRequest
    private lateinit var credentialManager: CredentialManager

    val auth = FirebaseAuth.getInstance()
    val TAG = "Ashutosh"


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentLoginSignupBinding.inflate(inflater, container, false);
        credentialManager = CredentialManager.create(requireContext())


        binding.signIn.setOnClickListener(){
            Log.d(TAG, "Sign IN clicked: ")
        }

        binding.loginViaPhoneNumber.setOnClickListener{
            parentFragmentManager.beginTransaction()
                .replace(R.id.sign_in_frame, LoginUsingPhoneNumber())
                .commit()

        }

        binding.signIn.setOnClickListener{
            parentFragmentManager.beginTransaction()
                .replace(R.id.sign_in_frame, LoginUsingEmailPassword())
                .commit()
        }



        val googleIdOption = GetGoogleIdOption.Builder()
            .setServerClientId(getString(R.string.default_web_client_id))
            .setFilterByAuthorizedAccounts(false)
            .build()

        request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        binding.loginUsingGoogle.setOnClickListener {
            Log.d("Ashutosh", "onViewCreated: Clicked")
            lifecycleScope.launch {
                try {
                    val response = credentialManager.getCredential(
                        request = request,
                        context = requireContext()
                    )
                    val credential = response.credential
                    handleSignIn(credential)
                } catch (e: Exception) {
                    Log.e(TAG, "Google sign-in failed: ${e.localizedMessage}")
                    Toast.makeText(requireContext(), "Sign-in failed", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.btnSendOtp.setOnClickListener {

            val firebaseAuth = Firebase.auth

            Log.d("Ashutosh", "onCreateView: Clicked send OTP")

            try {
                val options = PhoneAuthOptions.newBuilder(firebaseAuth)
                    .setPhoneNumber("+917488457169")  // Test number from Firebase console
                    .setTimeout(60L, TimeUnit.SECONDS)
                    .setActivity(requireActivity())
                    .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
//                            Toast.makeText(context, "Verified", Toast.LENGTH_SHORT).show()
                            Log.d("Ashutosh", "onVerificationCompleted:  ")
                        }

                        override fun onVerificationFailed(e: FirebaseException) {
//                            Toast.makeText(context, "Failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                            Log.d("Ashutosh", "onVerificationFailed: ${e.localizedMessage}")
                        }

                        override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                            Log.d("OTP", "Code sent: $verificationId")
                        }
                    })
                    .build()

                PhoneAuthProvider.verifyPhoneNumber(options)

            } catch (e: Exception) {
                Log.e("Ashutosh", "Error: ${e.localizedMessage}", e)
                Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }


        return binding.getRoot();//

    }


    fun sendVerificationCode(phoneNumber: String) {
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                Log.d(TAG, "onVerificationCompleted:$credential")
                signInWithPhoneAuthCredential(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                Log.w(TAG, "onVerificationFailed", e)
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken,
            ) {
                Log.d(TAG, "onCodeSent:$verificationId")
            }
        }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(requireActivity())
            .setCallbacks(callbacks) // Now callbacks is already declared
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }
    private fun handleSignIn(credential: Credential) {
        if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            firebaseAuthWithGoogle(googleIdTokenCredential.idToken)
        } else {
            Log.w(TAG, "Credential is not Google ID token")
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(firebaseCredential)
            .addOnCompleteListener(requireActivity()) { task ->
                if (task.isSuccessful) {
                    updateUI(auth.currentUser)
                } else {
                    updateUI(null)
                }
            }
    }

    private fun updateUI(user: com.google.firebase.auth.FirebaseUser?) {
        if (user != null) {
            Toast.makeText(requireContext(), "Logged in as ${user.displayName}", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(requireContext(), "Not logged in", Toast.LENGTH_SHORT).show()
        }
    }

    private fun signOut() {
        auth.signOut()
        lifecycleScope.launch {
            try {
                val clearRequest = ClearCredentialStateRequest()
                credentialManager.clearCredentialState(clearRequest)
                updateUI(null)
            } catch (e: ClearCredentialException) {
                Log.e(TAG, "Couldn't clear credentials: ${e.localizedMessage}")
            }
        }
    }

    public fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential){
        Log.d(TAG, "signInWithPhoneAuthCredential: ")
    }
}
