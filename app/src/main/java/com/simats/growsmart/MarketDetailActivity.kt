package com.simats.growsmart

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MarketDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_market_detail)

        val cropName = intent.getStringExtra("CROP_NAME") ?: "Tomato"
        findViewById<TextView>(R.id.tvCropName).text = cropName
        
        findViewById<View>(R.id.toolbar).setOnClickListener {
            finish()
        }
    }
}
