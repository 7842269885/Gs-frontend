package com.simats.growsmart.data.repo

import com.simats.growsmart.R
import com.simats.growsmart.data.models.*

class MockRepository {
    companion object {
        private var instance: MockRepository? = null
        fun getInstance(): MockRepository {
            if (instance == null) {
                instance = MockRepository()
            }
            return instance!!
        }
    }

    private var currentUser = User(
        id = "1",
        name = "Madhu",
        email = "madhu@example.com",
        location = "Hyderabad, India",
        gardenType = "Terrace",
        spaceSize = "200",
        phone = "+91 9876543210",
        experienceLevel = "Intermediate",
        primaryInterest = "General"
    )

    fun getUser(): User = currentUser

    fun updateUser(
        name: String? = null,
        email: String? = null,
        location: String? = null,
        gardenType: String? = null,
        spaceSize: String? = null,
        phone: String? = null,
        experienceLevel: String? = null,
        primaryInterest: String? = null
    ) {
        currentUser = currentUser.copy(
            name = name ?: currentUser.name,
            email = email ?: currentUser.email,
            location = location ?: currentUser.location,
            gardenType = gardenType ?: currentUser.gardenType,
            spaceSize = spaceSize ?: currentUser.spaceSize,
            phone = phone ?: currentUser.phone,
            experienceLevel = experienceLevel ?: currentUser.experienceLevel,
            primaryInterest = primaryInterest ?: currentUser.primaryInterest
        )
    }

    private val userPlants = mutableListOf<UserPlant>(
        UserPlant("1", "Mint", "March 10, 2024", "Growing well", "Daily", "Vegetative", 40, "Today", "Healthy", listOf("Low Maintenance", "Aromatic")),
        UserPlant("2", "Tomato", "March 5, 2024", "Flower buds appearing", "Every 2 days", "Flowering", 65, "Tomorrow", "Healthy", listOf("High Yield", "Sunny Spot"))
    )

    fun addUserPlant(plant: UserPlant) {
        userPlants.add(plant)
    }

    fun getUserPlants(): List<UserPlant> = userPlants

    fun getActiveCrops(): List<Crop> {
        return listOf(
            Crop(
                id = "1",
                name = "Tomato",
                growthStage = "Vegetative",
                healthStatus = "Excellent",
                waterStatus = "Good",
                progress = 65,
                dayCount = 12,
                difficulty = "Easy",
                growthDuration = "60-80 Days",
                spaceRequirement = "12-18 inches",
                waterRequirement = "Regular"
            ),
            Crop(
                id = "2",
                name = "Spinach",
                growthStage = "Seedling",
                healthStatus = "Good",
                waterStatus = "Needs Water",
                progress = 25,
                dayCount = 5,
                difficulty = "Very Easy",
                growthDuration = "30-45 Days",
                spaceRequirement = "4-6 inches",
                waterRequirement = "High"
            )
        )
    }

    fun getRecommendedCrops(): List<Crop> {
        // Recommendations tailored for Hyderabad Summer (March-May)
        return listOf(
            Crop(
                id = "3",
                name = "Mint",
                growthStage = "N/A",
                healthStatus = "N/A",
                waterStatus = "N/A",
                progress = 0,
                dayCount = 0,
                difficulty = "Very Easy",
                growthDuration = "40-60 Days",
                spaceRequirement = "6-12 inches",
                waterRequirement = "High (Summer essential)"
            ),
            Crop(
                id = "4",
                name = "Okra (Ladyfinger)",
                growthStage = "N/A",
                healthStatus = "N/A",
                waterStatus = "N/A",
                progress = 0,
                dayCount = 0,
                difficulty = "Easy",
                growthDuration = "50-70 Days",
                spaceRequirement = "12-18 inches",
                waterRequirement = "Moderate (Heat tolerant)"
            ),
            Crop(
                id = "summer_1",
                name = "Watermelon",
                growthStage = "N/A",
                healthStatus = "N/A",
                waterStatus = "N/A",
                progress = 0,
                dayCount = 0,
                difficulty = "Medium",
                growthDuration = "80-90 Days",
                spaceRequirement = "24-36 inches",
                waterRequirement = "High"
            ),
            Crop(
                id = "summer_2",
                name = "Green Chilli",
                growthStage = "N/A",
                healthStatus = "N/A",
                waterStatus = "N/A",
                progress = 0,
                dayCount = 0,
                difficulty = "Easy",
                growthDuration = "60-75 Days",
                spaceRequirement = "12-15 inches",
                waterRequirement = "Regular"
            )
        )
    }

    fun getWeatherData(): Weather {
        return Weather(
            temperature = "28°C",
            humidity = "65%",
            windSpeed = "12 km/h",
            condition = "Partly Cloudy",
            advice = "Ideal for balcony gardens. Keep leafy greens in shade. Soil moisture looks optimal today."
        )
    }

    fun getMarketTrends(): List<MarketTrend> {
        return listOf(
            MarketTrend("Tomato", "₹45/kg", "up", "15%"),
            MarketTrend("Cucumber", "₹35/kg", "down", "5%"),
            MarketTrend("Capsicum", "₹60/kg", "up", "10%")
        )
    }

    fun detectPlantDisease(imageUri: String?): DiseaseDetection {
        // Simulated AI logic
        return DiseaseDetection(
            diseaseName = "Tomato Early Blight",
            confidence = 0.92,
            treatmentAdvice = "Apply copper-based fungicide and remove infected lower leaves.",
            treatmentSteps = listOf(
                "Remove yellowed or spotted leaves immediately.",
                "Avoid overhead watering to keep foliage dry.",
                "Apply organic fungicide every 7-10 days.",
                "Ensure better air circulation by pruning."
            )
        )
    }

    fun uploadGardenPhoto(imageUri: String?): String {
        return "Analysis Complete: Your space is ideal for high-sunlight crops like Tomatoes and Peppers."
    }

    fun getPlantGuides(): List<PlantGuide> {
        return listOf(
            PlantGuide(
                id = "1",
                name = "Tomato",
                scientificName = "Solanum lycopersicum",
                category = "Vegetables",
                difficulty = "Easy",
                growthDuration = "60-80 Days",
                waterRequirement = "Regular",
                wateringTime = "Early Morning",
                sunlight = "Full Sun",
                placement = "Well-lit balcony",
                soilPrep = "Well-draining mix",
                plantingGuide = "Sow 1/4 inch deep",
                irrigationGuide = "Water deeply",
                harvestGuide = "When red",
                careTips = "Staking is necessary",
                wateringLevel = "Medium",
                sunlightLevel = "Full Sun",
                imageResId = R.drawable.img_tomato
            ),
            PlantGuide(
                id = "2",
                name = "Spinach",
                scientificName = "Spinacia oleracea",
                category = "Vegetables",
                difficulty = "Very Easy",
                growthDuration = "30-45 Days",
                waterRequirement = "High",
                wateringTime = "Twice Daily",
                sunlight = "Partial Shade",
                placement = "Cool spots",
                soilPrep = "Rich soil",
                plantingGuide = "Sow 0.5 inches deep",
                irrigationGuide = "Keep moist",
                harvestGuide = "3-4 inches long",
                careTips = "Mulching helps",
                wateringLevel = "High",
                sunlightLevel = "Partial Shade",
                imageResId = R.drawable.img_spinach
            ),
            PlantGuide(
                id = "3",
                name = "Mint",
                scientificName = "Mentha",
                category = "Herbs",
                difficulty = "Very Easy",
                growthDuration = "40-60 Days",
                waterRequirement = "High",
                wateringTime = "Morning",
                sunlight = "Partial Shade",
                placement = "Shaded corners",
                soilPrep = "Fertile ground",
                plantingGuide = "Plant cuttings",
                irrigationGuide = "Water frequently",
                harvestGuide = "Snippet leaves",
                careTips = "Use pots",
                wateringLevel = "High",
                sunlightLevel = "Partial Shade",
                imageResId = R.drawable.img_mint
            ),
            PlantGuide(
                id = "4",
                name = "Rose",
                scientificName = "Rosa indica",
                category = "Flowers",
                difficulty = "Medium",
                growthDuration = "Continuous",
                waterRequirement = "Moderate",
                wateringTime = "Early Morning",
                sunlight = "Full Sun",
                placement = "Open terrace",
                soilPrep = "Loamy soil",
                plantingGuide = "Dig a hole",
                irrigationGuide = "Water deep",
                harvestGuide = "First few petals",
                careTips = "Pruning is essential",
                wateringLevel = "Medium",
                sunlightLevel = "Full Sun",
                imageResId = R.drawable.img_rose
            ),
            PlantGuide(
                id = "5",
                name = "Aloe Vera",
                scientificName = "Aloe barbadensis",
                category = "Indoor",
                difficulty = "Very Easy",
                growthDuration = "Slow",
                waterRequirement = "Low",
                wateringTime = "Once a week",
                sunlight = "Partial Shade",
                placement = "Sunny windowsill",
                soilPrep = "Cactus mix",
                plantingGuide = "Offset pups",
                irrigationGuide = "Drought-tolerant",
                harvestGuide = "Outer leaves",
                careTips = "Don't overwater",
                wateringLevel = "Low",
                sunlightLevel = "Partial Shade",
                imageResId = R.drawable.img_aloe_vera
            )
        )
    }

    fun getPlantCareInfo(plantName: String): PlantCareInfo {
        return when (plantName) {
            "Tomato" -> PlantCareInfo(
                plantName = "Tomato",
                scientificName = "Solanum lycopersicum",
                plantType = "Vegetable",
                watering = "Water deeply every 2-3 days. Keep soil consistently moist but not waterlogged.",
                sunlight = "Full sun (6-8 hours daily). Best placed on south-facing balconies.",
                soil = "Rich, well-draining soil with plenty of organic compost. pH 6.0-6.8.",
                temperature = "Ideal: 21°C - 30°C. Protect from extreme heat above 35°C.",
                fertilizer = "Apply balanced organic fertilizer every 2 weeks during the fruiting stage.",
                commonProblems = "Yellow leaves -> Overwatering\nCurling leaves -> Heat stress or Thrips",
                pests = "Aphids & Whiteflies -> Use neem oil spray weekly.",
                benefits = "Rich in Lycopene and Vitamin C. Fresh home-grown taste.",
                careTips = "Support plants with stakes or cages. Remove bottom leaves to prevent diseases."
            )
            "Aloe Vera" -> PlantCareInfo(
                plantName = "Aloe Vera",
                scientificName = "Aloe barbadensis",
                plantType = "Indoor / Succulent",
                watering = "Water once every 7-10 days. Let the soil dry completely between waterings.",
                sunlight = "Bright indirect sunlight. Avoid direct harsh midday sun.",
                soil = "Sandy, well-drained cactus or succulent potting mix.",
                temperature = "Ideal: 15°C - 27°C. Do not let it drop below 10°C.",
                fertilizer = "Minimal needs. Use a diluted succulent fertilizer once in spring.",
                commonProblems = "Mushy brown leaves -> Rotting due to overwatering\nThin leaves -> Underwatered",
                pests = "Mealybugs -> Wipe with cotton dipped in rubbing alcohol.",
                benefits = "Medicinal gel for burns and skin. Excellent air purifier.",
                careTips = "Place in a terracotta pot with drainage holes to prevent moisture buildup."
            )
            "Tulsi (Holy Basil)" -> PlantCareInfo(
                plantName = "Tulsi",
                scientificName = "Ocimum tenuiflorum",
                plantType = "Herb / Medicinal",
                watering = "Daily watering in summer. Keep soil moist but avoid stagnant water.",
                sunlight = "Full sun. At least 4-6 hours of sunlight daily.",
                soil = "Fertile, loamy soil with good drainage.",
                temperature = "Ideal: 20°C - 35°C. Sensitive to frost and extreme cold.",
                fertilizer = "Apply vermicompost or liquid seaweed fertilizer every month.",
                commonProblems = "Leaf drop -> Too much water or lack of sun\nBlack spots -> Fungal infection",
                pests = "Spider mites -> Wash leaves with water spray.",
                benefits = "Immunity booster, stress relief, and air purification.",
                careTips = "Pinch off flower buds to encourage bushier leaf growth."
            )
            "Mint" -> PlantCareInfo(
                plantName = "Mint",
                scientificName = "Mentha",
                plantType = "Herb",
                watering = "Water daily. Mint loves damp soil and high humidity.",
                sunlight = "Partial shade to partial sun. Avoid scorching direct sun.",
                soil = "Light, moist soil rich in organic matter.",
                temperature = "Ideal: 18°C - 25°C. Very hardy and adaptable.",
                fertilizer = "Light feeding every 3 weeks with organic liquid fertilizer.",
                commonProblems = "Rust spots -> Avoid watering leaves directly\nLanky growth -> Needs more light",
                pests = "Aphids -> Spray with mild soapy water.",
                benefits = "Used in cooking, teas, and as a natural cooling agent.",
                careTips = "Mint spreads fast. Always grow it in a separate pot to avoid it taking over."
            )
            else -> PlantCareInfo(
                plantName = plantName,
                scientificName = "Unknown",
                plantType = "Plant",
                watering = "Water when the top inch of soil is dry.",
                sunlight = "Provide moderate sunlight.",
                soil = "Use standard potting mix.",
                temperature = "Room temperature (20-25°C).",
                fertilizer = "General organic fertilizer once a month.",
                commonProblems = "Observe for color changes or wilting.",
                pests = "Check underside of leaves regularly.",
                benefits = "Adds greenery and improves air quality.",
                careTips = "Regular monitoring is the key to healthy plants."
            )
        }
    }

    private val reminders = mutableListOf<Reminder>(
        Reminder("1", "1", "Water your Mint", "Soil is getting dry. Water it soon!", "WATER", "Today, 10:00 AM", "Daily", "Pending"),
        Reminder("2", "2", "Fertilize Tomato", "Time for the bi-weekly organic boost.", "FERTILIZE", "Tomorrow, 7:00 AM", "Weekly", "Pending")
    )

    private val notifications = mutableListOf<Notification>(
        Notification("1", "Water your Mint plant today", "Your Mint needs attention.", "10:00 AM", "WATER"),
        Notification("2", "Fertilize tomato tomorrow", "Scheduled nutrition for your Tomato.", "Tomorrow, 7:00 AM", "FERTILIZE"),
        Notification("3", "Rain expected – skip watering", "Weather alert: Heavy rain predicted.", "Today, 2:00 PM", "ALERT")
    )

    fun getReminders(): List<Reminder> = reminders

    fun addReminder(reminder: Reminder) {
        reminders.add(reminder)
    }

    fun deleteReminder(id: String) {
        reminders.removeAll { it.id == id }
    }

    fun updateReminderStatus(id: String, status: String) {
        val index = reminders.indexOfFirst { it.id == id }
        if (index != -1) {
            reminders[index] = reminders[index].copy(status = status)
        }
    }

    fun getNotifications(): List<Notification> = notifications

    fun addNotification(notification: Notification) {
        notifications.add(0, notification)
    }

    fun deleteNotification(id: String) {
        notifications.removeAll { it.id == id }
    }

    fun markNotificationAsRead(id: String) {
        val index = notifications.indexOfFirst { it.id == id }
        if (index != -1) {
            notifications[index] = notifications[index].copy(status = "Read")
        }
    }

    fun generateSmartReminders() {
        val weather = getWeatherData()
        if (weather.temperature.replace("°C", "").toInt() > 30) {
            addNotification(Notification(
                id = System.currentTimeMillis().toString(),
                title = "High Temperature Alert",
                message = "Water plants early today due to high temperature (${weather.temperature})",
                time = "Now",
                type = "ALERT"
            ))
        }
        if (weather.condition.contains("Rain", ignoreCase = true)) {
            addNotification(Notification(
                id = System.currentTimeMillis().toString(),
                title = "Rainy Day",
                message = "Rain expected – skip watering today",
                time = "Now",
                type = "ALERT"
            ))
        }
    }
}
