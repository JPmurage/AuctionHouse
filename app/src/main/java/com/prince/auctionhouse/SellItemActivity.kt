package com.prince.auctionhouse

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SellItemActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        // 🌓 Load Theme
        val prefsTheme = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val isDarkMode = prefsTheme.getBoolean("isDarkMode", true)
        AppCompatDelegate.setDefaultNightMode(
            if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sell_item)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val progressbar = findViewById<ProgressBar>(R.id.progressbar)
        val contentScroll = findViewById<ScrollView>(R.id.contentScroll)

        //  Fake loading (optional UX)
        Handler(Looper.getMainLooper()).postDelayed({
            progressbar.visibility = View.GONE
            contentScroll.visibility = View.VISIBLE
        }, 1500)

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
            // Already here
        }

        findViewById<LinearLayout>(R.id.nav_profile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }
}