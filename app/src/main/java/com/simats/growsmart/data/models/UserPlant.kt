package com.simats.growsmart.data.models

data class UserPlant(
    val id: String,
    val plantName: String,
    val plantingDate: String,
    val notes: String = "",
    val reminderFrequency: String = "Daily",
    val growthStage: String = "Seedling",
    val progress: Int = 10,
    val nextWatering: String = "Tomorrow",
    val healthStatus: String = "Healthy",
    val tags: List<String> = listOf("Low Maintenance")
)
