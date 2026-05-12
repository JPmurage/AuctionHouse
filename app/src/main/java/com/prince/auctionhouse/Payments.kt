package com.prince.auctionhouse

import android.content.Context
import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.loopj.android.http.RequestParams

class Payments : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        // 🌓 Theme
        val prefsTheme = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val isDarkMode = prefsTheme.getBoolean("isDarkMode", true)
        AppCompatDelegate.setDefaultNightMode(
            if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_payments)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // ✅ RECEIVE DATA (matching keys)
        val productName = intent.getStringExtra("product_name") ?: "Auction Item"
        val productCost = intent.getIntExtra("product_cost", 0)
        val productPhotoUrl = intent.getStringExtra("product_photo")
        val productPhotoRes = intent.getIntExtra("product_photo_res", 0)
        val productDescription = intent.getStringExtra("product_description")
            ?: "You are the winner of this auction!"

        // UI
        val productImage = findViewById<ImageView>(R.id.productto)
        val productTitle = findViewById<TextView>(R.id.productjina)
        val priceText = findViewById<TextView>(R.id.accountfigure)
        val phoneInput = findViewById<EditText>(R.id.phonepay)
        val payButton = findViewById<Button>(R.id.paybutton)
        val descriptionView = findViewById<TextView>(R.id.description)

        // Bind
        productTitle.text = productName
        priceText.text = "Ksh $productCost"
        descriptionView.text = productDescription

        // Image handling
        when {
            productPhotoRes != 0 -> productImage.setImageResource(productPhotoRes)
            !productPhotoUrl.isNullOrEmpty() -> Glide.with(this).load(productPhotoUrl).into(productImage)
        }

        // Payment
        payButton.setOnClickListener {
            val phone = phoneInput.text.toString()

            if (phone.isEmpty()) {
                phoneInput.error = "Enter phone number"
                return@setOnClickListener
            }

            val api = "https://jpmurage.alwaysdata.net/api/mpesa_payment"
            val data = RequestParams().apply {
                put("amount", productCost)
                put("phone", phone)
                put("description", productName)
            }

            val helper = ApiHelper(this)
            helper.post(api, data)
        }
    }
}