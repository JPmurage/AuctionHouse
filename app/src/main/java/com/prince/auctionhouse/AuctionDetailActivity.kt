package com.prince.auctionhouse

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import java.util.Locale

class AuctionDetailActivity : AppCompatActivity() {

    private lateinit var tvCountdown: TextView
    private lateinit var btnBidNow: Button
    private lateinit var productImg: ImageView
    private lateinit var tvFeaturedTitle: TextView
    private lateinit var tvHeader: TextView
    private lateinit var tvCurrentBid: TextView
    private lateinit var trendingProductImg: ImageView
    private lateinit var tvTrendingTitle: TextView
    private lateinit var tvTrendingTime: TextView
    private lateinit var tvTrendingBid: TextView

    private var currentCategory: String? = null
    private var currentProductResId: Int = R.drawable.rolex 
    private var currentProductName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        val prefsTheme = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val isDarkMode = prefsTheme.getBoolean("isDarkMode", true)
        AppCompatDelegate.setDefaultNightMode(
            if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auction_detail)

        tvCountdown = findViewById(R.id.tvCountdown)
        btnBidNow = findViewById(R.id.btnBidNow)
        productImg = findViewById(R.id.product_img)
        tvFeaturedTitle = findViewById(R.id.tvFeaturedTitle)
        tvHeader = findViewById(R.id.tvHeader)
        tvCurrentBid = findViewById(R.id.tvCurrentBid)
        trendingProductImg = findViewById(R.id.trending_product_img)
        tvTrendingTitle = findViewById(R.id.tvTrendingTitle)
        tvTrendingTime = findViewById(R.id.tvTrendingTime)
        tvTrendingBid = findViewById(R.id.tvTrendingBid)

        currentCategory = intent.getStringExtra("CATEGORY_NAME")
        currentCategory?.let { updateContentByCategory(it) }

        startTimer(30000, tvCountdown, "ENDS IN: ")


        btnBidNow.setOnClickListener {
            val intent = Intent(this, BidActivity::class.java)
            intent.putExtra("CATEGORY_NAME", currentCategory)
            intent.putExtra("PRODUCT_IMAGE", currentProductResId) // Passing image to Bid feed
            intent.putExtra("PRODUCT_NAME", currentProductName)
            startActivity(intent)
        }

        setupFooterNavigation()
    }

    override fun onResume() {
        super.onResume()
        val prefs = getSharedPreferences("AuctionPrefs", Context.MODE_PRIVATE)
        val highestBid = prefs.getFloat("HighestBid_$currentCategory", 0.0f)
        if (highestBid > 0) {
            tvCurrentBid.text = String.format(Locale.getDefault(), "Current Bid: $%.2f", highestBid)
            tvTrendingBid.text = String.format(Locale.getDefault(), "Current Bid: $%.2f", highestBid * 0.85)
        }
    }

    private fun startTimer(millis: Long, textView: TextView, prefix: String) {
        object : CountDownTimer(millis, 1000) {

            override fun onTick(msUntilFinished: Long) {
                val h = msUntilFinished / 3600000
                val m = (msUntilFinished % 3600000) / 60000
                val s = (msUntilFinished % 60000) / 1000

                textView.text = String.format(
                    Locale.getDefault(),
                    "%s%02d:%02d:%02d",
                    prefix, h, m, s
                )
            }

            override fun onFinish() {
                tvCountdown.text = "Ended"

                val prefs = getSharedPreferences("AuctionPrefs", Context.MODE_PRIVATE)
                val highestBid = prefs.getFloat("HighestBid_$currentCategory", 0.0f)

                val intent = Intent(this@AuctionDetailActivity, Payments::class.java)

                intent.putExtra("product_name", currentProductName)
                intent.putExtra("product_cost", highestBid.toInt()) // ✅ REAL VALUE
                intent.putExtra("product_photo_res", currentProductResId)
                intent.putExtra("product_description", "Congratulations! You won this auction.")

                startActivity(intent)
                finish()
            }

        }.start()
    }

    private fun updateContentByCategory(category: String) {
        tvHeader.text = category.uppercase(Locale.getDefault())
        when (category) {
            "Books" -> {
                currentProductResId = R.drawable.img
                currentProductName = "Rare First Edition Book"
                productImg.setImageResource(currentProductResId)
                tvFeaturedTitle.text = currentProductName
                trendingProductImg.setImageResource(R.drawable.img_1)
                tvTrendingTitle.text = "Antique Manuscript"
            }
            "Shoes" -> {
                currentProductResId = R.drawable.img_2
                currentProductName = "Exclusive Designer Sneakers"
                productImg.setImageResource(currentProductResId)
                tvFeaturedTitle.text = currentProductName
                trendingProductImg.setImageResource(R.drawable.img_3)
                tvTrendingTitle.text = "Limited Run Runners"
            }
            "Art Pieces" -> {
                currentProductResId = R.drawable.img_4
                currentProductName = "Contemporary Oil Painting"
                productImg.setImageResource(currentProductResId)
                tvFeaturedTitle.text = currentProductName
                trendingProductImg.setImageResource(R.drawable.img_5)
                tvTrendingTitle.text = "Modern Sculpture"
            }
            "Clothes" -> {
                currentProductResId = R.drawable.img_6
                currentProductName = "Vintage Couture Gown"
                productImg.setImageResource(currentProductResId)
                tvFeaturedTitle.text = currentProductName
                trendingProductImg.setImageResource(R.drawable.img_7)
                tvTrendingTitle.text = "Classic Trench Coat"
            }
            "Furniture" -> {
                currentProductResId = R.drawable.img_8
                currentProductName = "Designer Wooden Lounge"
                productImg.setImageResource(currentProductResId)
                tvFeaturedTitle.text = currentProductName
                trendingProductImg.setImageResource(R.drawable.img_9)
                tvTrendingTitle.text = "Mid-Century Coffee Table"
            }
            "Jewelry" -> {
                currentProductResId = R.drawable.img_10
                currentProductName = "Diamond Necklace"
                productImg.setImageResource(currentProductResId)
                tvFeaturedTitle.text = currentProductName
                trendingProductImg.setImageResource(R.drawable.img_11)
                tvTrendingTitle.text = "Emerald Stud Earrings"
            }
        }
    }

    private fun setupFooterNavigation() {
        findViewById<LinearLayout>(R.id.nav_home).setOnClickListener { startActivity(Intent(this, HomeActivity::class.java)) }
        findViewById<LinearLayout>(R.id.nav_search).setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.putExtra("FOCUS_SEARCH", true)
            startActivity(intent)
        }
        findViewById<LinearLayout>(R.id.nav_details).setOnClickListener { }
        findViewById<LinearLayout>(R.id.nav_sell).setOnClickListener { startActivity(Intent(this, SellItemActivity::class.java)) }
        findViewById<LinearLayout>(R.id.nav_profile).setOnClickListener { startActivity(Intent(this, ProfileActivity::class.java)) }
    }
}
