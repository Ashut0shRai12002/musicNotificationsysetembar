package com.example.spotifies

import android.content.Intent
import android.os.Bundle
import android.os.StrictMode
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.credentials.GetCredentialRequest
import androidx.fragment.app.Fragment
import com.example.spotifies.presentation.main.SongsFragment
import com.example.spotifies.presentation.profile.LoginSignupFragment
import com.example.spotifies.presentation.profile.ProfileFragment
import com.example.spotifies.presentation.search.CurrentSongFragment
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.firebase.BuildConfig
import com.google.firebase.auth.FirebaseAuth
import com.pro.spotifies.R
import com.pro.spotifies.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val TAG = "MainActivityLifecycle"

    private val songListFragment by lazy { SongsFragment() }
    private val profileFragment by lazy { ProfileFragment() }
    private val currentSongFragment by lazy { CurrentSongFragment() }
    private val loginSignupFragment by lazy { LoginSignupFragment() }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")
        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder()
                    .permitAll()
                    .build()
            )
        }
        val googleIdOption = GetGoogleIdOption.Builder()
            .setServerClientId(getString(R.string.default_web_client_id))
            .setFilterByAuthorizedAccounts(true)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            showFragment(loginSignupFragment)
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.home -> showFragment(songListFragment)
                R.id.search -> showFragment(currentSongFragment)
                R.id.profile -> showFragment(loginSignupFragment)
                else -> false
            }
            true
        }

    }

    private fun showFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)

        if (intent?.getBooleanExtra("FROM_NOTIFICATION", false) == true) {
            // App is now in foreground because of notification click
            // You can do any UI updates here if needed
            Log.d("MainActivity", "App brought to foreground from notification")
        }
    }


    override fun onStart() {
        super.onStart()

        getSharedPreferences("app_prefs", MODE_PRIVATE)
            .edit()
            .putBoolean("is_main_open", true)
            .apply()
        Log.d(TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
    }

    override fun onStop() {
        super.onStop()
        getSharedPreferences("app_prefs", MODE_PRIVATE)
            .edit()
            .putBoolean("is_main_open", false)
            .apply()
        Log.d(TAG, "onStop: SharedPref" + getSharedPreferences("app_prefs" , MODE_PRIVATE
        ).getBoolean("is_main_open" , true))
        Log.d(TAG, "onStop")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "onRestart")
    }

    override fun onDestroy() {
        super.onDestroy()

        Log.d(TAG, "onDestroy")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        Log.d(TAG, "onSaveInstanceState")
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        Log.d(TAG, "onRestoreInstanceState")
    }
}
