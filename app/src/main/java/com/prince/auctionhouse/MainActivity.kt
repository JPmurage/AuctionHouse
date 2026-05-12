package com.prince.auctionhouse

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        val mainLayout = findViewById<android.view.View>(R.id.main)
        val titleText = findViewById<TextView>(R.id.title)
        
        ViewCompat.setOnApplyWindowInsetsListener(mainLayout) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Black and Green Hue Animation
        val colorBlack = Color.BLACK
        val colorGreen = ContextCompat.getColor(this, R.color.green_hue)
        
        val colorAnimation = ValueAnimator.ofObject(ArgbEvaluator(), colorBlack, colorGreen)
        colorAnimation.duration = 3000 // 3 seconds
        colorAnimation.repeatCount = ValueAnimator.INFINITE
        colorAnimation.repeatMode = ValueAnimator.REVERSE
        
        val evaluator = ArgbEvaluator()
        
        colorAnimation.addUpdateListener { animator ->
            val fraction = animator.animatedFraction
            val bgColor = animator.animatedValue as Int
            val textColor = evaluator.evaluate(fraction, colorGreen, colorBlack) as Int
            
            mainLayout.setBackgroundColor(bgColor)
            titleText.setTextColor(textColor)
        }
        colorAnimation.start()

        // User Icon Click Listener
        val userIcon = findViewById<ImageView>(R.id.useric)
        userIcon.setOnClickListener { view ->
            val popup = PopupMenu(this, view)
            popup.menu.add("Log In")
            popup.menu.add("Register")
            
            popup.setOnMenuItemClickListener { item ->
                when (item.title) {
                    "Log In" -> {
                        val intent = Intent(this, LoginActivity::class.java)
                        startActivity(intent)
                        true
                    }
                    "Register" -> {
                        val intent = Intent(this, RegisterActivity::class.java)
                        startActivity(intent)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }
}
