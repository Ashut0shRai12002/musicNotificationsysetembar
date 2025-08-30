package com.example.spotifies.presentation.profile

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.credentials.Credential
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.fragment.app.Fragment
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.pro.spotifies.R

class ProfileFragment : Fragment() {




    override fun onStart() {
        super.onStart()
    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val isLoggedIn = checkLoginStatus()

        return if (isLoggedIn) {

            inflater.inflate(R.layout.fragment_profile_logged_in, container, false)

        } else {
            inflater.inflate(R.layout.fragment_login_signup, container, false)
        }

    }

    private fun checkLoginStatus(): Boolean {
        // Example with SharedPreferences
        val sharedPrefs = requireContext().getSharedPreferences("my_prefs", Context.MODE_PRIVATE)
        return sharedPrefs.getBoolean("is_logged_in", false)

        // If using Firebase Auth:
        // return FirebaseAuth.getInstance().currentUser != null
    }

}
