package com.simats.growsmart.data.remote

import com.google.gson.annotations.SerializedName

data class UserDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("email") val email: String,
    @SerializedName("passwordHash") val passwordHash: String = "",
    @SerializedName("name") val name: String,
    @SerializedName("createdAt") val createdAt: String = ""
)

data class LoginDto(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class ProfileDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("userId") val userId: Int = 0,
    @SerializedName("userType") val userType: String = "",
    @SerializedName("location") val location: String = "",
    @SerializedName("gardenSize") val gardenSize: String = "",
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("primaryInterest") val primaryInterest: String = "",
    @SerializedName("receiveReminders") val receiveReminders: Boolean = true,
    @SerializedName("receiveWeatherAlerts") val receiveWeatherAlerts: Boolean = true,
    @SerializedName("profileImage") val profileImage: String? = null
)

data class PlantDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("userId") val userId: Int = 0,
    @SerializedName("name") val name: String,
    @SerializedName("species") val species: String = "",
    @SerializedName("category") val category: String = "",
    @SerializedName("waterFrequencyDays") val waterFrequencyDays: Int = 1,
    @SerializedName("sunlightRequirement") val sunlightRequirement: String = "Full Sun",
    @SerializedName("isIndoor") val isIndoor: Boolean = false,
    @SerializedName("healthStatus") val healthStatus: String = "Healthy",
    @SerializedName("datePlanted") val datePlanted: String = ""
)

data class NotificationDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("userId") val userId: Int = 0,
    @SerializedName("title") val title: String,
    @SerializedName("message") val message: String = "",
    @SerializedName("type") val type: String = "Reminder",
    @SerializedName("isRead") val isRead: Boolean = false,
    @SerializedName("createdAt") val createdAt: String = "",
    @SerializedName("dueDate") val dueDate: String? = null
)

data class GardenSummaryDto(
    @SerializedName("totalPlants") val totalPlants: Int,
    @SerializedName("healthyPlants") val healthyPlants: Int,
    @SerializedName("needsAttention") val needsAttention: Int,
    @SerializedName("completedTasksToday") val completedTasksToday: Int
)

data class GardenTaskDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("type") val type: String,
    @SerializedName("time") val time: String,
    @SerializedName("status") val status: String
)

data class RecommendationDto(
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String,
    @SerializedName("tags") val tags: List<String>
)

data class WeatherDto(
    @SerializedName("temperature") val temperature: Int,
    @SerializedName("icon") val icon: String,
    @SerializedName("message") val message: String,
    @SerializedName("humidity") val humidity: Int = 0,
    @SerializedName("wind") val wind: String = "",
    @SerializedName("uvIndex") val uvIndex: String = ""
)

data class TipDto(
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String
)

data class PlantRequest(
    @SerializedName("image") val image: String
)

data class PlantResponse(
    @SerializedName("status") val status: String,
    @SerializedName("commonName") val commonName: String,
    @SerializedName("scientificName") val scientificName: String,
    @SerializedName("confidence") val confidence: Double,
    @SerializedName("description") val description: String,
    @SerializedName("careTips") val careTips: String = "",
    @SerializedName("isPlant") val isPlant: Boolean = true,
    @SerializedName("horticultureSuggestions") val horticultureSuggestions: String? = null
)

data class HourlyForecastDto(
    @SerializedName("time") val time: String,
    @SerializedName("temperature") val temperature: Int,
    @SerializedName("rainProbability") val rainProbability: Int,
    @SerializedName("icon") val icon: String
)

data class WeatherImpactDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("condition") val condition: String,
    @SerializedName("action") val action: String,
    @SerializedName("riskLevel") val riskLevel: String // High, Medium, Low
)

data class WeatherAlertDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("type") val type: String,
    @SerializedName("message") val message: String,
    @SerializedName("severity") val severity: String // Warning, Info
)

data class DailyForecastDto(
    @SerializedName("day") val day: String,
    @SerializedName("temperature") val temperature: Int,
    @SerializedName("condition") val condition: String,
    @SerializedName("icon") val icon: String,
    @SerializedName("advice") val advice: String
)

data class PlantHealthResponse(
    @SerializedName("status") val status: String,
    @SerializedName("isHealthy") val isHealthy: Boolean,
    @SerializedName("healthScore") val healthScore: Double,
    @SerializedName("diseaseName") val diseaseName: String,
    @SerializedName("description") val description: String,
    @SerializedName("symptoms") val symptoms: String,
    @SerializedName("treatments") val treatments: String,
    @SerializedName("isPlant") val isPlant: Boolean = true
)

data class PlantSpecies(
    @SerializedName("id") val id: Int,
    @SerializedName("commonName") val commonName: String,
    @SerializedName("scientificName") val scientificName: String,
    @SerializedName("description") val description: String,
    @SerializedName("careTips") val careTips: String,
    @SerializedName("imageUrl") val imageUrl: String? = null,
    @SerializedName("horticultureSuggestions") val horticultureSuggestions: String = "",
    @SerializedName("category") val category: String = "Horticulture"
)

data class SpaceAnalysisRequest(
    @SerializedName("image") val image: String,
    @SerializedName("soilType") val soilType: String,
    @SerializedName("landSize") val landSize: String
)

data class SpaceAnalysisResponse(
    @SerializedName("status") val status: String,
    @SerializedName("verdict") val verdict: String,
    @SerializedName("scale") val scale: String,
    @SerializedName("soilDynamics") val soilDynamics: String,
    @SerializedName("recommendations") val recommendations: String,
    @SerializedName("horticultureSuggestions") val horticultureSuggestions: String,
    @SerializedName("confidence") val confidence: Double,
    @SerializedName("isAgricultural") val isAgricultural: Boolean
)

data class ForgotPasswordRequest(
    @SerializedName("email") val email: String
)

data class VerifyOtpRequest(
    @SerializedName("email") val email: String,
    @SerializedName("otpCode") val otpCode: String
)

data class ResetPasswordRequest(
    @SerializedName("email") val email: String,
    @SerializedName("otpCode") val otpCode: String,
    @SerializedName("newPassword") val newPassword: String
)
