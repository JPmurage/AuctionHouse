package com.prince.auctionhouse

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

data class Bid(val user: String, val amount: Double, val timestamp: Long)

class BidActivity : AppCompatActivity() {

    private lateinit var tvHighestBid: TextView
    private lateinit var tvHighestBidder: TextView
    private lateinit var etBidAmount: EditText
    private lateinit var btnSubmitBid: Button
    private lateinit var rvBids: RecyclerView
    private lateinit var tvBidTimer: TextView

    private val bidList = mutableListOf<Bid>()
    private lateinit var adapter: BidAdapter
    private var currentCategory: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        // 🌓 Load Global Theme
        val prefsTheme = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val isDarkMode = prefsTheme.getBoolean("isDarkMode", true)
        AppCompatDelegate.setDefaultNightMode(
            if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_bid)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvHighestBid = findViewById(R.id.tvHighestBid)
        tvHighestBidder = findViewById(R.id.tvHighestBidder)
        etBidAmount = findViewById(R.id.etBidAmount)
        btnSubmitBid = findViewById(R.id.btnSubmitBid)
        rvBids = findViewById(R.id.rvBids)
        tvBidTimer = findViewById(R.id.tvBidTimer)

        currentCategory = intent.getStringExtra("CATEGORY_NAME")

        adapter = BidAdapter(bidList)
        rvBids.layoutManager = LinearLayoutManager(this)
        rvBids.adapter = adapter

        val prefs = getSharedPreferences("AuctionPrefs", Context.MODE_PRIVATE)
        val savedHighestBid = prefs.getFloat("HighestBid_$currentCategory", 0.0f).toDouble()
        if (savedHighestBid > 0) {
            tvHighestBid.text = String.format(Locale.getDefault(), "$%.2f", savedHighestBid)
            tvHighestBidder.text = "Highest Bidder: Previous User"
        }

        btnSubmitBid.setOnClickListener {
            val amountStr = etBidAmount.text.toString()
            if (amountStr.isNotEmpty()) {
                val amount = amountStr.toDouble()
                val currentHighest = if (bidList.isEmpty()) savedHighestBid else bidList.maxOf { it.amount }

                if (amount > currentHighest) {
                    val newBid = Bid("You", amount, System.currentTimeMillis())
                    bidList.add(0, newBid)
                    adapter.notifyItemInserted(0)
                    rvBids.scrollToPosition(0)
                    updateHighestBid(newBid)
                    
                    prefs.edit().putFloat("HighestBid_$currentCategory", amount.toFloat()).apply()
                    etBidAmount.text.clear()
                    Toast.makeText(this, "Bid Placed Successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Bid must be higher than $${String.format("%.2f", currentHighest)}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Start the Countdown Timer (Set to 30 seconds for easy testing)
        startBidTimer(30000) 

        setupFooterNavigation()
    }

    private fun startBidTimer(millis: Long) {
        object : CountDownTimer(millis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = (millisUntilFinished / 1000) % 60
                val minutes = (millisUntilFinished / (1000 * 60)) % 60
                val hours = (millisUntilFinished / (1000 * 60 * 60)) % 24
                tvBidTimer.text = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
            }

            override fun onFinish() {
                tvBidTimer.text = "00:00:00"
                redirectToPayments()

            }

        }.start()
    }

    private fun redirectToPayments() {
        val prefs = getSharedPreferences("AuctionPrefs", Context.MODE_PRIVATE)
        val highestBid = prefs.getFloat("HighestBid_$currentCategory", 0.0f)
        
        val productName = intent.getStringExtra("PRODUCT_NAME") ?: "$currentCategory Item"
        val productImg = intent.getIntExtra("PRODUCT_IMAGE", 0)

        if (highestBid > 0) {
            val intent = Intent(this, Payments::class.java)
            intent.putExtra("product_name", productName)
            intent.putExtra("product_cost", highestBid.toInt())
            intent.putExtra("product_photo_res", productImg)
            intent.putExtra("product_description", "Congratulations! You won the $currentCategory auction.")
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Auction ended with no bids.", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun updateHighestBid(bid: Bid) {
        tvHighestBid.text = String.format(Locale.getDefault(), "$%.2f", bid.amount)
        tvHighestBidder.text = "Highest Bidder: ${bid.user}"
    }

    private fun setupFooterNavigation() {
        findViewById<LinearLayout>(R.id.nav_home).setOnClickListener { startActivity(Intent(this, HomeActivity::class.java)) }
        findViewById<LinearLayout>(R.id.nav_search).setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.putExtra("FOCUS_SEARCH", true)
            startActivity(intent)
        }
        findViewById<LinearLayout>(R.id.nav_details).setOnClickListener { startActivity(Intent(this, AuctionDetailActivity::class.java)) }
        findViewById<LinearLayout>(R.id.nav_sell).setOnClickListener { startActivity(Intent(this, SellItemActivity::class.java)) }
        findViewById<LinearLayout>(R.id.nav_profile).setOnClickListener { startActivity(Intent(this, ProfileActivity::class.java)) }
    }
}

class BidAdapter(private val bids: List<Bid>) : RecyclerView.Adapter<BidAdapter.ViewHolder>() {
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvUser: TextView = view.findViewById(android.R.id.text1)
        val tvAmount: TextView = view.findViewById(android.R.id.text2)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false)
        return ViewHolder(view)
    }
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bid = bids[position]
        holder.tvUser.text = bid.user
        holder.tvAmount.text = String.format(Locale.getDefault(), "$%.2f", bid.amount)
    }
    override fun getItemCount() = bids.size
}
