package com.simats.growsmart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.simats.growsmart.data.repo.MockRepository
import java.text.SimpleDateFormat
import java.util.*

class WeatherActivity : AppCompatActivity() {
    private val repo = MockRepository.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_weather)

        val weather = repo.getWeatherData()
        
        // Setup simple header logic
        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        // Bind main data
        findViewById<TextView>(R.id.tvMainTemp).text = weather.temperature
        findViewById<TextView>(R.id.tvWindValue).text = weather.windSpeed
        
        // Static date for parity with screenshot
        findViewById<TextView>(R.id.tvDayName).text = "Saturday"
        findViewById<TextView>(R.id.tvDate).text = "14 Mar, 2026"
        findViewById<TextView>(R.id.tvTimeNow).text = "Today, 12:00 PM"

        populateForecastTable()
    }

    private fun populateForecastTable() {
        val container = findViewById<LinearLayout>(R.id.forecastTableContainer)
        val inflater = LayoutInflater.from(this)
        
        val times = listOf("12:00 AM", "1:00 AM", "2:00 AM", "3:00 AM", "4:00 AM", "5:00 AM", "6:00 AM")
        val temps = listOf("26.3°C", "25.9°C", "25.7°C", "25.5°C", "25.2°C", "25.0°C", "24.8°C")
        val rains = listOf("0mm", "0mm", "0mm", "0mm", "0mm", "0mm", "0mm")
        val winds = listOf("2.5km/h", "1.7km/h", "1.9km/h", "2.1km/h", "2.0km/h", "1.8km/h", "1.6km/h")

        for (i in times.indices) {
            val row = inflater.inflate(R.layout.item_weather_table_row, container, false)
            
            // Alternate background colors (Zebra stripes)
            if (i % 2 != 0) {
                row.setBackgroundColor(android.graphics.Color.parseColor("#F1F3F4"))
            }

            row.findViewById<TextView>(R.id.tvRowTime).text = times[i]
            row.findViewById<TextView>(R.id.tvRowTemp).text = temps[i]
            row.findViewById<TextView>(R.id.tvRowRain).text = rains[i]
            row.findViewById<TextView>(R.id.tvRowWind).text = winds[i]
            
            container.addView(row)
        }
    }
}
