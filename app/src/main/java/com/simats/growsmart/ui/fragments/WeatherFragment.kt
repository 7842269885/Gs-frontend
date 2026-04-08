package com.simats.growsmart.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.simats.growsmart.R
import com.simats.growsmart.data.remote.*
import com.simats.growsmart.data.repo.ApiRepository
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*

class WeatherFragment : Fragment() {
    private val apiRepo = ApiRepository()
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var tvLastUpdated: TextView
    private lateinit var hourlyContainer: LinearLayout
    private lateinit var impactContainer: LinearLayout
    private lateinit var forecastContainer: LinearLayout
    private lateinit var alertContainer: LinearLayout
    
    private var refreshJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_weather, container, false)
        
        setupViews(view)
        loadWeatherData()
        startAutoRefresh()
        
        return view
    }

    private fun setupViews(view: View) {
        swipeRefresh = view.findViewById(R.id.swipeRefresh)
        tvLastUpdated = view.findViewById(R.id.tvLastUpdated)
        hourlyContainer = view.findViewById(R.id.hourlyContainer)
        impactContainer = view.findViewById(R.id.impactContainer)
        forecastContainer = view.findViewById(R.id.forecastContainer)
        alertContainer = view.findViewById(R.id.alertContainer)

        swipeRefresh.setOnRefreshListener {
            loadWeatherData()
        }

        view.findViewById<View>(R.id.btnBack).setOnClickListener {
            (activity as? com.simats.growsmart.MainActivity)?.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation)?.selectedItemId = R.id.nav_home
        }
    }

    private fun loadWeatherData() {
        swipeRefresh.isRefreshing = true
        
        lifecycleScope.launch {
            val currentDeferred = async { apiRepo.getCurrentWeather() }
            val hourlyDeferred = async { apiRepo.getHourlyForecast() }
            val impactDeferred = async { apiRepo.getWeatherImpact() }
            val alertsDeferred = async { apiRepo.getWeatherAlerts() }
            val forecastDeferred = async { apiRepo.get7DayForecast() }

            updateUI(
                currentDeferred.await(),
                hourlyDeferred.await(),
                impactDeferred.await(),
                alertsDeferred.await(),
                forecastDeferred.await()
            )
            
            swipeRefresh.isRefreshing = false
            updateLastUpdatedTimestamp()
        }
    }

    private fun updateUI(
        current: Result<WeatherDto>,
        hourly: Result<List<HourlyForecastDto>>,
        impact: Result<List<WeatherImpactDto>>,
        alerts: Result<List<WeatherAlertDto>>,
        forecast: Result<List<DailyForecastDto>>
    ) {
        // 1. Current Weather
        current.onSuccess { weather ->
            val root = view ?: return@onSuccess
            root.findViewById<TextView>(R.id.tvTempDetail)?.text = "${weather.temperature}"
            root.findViewById<TextView>(R.id.tvCondition)?.text = weather.message
            
            // New detailed stats
            root.findViewById<TextView>(R.id.tvHumidity)?.text = "${weather.humidity}%"
            root.findViewById<TextView>(R.id.tvWind)?.text = weather.wind
            root.findViewById<TextView>(R.id.tvUVIndex)?.text = weather.uvIndex
            
            val iconRes = when {
                weather.message.contains("sun", true) || weather.message.contains("Heat", true) -> R.drawable.ic_sun
                weather.message.contains("rain", true) -> R.drawable.ic_water
                weather.message.contains("cloud", true) -> R.drawable.ic_weather
                else -> R.drawable.ic_sun
            }
            root.findViewById<ImageView>(R.id.ivMainCondition)?.setImageResource(iconRes)
        }

        // 2. Alerts
        alertContainer.removeAllViews()
        alerts.onSuccess { list ->
            list.forEach { renderAlert(it) }
        }

        // 3. Hourly (Show real backend results)
        hourlyContainer.removeAllViews()
        hourly.onSuccess { list ->
            list.forEach { renderHourlyItem(it) }
        }

        // 4. Impacts
        impactContainer.removeAllViews()
        impact.onSuccess { list ->
            list.forEach { renderImpactItem(it) }
        }

        // 5. Forecast (Show real 7-day results from backend)
        forecastContainer.removeAllViews()
        forecast.onSuccess { list ->
            list.forEach { renderForecastItem(it) }
        }
    }


    private fun getFallbackAlerts() = listOf<WeatherAlertDto>() // Usually empty is fine for alerts

    private fun getFallbackHourly() = listOf(
        HourlyForecastDto("10 PM", 26, 5, "sunny"),
        HourlyForecastDto("11 PM", 25, 2, "sunny"),
        HourlyForecastDto("12 AM", 24, 0, "clear"),
        HourlyForecastDto("01 AM", 23, 0, "clear"),
        HourlyForecastDto("02 AM", 22, 0, "clear"),
        HourlyForecastDto("03 AM", 22, 0, "clear")
    )

    private fun getFallbackImpacts() = listOf(
        WeatherImpactDto(1, "High UV Index", "Apply mulch to retain soil moisture", "Medium"),
        WeatherImpactDto(2, "Low Humidity", "Mist your tropical plants today", "Low")
    )

    private fun getFallbackForecast() = listOf(
        DailyForecastDto("Tomorrow", 29, "Sunny", "sunny", "Early morning watering"),
        DailyForecastDto("Monday", 30, "Clear", "sunny", "Check soil moisture"),
        DailyForecastDto("Tuesday", 28, "Partly Cloudy", "cloudy", "Good for fertilizing"),
        DailyForecastDto("Wednesday", 26, "Showers", "rain", "Skip outdoor watering"),
        DailyForecastDto("Thursday", 27, "Cloudy", "cloudy", "Monitor for pests")
    )

    private fun renderAlert(alert: WeatherAlertDto) {
        val item = layoutInflater.inflate(R.layout.item_weather_impact, alertContainer, false)
        item.findViewById<TextView>(R.id.tvImpactCondition).text = alert.type
        item.findViewById<TextView>(R.id.tvImpactAction).text = alert.message
        item.findViewById<TextView>(R.id.tvRiskLevel).text = alert.severity
        // Distinguish alert style if needed
        alertContainer.addView(item)
    }

    private fun renderHourlyItem(hour: HourlyForecastDto) {
        val item = layoutInflater.inflate(R.layout.item_weather_hourly, hourlyContainer, false)
        item.findViewById<TextView>(R.id.tvHour).text = hour.time
        item.findViewById<TextView>(R.id.tvHourTemp).text = "${hour.temperature}°"
        item.findViewById<TextView>(R.id.tvRainProb).text = "${hour.rainProbability}%"
        
        val icon = hour.icon ?: "sunny"
        val iconRes = when (icon.lowercase()) {
            "rain", "showers" -> R.drawable.ic_water
            "cloudy", "partial" -> R.drawable.ic_weather
            else -> R.drawable.ic_sun
        }
        item.findViewById<ImageView>(R.id.ivHourIcon).setImageResource(iconRes)
        
        hourlyContainer.addView(item)
    }

    private fun renderImpactItem(impact: WeatherImpactDto) {
        val item = layoutInflater.inflate(R.layout.item_weather_impact, impactContainer, false)
        val tvRisk = item.findViewById<TextView>(R.id.tvRiskLevel)
        
        item.findViewById<TextView>(R.id.tvImpactCondition).text = impact.condition
        item.findViewById<TextView>(R.id.tvImpactAction).text = impact.action
        tvRisk.text = impact.riskLevel
        
        val riskBg = when (impact.riskLevel.lowercase()) {
            "high" -> R.drawable.bg_risk_high
            "medium" -> R.drawable.bg_risk_medium
            "low" -> R.drawable.bg_risk_low
            else -> R.drawable.bg_risk_low
        }
        tvRisk.setBackgroundResource(riskBg)
        
        val condition = impact.condition ?: "unknown"
        val iconRes = when (condition.lowercase()) {
            "heat", "uv" -> R.drawable.ic_sun
            "humidity" -> R.drawable.ic_water
            else -> R.drawable.ic_sparkles
        }
        item.findViewById<ImageView>(R.id.ivImpactIcon).setImageResource(iconRes)
        
        impactContainer.addView(item)
    }


    private fun renderForecastItem(day: DailyForecastDto) {
        val item = layoutInflater.inflate(R.layout.item_weather_forecast, forecastContainer, false)
        item.findViewById<TextView>(R.id.tvDayName).text = day.day
        item.findViewById<TextView>(R.id.tvDayTemp).text = "${day.temperature}°"
        item.findViewById<TextView>(R.id.tvDayAdvice).text = day.advice
        
        val icon = day.icon ?: "sunny"
        val iconRes = when (icon.lowercase()) {
            "rain", "showers" -> R.drawable.ic_water
            "cloudy" -> R.drawable.ic_weather
            else -> R.drawable.ic_sun
        }
        item.findViewById<ImageView>(R.id.ivDayIcon).setImageResource(iconRes)
        
        forecastContainer.addView(item)
    }

    private fun startAutoRefresh() {
        refreshJob?.cancel()
        refreshJob = lifecycleScope.launch {
            while (isActive) {
                delay(5 * 60 * 1000) // 5 minutes
                loadWeatherData()
            }
        }
    }

    private fun updateLastUpdatedTimestamp() {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        val time = sdf.format(Date())
        tvLastUpdated.text = "Live ● Updated at $time"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        refreshJob?.cancel()
    }
}
