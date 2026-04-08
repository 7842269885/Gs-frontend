package com.simats.growsmart.data.models

data class User(
    val id: String,
    val name: String,
    val email: String,
    val location: String,
    val gardenType: String,
    val spaceSize: String,
    val phone: String? = null,
    val experienceLevel: String? = "Beginner",
    val primaryInterest: String? = null
)

data class Crop(
    val id: String,
    val name: String,
    val growthStage: String,
    val healthStatus: String,
    val waterStatus: String,
    val progress: Int, // 0 to 100
    val dayCount: Int,
    val difficulty: String,
    val growthDuration: String,
    val spaceRequirement: String,
    val waterRequirement: String
)

data class Weather(
    val temperature: String,
    val humidity: String,
    val windSpeed: String,
    val condition: String,
    val advice: String
)

data class MarketTrend(
    val cropName: String,
    val price: String,
    val trend: String, // "up" or "down"
    val percentageChange: String
)

data class DiseaseDetection(
    val diseaseName: String,
    val confidence: Double,
    val treatmentAdvice: String,
    val treatmentSteps: List<String>
)

data class PlantGuide(
    val id: String,
    val name: String,
    val scientificName: String,
    val category: String, // "Vegetable", "Flower", etc.
    val difficulty: String,
    val growthDuration: String,
    val waterRequirement: String,
    val wateringTime: String,
    val sunlight: String,
    val placement: String,
    val soilPrep: String,
    val plantingGuide: String,
    val irrigationGuide: String,
    val harvestGuide: String,
    val careTips: String,
    val wateringLevel: String = "Medium",
    val sunlightLevel: String = "Full Sun",
    val imageResId: Int = 0
)

data class PlantCareInfo(
    val plantName: String,
    val scientificName: String,
    val plantType: String, // Indoor/Outdoor/Vegetable/Herb
    val watering: String,
    val sunlight: String,
    val soil: String,
    val temperature: String,
    val fertilizer: String,
    val commonProblems: String,
    val pests: String,
    val benefits: String,
    val careTips: String,
    val imageResId: Int = 0
)

data class Reminder(
    val id: String,
    val plantId: String? = null,
    val title: String,
    val message: String,
    val type: String, // "WATER", "FERTILIZE", "HARVEST"
    val scheduledTime: String,
    val repeatOption: String = "None", // None, Daily, Weekly
    val status: String = "Pending" // Pending, Done
)

data class Notification(
    val id: String,
    val title: String,
    val message: String,
    val time: String,
    val type: String, // "WATER", "FERTILIZE", "ALERT"
    val status: String = "Unread" // Unread, Read
)
