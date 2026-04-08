package com.simats.growsmart.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.simats.growsmart.R
import com.simats.growsmart.data.repo.ApiRepository
import com.simats.growsmart.data.repo.SessionManager
import com.simats.growsmart.MainActivity
import com.simats.growsmart.NotificationActivity
import com.simats.growsmart.PlantHealthScannerActivity
import com.simats.growsmart.GrowthTrackerActivity
import com.simats.growsmart.SpaceAnalysisActivity
import com.simats.growsmart.CropRecommendationActivity
import com.simats.growsmart.CultivationGuideActivity
import com.simats.growsmart.PlantCareGuideActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.facebook.shimmer.ShimmerFrameLayout
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.*
import java.util.Calendar

class HomeFragment : Fragment() {
    private lateinit var sessionManager: SessionManager
    private val apiRepo = ApiRepository()
    
    // UI References
    private var swipeRefresh: SwipeRefreshLayout? = null
    private var shimmerTodayTasks: ShimmerFrameLayout? = null
    private var shimmerInsights: ShimmerFrameLayout? = null
    private var layoutError: View? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_home, container, false)
        sessionManager = SessionManager(requireContext())
        
        setupViews(root)
        setupClickListeners(root)
        
        loadDashboardData()
        
        return root
    }

    private fun setupViews(root: View) {
        swipeRefresh = root.findViewById(R.id.swipeRefreshHome)
        shimmerTodayTasks = root.findViewById(R.id.shimmerTodayTasks)
        shimmerInsights = root.findViewById(R.id.shimmerInsights)
        layoutError = root.findViewById(R.id.layoutError)

        swipeRefresh?.setOnRefreshListener {
            loadDashboardData()
        }

        root.findViewById<View>(R.id.btnRetry)?.setOnClickListener {
            layoutError?.visibility = View.GONE
            loadDashboardData()
        }
    }

    private fun setupClickListeners(root: View) {
        root.findViewById<View>(R.id.cardProfile)?.setOnClickListener {
            (activity as? MainActivity)?.findViewById<BottomNavigationView>(R.id.bottomNavigation)?.selectedItemId = R.id.nav_profile
        }

        root.findViewById<View>(R.id.flNotifications)?.setOnClickListener {
            startActivity(Intent(context, NotificationActivity::class.java))
        }


        // Features
        root.findViewById<View>(R.id.cardPlantIdentifier)?.setOnClickListener {
            openScanner(PlantHealthScannerActivity.MODE_PLANT_ID)
        }
        root.findViewById<View>(R.id.cardHealthScanner)?.setOnClickListener {
            openScanner(PlantHealthScannerActivity.MODE_HEALTH_SCAN)
        }
        root.findViewById<View>(R.id.cardMyGarden)?.setOnClickListener {
            startActivity(Intent(context, GrowthTrackerActivity::class.java))
        }
        root.findViewById<View>(R.id.cardGardenPlanner)?.setOnClickListener {
            startActivity(Intent(context, SpaceAnalysisActivity::class.java))
        }
        root.findViewById<View>(R.id.cardPlantRecommendations)?.setOnClickListener {
            val intent = Intent(context, CropRecommendationActivity::class.java)
            intent.putExtra("SOIL_TYPE", "Loamy")
            intent.putExtra("LAND_SIZE", "200 sq. ft.")
            startActivity(intent)
        }
        root.findViewById<View>(R.id.cardCultivationGuide)?.setOnClickListener {
            startActivity(Intent(context, CultivationGuideActivity::class.java))
        }
        root.findViewById<View>(R.id.cardCareGuide)?.setOnClickListener {
            startActivity(Intent(context, PlantCareGuideActivity::class.java))
        }
    }

    private fun openScanner(mode: String) {
        val intent = Intent(context, PlantHealthScannerActivity::class.java)
        intent.putExtra(PlantHealthScannerActivity.EXTRA_SCAN_MODE, mode)
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        loadDashboardData(isSilent = true)
    }

    private fun loadDashboardData(isSilent: Boolean = false) {
        val userId = sessionManager.getUserId()
        if (userId == -1) return

        if (!isSilent) {
            startAllShimmers()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Fetch everything in parallel
                val profileDef = async { apiRepo.getProfile(userId) }
                val summaryDef = async { apiRepo.getGardenSummary(userId) }
                val weatherDef = async { apiRepo.getWeather() }
                val todayDef = async { apiRepo.getTodayTasks(userId) }
                val insightsDef = async { apiRepo.getGardenInsights() }
                val unreadDef = async { apiRepo.getUnreadNotificationsCount(userId) }

                // Wait for all
                val profile = profileDef.await().getOrNull()
                val summary = summaryDef.await().getOrNull()
                val weather = weatherDef.await().getOrNull()
                val today = todayDef.await().getOrNull()
                val insights = insightsDef.await().getOrNull()
                val unreadCount = unreadDef.await().getOrNull() ?: 0

                // Update UI on Main thread
                updateHeader(profile, summary, weather, unreadCount)
                updateTodayTasks(today)
                updateInsights(insights)
                
                swipeRefresh?.isRefreshing = false
                stopAllShimmers()
                updateLastUpdated()
                layoutError?.visibility = View.GONE
            } catch (e: Exception) {
                e.printStackTrace()
                swipeRefresh?.isRefreshing = false
                stopAllShimmers()
                if (!isSilent) {
                    layoutError?.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun updateHeader(profile: com.simats.growsmart.data.remote.ProfileDto?, 
                             summary: com.simats.growsmart.data.remote.GardenSummaryDto?, 
                             weather: com.simats.growsmart.data.remote.WeatherDto?,
                             unreadCount: Int) {
        val root = view ?: return
        
        // Greeting & Name
        val rawName = sessionManager.getUserName()
        val firstName = rawName.split(" ").firstOrNull() ?: "Gardener"
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        
        val greeting = when (hour) {
            in 5..11 -> "Good Morning,"
            in 12..16 -> "Good Afternoon,"
            in 17..21 -> "Good Evening,"
            else -> "Good Night,"
        }
        
        root.findViewById<TextView>(R.id.tvGreetingLabel).text = greeting
        root.findViewById<TextView>(R.id.tvUsername).text = firstName
        
        val iconRes = if (hour in 5..17) R.drawable.ic_sun else R.drawable.ic_moon
        root.findViewById<android.widget.ImageView>(R.id.ivGreetingIcon).setImageResource(iconRes)

        // Notification Badge
        root.findViewById<View>(R.id.viewNotificationDot).visibility = if (unreadCount > 0) View.VISIBLE else View.GONE

        // Smart Message
        val smartMessage = if (summary?.needsAttention ?: 0 > 0) {
            "${summary?.needsAttention} plants need attention ⚠"
        } else {
            "Your garden is healthy today! ✨"
        }
        root.findViewById<TextView>(R.id.tvSmartMessage).text = smartMessage

        // Stats
        root.findViewById<TextView>(R.id.tvStatPlants).text = "🌱 ${summary?.totalPlants ?: 0} Plants"
        root.findViewById<TextView>(R.id.tvStatCare).text = "⚠ ${summary?.needsAttention ?: 0} Needs Care"
        
        weather?.let {
            root.findViewById<TextView>(R.id.tvStatWeather).text = "${it.icon} ${it.temperature}°C"
        }
    }


    private fun updateTodayTasks(tasks: List<com.simats.growsmart.data.remote.GardenTaskDto>?) {
        val container = view?.findViewById<ViewGroup>(R.id.containerTodayTasks) ?: return
        val emptyState = view?.findViewById<View>(R.id.tvAllSetToday)
        container.removeAllViews()

        if (tasks.isNullOrEmpty()) {
            emptyState?.visibility = View.VISIBLE
        } else {
            emptyState?.visibility = View.GONE
            tasks.take(3).forEach { task ->
                val card = layoutInflater.inflate(R.layout.item_task_dashboard, container, false)
                card.findViewById<TextView>(R.id.tvTaskTitle).text = task.title
                card.findViewById<TextView>(R.id.tvTaskTime).text = task.time
                card.findViewById<android.widget.CheckBox>(R.id.cbDone).setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) handleTaskCompletion(task.id, task.type)
                }
                container.addView(card)
            }
        }
    }

    private fun updateInsights(insights: List<String>?) {
        val rv = view?.findViewById<RecyclerView>(R.id.rvInsights) ?: return
        if (insights.isNullOrEmpty()) {
            shimmerInsights?.visibility = View.GONE
            return
        }
        
        rv.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        rv.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val v = LayoutInflater.from(parent.context).inflate(R.layout.item_insight_card, parent, false)
                return object : RecyclerView.ViewHolder(v) {}
            }
            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                holder.itemView.findViewById<TextView>(R.id.tvInsightText).text = insights[position]
            }
            override fun getItemCount() = insights.size
        }
    }

    private fun handleTaskCompletion(taskId: Int, type: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            if (apiRepo.completeTask(taskId, type).isSuccess) {
                loadDashboardData(isSilent = true)
            }
        }
    }

    private fun startAllShimmers() {
        shimmerTodayTasks?.startShimmer()
        shimmerInsights?.startShimmer()
        shimmerTodayTasks?.visibility = View.VISIBLE
        shimmerInsights?.visibility = View.VISIBLE
    }

    private fun stopAllShimmers() {
        shimmerTodayTasks?.stopShimmer()
        shimmerInsights?.stopShimmer()
        shimmerTodayTasks?.hideShimmer()
        shimmerInsights?.hideShimmer()
    }

    private fun updateLastUpdated() {
        val time = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
        view?.findViewById<TextView>(R.id.tvLastUpdated)?.text = "Last updated: $time"
    }
}
