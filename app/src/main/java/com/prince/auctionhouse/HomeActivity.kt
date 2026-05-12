package com.prince.auctionhouse

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.card.MaterialCardView

import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView


import  com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import  com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

class HomeActivity : AppCompatActivity() {

    private var isDarkMode = true

    data class SearchItem(val title: String, val description: String, val type: String)

    private lateinit var allItems: List<SearchItem>
    private lateinit var searchResultsList: ListView
    private lateinit var adapter: ArrayAdapter<String>
    private var filteredItems: List<SearchItem> = listOf()

    private var mInterstitialAd: InterstitialAd?= null

    override fun onCreate(savedInstanceState: Bundle?) {
        // 🌓 Load and Apply Global Theme BEFORE super.onCreate
        val prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        isDarkMode = prefs.getBoolean("isDarkMode", true)
        
        AppCompatDelegate.setDefaultNightMode(
            if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)





        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //Initialize Admob ads
        MobileAds.initialize(this)

        //Load Banner ad
        val adView = findViewById<AdView>(R.id.adView)
        val adRequest = AdRequest.Builder().build()
        adView.loadAd(adRequest)

//to load the interstitial add
        loadInterstitialAd()


        val searchView = findViewById<SearchView>(R.id.SearchView)
        val themeToggle = findViewById<ImageView>(R.id.themeToggle)
        searchResultsList = findViewById(R.id.searchResultsList)

        // Fix: Explicitly specifying the type for ArrayAdapter to avoid inference issues
        adapter = ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, ArrayList<String>())
        searchResultsList.adapter = adapter

        // 🌓 Toggle Theme Globally
        themeToggle.setOnClickListener {
            isDarkMode = !isDarkMode
            prefs.edit().putBoolean("isDarkMode", isDarkMode).apply()
            
            // Re-apply to the whole app
            AppCompatDelegate.setDefaultNightMode(
                if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
            // Activity will recreate automatically due to config change
        }

        // 🔍 GLOBAL SEARCH DATA (Categories, Products, Navigation, Footer)
        allItems = listOf(
            SearchItem("Shoes", "Sneakers & Footwear", "CATEGORY"),
            SearchItem("Books", "Rare & Antique Books", "CATEGORY"),
            SearchItem("Art Pieces", "Paintings & Sculptures", "CATEGORY"),
            SearchItem("Clothes", "Fashion & Couture", "CATEGORY"),
            SearchItem("Jewelry", "Diamonds & Luxury Watches", "CATEGORY"),
            SearchItem("Furniture", "Modern & Vintage Furniture", "CATEGORY"),
            
            SearchItem("Live Auction", "Rolex & Sneakers Feed", "NAV"),
            SearchItem("Trending Auctions", "Popular items now", "NAV"),
            
            SearchItem("Sell Item", "Post your own items for auction", "NAV"),
            SearchItem("User Profile", "View your account and bids", "NAV"),
            SearchItem("Notifications", "Check your alerts", "NAV"),
            SearchItem("Home", "Back to dashboard", "NAV")
        )

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = true
            override fun onQueryTextChange(newText: String?): Boolean {
                val query = newText ?: ""
                if (query.isBlank()) {
                    searchResultsList.visibility = View.GONE
                    return true
                }
                filteredItems = allItems.filter { it.title.contains(query, ignoreCase = true) }
                
                adapter.clear()
                adapter.addAll(filteredItems.map { it.title })
                adapter.notifyDataSetChanged()
                
                searchResultsList.visibility = if (filteredItems.isEmpty()) View.GONE else View.VISIBLE
                return true
            }
        })

        searchResultsList.setOnItemClickListener { _, _, position, _ ->
            handleSearchResult(filteredItems[position])
            searchResultsList.visibility = View.GONE
            searchView.setQuery("", false)
            searchView.clearFocus()
        }

        // Category Clicks
        findViewById<MaterialCardView>(R.id.cardShoes).setOnClickListener { openCategory("Shoes")

//            displays the ad
            showInterstitialAd()
        }
        findViewById<MaterialCardView>(R.id.cardBooks).setOnClickListener { openCategory("Books") }
        findViewById<MaterialCardView>(R.id.cardArt).setOnClickListener { openCategory("Art Pieces") }
        findViewById<MaterialCardView>(R.id.cardClothes).setOnClickListener { openCategory("Clothes") }
        findViewById<MaterialCardView>(R.id.cardJewelry).setOnClickListener { openCategory("Jewelry") }
        findViewById<MaterialCardView>(R.id.cardFurniture).setOnClickListener { openCategory("Furniture") }

        setupFooterNavigation()
    }

    private fun handleSearchResult(item: SearchItem) {
        when (item.type) {
            "CATEGORY" -> openCategory(item.title)
            "NAV" -> {
                when (item.title) {
                    "Sell Item" -> startActivity(Intent(this, SellItemActivity::class.java))
                    "User Profile" -> startActivity(Intent(this, ProfileActivity::class.java))
                    "Auction Details", "Live Auction", "Trending Auctions" -> startActivity(Intent(this, AuctionDetailActivity::class.java))
                    "Notifications" -> startActivity(Intent(this, NotificationActivity::class.java))
                    "Home" -> { /* Already here */ }
                }
            }
        }
    }

    private fun openCategory(category: String) {
        val intent = Intent(this, AuctionDetailActivity::class.java)
        intent.putExtra("CATEGORY_NAME", category)
        startActivity(intent)
    }

    private fun setupFooterNavigation() {
        findViewById<LinearLayout>(R.id.nav_home).setOnClickListener { /* Already Home */ }
        findViewById<LinearLayout>(R.id.nav_search).setOnClickListener {
            findViewById<SearchView>(R.id.SearchView).requestFocus()
            findViewById<SearchView>(R.id.SearchView).isIconified = false
        }
        findViewById<LinearLayout>(R.id.nav_details).setOnClickListener {
            startActivity(Intent(this, AuctionDetailActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.nav_sell).setOnClickListener {
            startActivity(Intent(this, SellItemActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.nav_profile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }
    fun loadInterstitialAd() {
        val adRequest = AdRequest.Builder().build()

        InterstitialAd.load(
            this,
            "ca-app-pub-3940256099942544/1033173712", // Test ID
            adRequest,
            object : InterstitialAdLoadCallback() {

                override fun onAdLoaded(ad: InterstitialAd) {
                    mInterstitialAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    mInterstitialAd = null
                }
            }
        )
    }
    //Show Interstitial ad
    fun showInterstitialAd() {
        if (mInterstitialAd != null) {
            mInterstitialAd?.show(this)
        }
    }

}
