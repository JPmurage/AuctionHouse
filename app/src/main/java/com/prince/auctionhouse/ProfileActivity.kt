package com.prince.auctionhouse

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // 🌓 Load Global Theme
        val prefsTheme = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val isDarkMode = prefsTheme.getBoolean("isDarkMode", true)
        AppCompatDelegate.setDefaultNightMode(
            if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.profile_root)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // ✅ LOAD USER DATA
        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val name = prefs.getString("USER_NAME", "Guest User")
        val email = prefs.getString("USER_EMAIL", "Not Provided")
        val phone = prefs.getString("USER_PHONE", "Not Provided")

        findViewById<TextView>(R.id.profile_name).text = name
        findViewById<TextView>(R.id.profile_email).text = "Email: $email"
        findViewById<TextView>(R.id.profile_phone).text = "Phone: $phone"

        // 🔓 LOGOUT LOGIC
        findViewById<Button>(R.id.logout_button).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("OK") { _, _ ->
                    prefs.edit().clear().apply()
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        setupFooterNavigation()
    }

    private fun setupFooterNavigation() {
        findViewById<LinearLayout>(R.id.nav_home).setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.nav_search).setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.putExtra("FOCUS_SEARCH", true)
            startActivity(intent)
        }
        findViewById<LinearLayout>(R.id.nav_details).setOnClickListener {
            startActivity(Intent(this, AuctionDetailActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.nav_sell).setOnClickListener {
            startActivity(Intent(this, SellItemActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.nav_profile).setOnClickListener { /* Already here */ }
    }
}
