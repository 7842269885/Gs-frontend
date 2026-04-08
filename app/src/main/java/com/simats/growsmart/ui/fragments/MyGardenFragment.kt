package com.simats.growsmart.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.simats.growsmart.R
import com.simats.growsmart.CultivationGuideActivity
import com.simats.growsmart.AddPlantActivity
import com.simats.growsmart.data.repo.ApiRepository
import com.simats.growsmart.data.repo.SessionManager
import com.simats.growsmart.data.remote.*
import kotlinx.coroutines.*
import android.content.Intent

class MyGardenFragment : Fragment() {

    private lateinit var sessionManager: SessionManager
    private val apiRepo = ApiRepository()
    
    private lateinit var layoutContent: View
    private lateinit var layoutLoading: View
    private lateinit var layoutError: View
    
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_my_garden, container, false)
        
        sessionManager = SessionManager(requireContext())
        
        layoutContent = view.findViewById(R.id.layoutContent)
        layoutLoading = view.findViewById(R.id.layoutLoading)
        layoutError = view.findViewById(R.id.layoutError)
        
        view.findViewById<View>(R.id.btnRetry).setOnClickListener { loadDashboard() }
        
        view.findViewById<View>(R.id.btnBack).setOnClickListener {
            (activity as? com.simats.growsmart.MainActivity)?.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation)?.selectedItemId = R.id.nav_home
        }

        val navigateToAddPlant = {
            startActivity(Intent(context, AddPlantActivity::class.java))
        }
        
        view.findViewById<View>(R.id.btnAddPlant).setOnClickListener { navigateToAddPlant() }
        view.findViewById<Button>(R.id.btnAddPlantEmpty).setOnClickListener { navigateToAddPlant() }

        loadDashboard()
        
        return view
    }

    override fun onResume() {
        super.onResume()
        loadDashboard()
    }

    private fun loadDashboard() {
        val userId = sessionManager.getUserId()
        if (userId == -1) return

        showLoading()

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Fetch everything in parallel
                val profileDeffered = async { apiRepo.getProfile(userId) }
                val summaryDeffered = async { apiRepo.getGardenSummary(userId) }
                val plantsDeffered = async { apiRepo.getUserPlants(userId) }
                val tasksDeffered = async { apiRepo.getTodayTasks(userId) }
                val recommendationsDeffered = async { apiRepo.getRecommendations(userId) }
                val weatherDeffered = async { apiRepo.getWeather() }
                val tipsDeffered = async { apiRepo.getTips() }

                val profileResult = profileDeffered.await()
                val summaryResult = summaryDeffered.await()
                val plantsResult = plantsDeffered.await()
                val tasksResult = tasksDeffered.await()
                val recommendationsResult = recommendationsDeffered.await()
                val weatherResult = weatherDeffered.await()
                val tipsResult = tipsDeffered.await()

                if (profileResult.isSuccess || summaryResult.isSuccess) {
                    showContent()
                    updateHeader(profileResult.getOrNull())
                    updateSummary(summaryResult.getOrNull())
                    updatePlants(plantsResult.getOrNull())
                    updateTasks(tasksResult.getOrNull())
                    updateRecommendations(recommendationsResult.getOrNull())
                    updateWeather(weatherResult.getOrNull())
                    updateTips(tipsResult.getOrNull())
                } else {
                    showError()
                    android.widget.Toast.makeText(context, "API Error (User $userId): Summary Success=${summaryResult.isSuccess}", android.widget.Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                showError()
                android.widget.Toast.makeText(context, "Fragment Error: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun updateHeader(profile: ProfileDto?) {
        val name = sessionManager.getUserName()
        view?.findViewById<TextView>(R.id.tvGreeting)?.text = "Hi, $name 🌱"
        
        val subtitle = if (profile == null || profile.userType.isBlank()) {
            "Welcome! Start building your garden 🌱"
        } else {
            "Expert advice for your ${profile.userType} space."
        }
        view?.findViewById<TextView>(R.id.tvSubtitle)?.text = subtitle
    }

    private fun updateSummary(summary: GardenSummaryDto?) {
        view?.findViewById<TextView>(R.id.tvTotalPlants)?.text = summary?.totalPlants?.toString() ?: "0"
        view?.findViewById<TextView>(R.id.tvHealthyPlants)?.text = summary?.healthyPlants?.toString() ?: "0"
        view?.findViewById<TextView>(R.id.tvNeedsAttention)?.text = summary?.needsAttention?.toString() ?: "0"
    }

    private fun updateWeather(weather: WeatherDto?) {
        val cardWeather = view?.findViewById<View>(R.id.cardWeather)
        if (weather != null) {
            cardWeather?.visibility = View.VISIBLE
            view?.findViewById<TextView>(R.id.tvWeatherInfo)?.text = "${weather.temperature}°C ${weather.icon}"
            view?.findViewById<TextView>(R.id.tvWeatherSuggestion)?.text = weather.message
        } else {
            cardWeather?.visibility = View.GONE
        }
    }

    private fun updatePlants(plants: List<PlantDto>?) {
        val container = view?.findViewById<LinearLayout>(R.id.containerPlants) ?: return
        val emptyState = view?.findViewById<View>(R.id.emptyStatePlants)
        container.removeAllViews()

        if (plants.isNullOrEmpty()) {
            emptyState?.visibility = View.VISIBLE
        } else {
            emptyState?.visibility = View.GONE
            for (plant in plants) {
                val card = layoutInflater.inflate(R.layout.item_plant_dashboard, container, false)
                card.findViewById<TextView>(R.id.tvPlantName).text = plant.name
                card.findViewById<TextView>(R.id.tvPlantStatus).text = plant.healthStatus
                card.findViewById<TextView>(R.id.tvPlantStage).text = "Growing" // Placeholder
                
                card.setOnClickListener {
                    val intent = Intent(context, CultivationGuideActivity::class.java)
                    intent.putExtra("CROP_NAME", plant.name)
                    startActivity(intent)
                }
                container.addView(card)
            }
        }
    }

    private fun updateTasks(tasks: List<GardenTaskDto>?) {
        val container = view?.findViewById<LinearLayout>(R.id.containerTasks) ?: return
        val noTasks = view?.findViewById<View>(R.id.tvNoTasks)
        container.removeAllViews()

        if (tasks.isNullOrEmpty()) {
            noTasks?.visibility = View.VISIBLE
        } else {
            noTasks?.visibility = View.GONE
            for (task in tasks) {
                val item = layoutInflater.inflate(R.layout.item_task_dashboard, container, false)
                item.findViewById<TextView>(R.id.tvTaskTitle).text = task.title
                item.findViewById<TextView>(R.id.tvTaskTime).text = task.time
                
                item.findViewById<CheckBox>(R.id.cbDone).setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        viewLifecycleOwner.lifecycleScope.launch {
                            val result = apiRepo.completeTask(task.id, task.type)
                            if (result.isSuccess) {
                                loadDashboard()
                            } else {
                                item.findViewById<CheckBox>(R.id.cbDone).isChecked = false
                                Toast.makeText(context, "Failed: ${result.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
                container.addView(item)
            }
        }
    }

    private fun updateRecommendations(recs: List<RecommendationDto>?) {
        val container = view?.findViewById<LinearLayout>(R.id.containerRecommendations) ?: return
        container.removeAllViews()

        recs?.forEach { rec ->
            val card = layoutInflater.inflate(R.layout.item_recommendation_dashboard, container, false)
            card.findViewById<TextView>(R.id.tvRecName).text = rec.name
            card.findViewById<TextView>(R.id.tvRecDesc).text = rec.description
            
            val chipGroup = card.findViewById<com.google.android.material.chip.ChipGroup>(R.id.cgTags)
            rec.tags.forEach { tag ->
                val chip = com.google.android.material.chip.Chip(requireContext())
                chip.text = tag
                chip.textSize = 10f
                chipGroup.addView(chip)
            }

            card.findViewById<Button>(R.id.btnAction).setOnClickListener {
                val intent = Intent(context, CultivationGuideActivity::class.java)
                intent.putExtra("CROP_NAME", rec.name)
                startActivity(intent)
            }
            container.addView(card)
        }
    }

    private fun updateTips(tips: List<TipDto>?) {
        val container = view?.findViewById<LinearLayout>(R.id.containerTips) ?: return
        container.removeAllViews()

        tips?.forEach { tip ->
            val card = layoutInflater.inflate(R.layout.item_tip_dashboard, container, false)
            card.findViewById<TextView>(R.id.tvTipTitle).text = tip.title
            card.findViewById<TextView>(R.id.tvTipDesc).text = tip.description
            container.addView(card)
        }
    }

    private fun showLoading() {
        layoutLoading.visibility = View.VISIBLE
        layoutContent.visibility = View.GONE
        layoutError.visibility = View.GONE
    }

    private fun showContent() {
        layoutLoading.visibility = View.GONE
        layoutContent.visibility = View.VISIBLE
        layoutError.visibility = View.GONE
    }

    private fun showError() {
        layoutLoading.visibility = View.GONE
        layoutContent.visibility = View.GONE
        layoutError.visibility = View.VISIBLE
    }
}
