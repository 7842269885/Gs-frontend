package com.simats.growsmart.data.repo

import com.simats.growsmart.data.remote.*

class ApiRepository {
    private val api = ApiClient.retrofit.create(GrowsmartApi::class.java)

    suspend fun register(user: UserDto): Result<UserDto> {
        return try {
            val response = api.register(user)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: ""
                val finalMsg = if (errorMsg.contains("ngrok") || errorMsg.contains("Traffic successfully made it")) {
                    "Backend Offline: ngrok is running but cannot reach your local API (Port 5050). Check if the GrowsmartAPI is running."
                } else {
                    "Registration failed: $errorMsg"
                }
                Result.failure(Exception(finalMsg))
            }
        } catch (e: Exception) {
            val msg = e.message ?: "Unknown error"
            if (msg.contains("ngrok") || msg.contains("Traffic successfully made it")) {
                Result.failure(Exception("Backend Offline: ngrok cannot reach your local API (Port 5050)."))
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun login(loginDto: LoginDto): Result<UserDto> {
        return try {
            val response = api.login(loginDto)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: ""
                val finalMsg = if (errorMsg.contains("Internal server error")) {
                    errorMsg
                } else if (errorMsg.contains("Unauthorized") || errorMsg.isBlank()) {
                    "Login failed: Invalid credentials"
                } else {
                    errorMsg
                }
                Result.failure(Exception(finalMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAccount(userId: Int): Result<Unit> {
        return try {
            val response = api.deleteAccount(userId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to delete account: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun forgotPassword(request: ForgotPasswordRequest): Result<Unit> {
        return try {
            val response = api.forgotPassword(request)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception(response.errorBody()?.string() ?: "Failed to send OTP"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifyOtp(request: VerifyOtpRequest): Result<Unit> {
        return try {
            val response = api.verifyOtp(request)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception(response.errorBody()?.string() ?: "Invalid OTP"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resetPassword(request: ResetPasswordRequest): Result<Unit> {
        return try {
            val response = api.resetPassword(request)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception(response.errorBody()?.string() ?: "Failed to reset password"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserPlants(userId: Int): Result<List<PlantDto>> {
        return try {
            val response = api.getUserPlants(userId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch plants: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addPlant(plant: PlantDto): Result<PlantDto> {
        return try {
            val response = api.addPlant(plant)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to add plant: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getProfile(userId: Int): Result<ProfileDto> {
        return try {
            val response = api.getProfile(userId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch profile: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProfile(userId: Int, profile: ProfileDto): Result<Unit> {
        return try {
            val response = api.updateProfile(userId, profile)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to update profile: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadProfileImage(userId: Int, filePart: okhttp3.MultipartBody.Part): Result<String> {
        return try {
            val response = api.uploadProfileImage(userId, filePart)
            if (response.isSuccessful && response.body() != null) {
                val url = response.body()!!["imageUrl"] ?: ""
                Result.success(url)
            } else {
                Result.failure(Exception("Failed to upload image: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getGardenSummary(userId: Int): Result<GardenSummaryDto> {
        return try {
            val response = api.getGardenSummary(userId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch garden summary"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTodayTasks(userId: Int): Result<List<GardenTaskDto>> {
        return try {
            val response = api.getTodayTasks(userId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch today's tasks"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUrgentTasks(userId: Int): Result<List<GardenTaskDto>> {
        return try {
            val response = api.getUrgentTasks(userId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch urgent tasks"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getRecommendations(userId: Int): Result<List<RecommendationDto>> {
        return try {
            val response = api.getRecommendations(userId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch recommendations"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWeather(): Result<WeatherDto> = getCurrentWeather()

    suspend fun getCurrentWeather(): Result<WeatherDto> {
        return try {
            val response = api.getCurrentWeather()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch current weather"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getHourlyForecast(): Result<List<HourlyForecastDto>> {
        return try {
            val response = api.getHourlyForecast()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch hourly forecast"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWeatherImpact(): Result<List<WeatherImpactDto>> {
        return try {
            val response = api.getWeatherImpact()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch weather impact"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWeatherAlerts(): Result<List<WeatherAlertDto>> {
        return try {
            val response = api.getWeatherAlerts()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch weather alerts"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun get7DayForecast(): Result<List<DailyForecastDto>> {
        return try {
            val response = api.get7DayForecast()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch 7-day forecast"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTips(): Result<List<TipDto>> {
        return try {
            val response = api.getTips()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch tips"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getGardenInsights(): Result<List<String>> {
        return try {
            val response = api.getGardenInsights()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch garden insights"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserNotifications(userId: Int): Result<List<NotificationDto>> {
        return try {
            val response = api.getUserNotifications(userId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch notifications"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUnreadNotificationsCount(userId: Int): Result<Int> {
        return try {
            val response = api.getUnreadNotificationsCount(userId)
            if (response.isSuccessful) {
                Result.success(response.body() ?: 0)
            } else {
                Result.failure(Exception("Failed to fetch unread count"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createNotification(notification: NotificationDto): Result<NotificationDto> {
        return try {
            val response = api.createNotification(notification)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to create notification"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markNotificationAsRead(id: Int): Result<Unit> {
        return try {
            val response = api.markNotificationAsRead(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to mark notification as read"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun completeTask(plantId: Int, taskType: String): Result<Unit> {
        return try {
            val response = api.completeTask(plantId, taskType)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Failed to complete task"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun testConnection(): Result<String> {
        return try {
            val response = api.ping()
            if (response.isSuccessful) {
                Result.success(response.body()?.get("message") ?: "Connected!")
            } else {
                Result.failure(Exception("HTTP ${response.code()}: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun identifyPlant(base64Image: String, language: String = "en"): Result<PlantResponse> {
        val url = "api/Plant/identify"
        return try {
            android.util.Log.d("PlantID", "Hitting URL: $url with image size: ${base64Image.length} (Lang: $language)")
            val response = api.identifyPlant(PlantRequest(base64Image), language)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val code = response.code()
                val errorBody = response.errorBody()?.string()
                android.util.Log.e("PlantID", "API Error $code: $errorBody")
                val message = try {
                    if (!errorBody.isNullOrBlank()) {
                        val obj = org.json.JSONObject(errorBody)
                        if (obj.has("error")) obj.getString("error") else errorBody
                    } else "HTTP $code: Empty Error Body"
                } catch (e: Exception) {
                    errorBody ?: "HTTP $code: Identification failed"
                }
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            android.util.Log.e("PlantID", "Connection Exception: ${e.message}", e)
            Result.failure(Exception("Connection Error: ${e.message}"))
        }
    }

    suspend fun analyzePlantHealth(base64Image: String, language: String = "en"): Result<PlantHealthResponse> {
        val url = "api/Plant/health"
        return try {
            android.util.Log.d("PlantID", "Hitting URL: $url (Lang: $language)")
            val response = api.identifyHealth(PlantRequest(base64Image), language)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val code = response.code()
                val errorBody = response.errorBody()?.string()
                android.util.Log.e("PlantID", "Health API Error $code: $errorBody")
                val message = try {
                    if (!errorBody.isNullOrBlank()) {
                        val obj = org.json.JSONObject(errorBody)
                        if (obj.has("error")) obj.getString("error") else errorBody
                    } else "HTTP $code: Health API Error (Empty Body)"
                } catch (e: Exception) {
                    errorBody ?: "HTTP $code: Health analysis failed"
                }
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            android.util.Log.e("PlantID", "Connection Exception: ${e.message}", e)
            Result.failure(Exception("Connection Error: ${e.message}"))
        }
    }

    suspend fun getAllSpecies(): Result<List<PlantSpecies>> {
        return try {
            val response = api.getSpecies()
            if (response.isSuccessful && response.body() != null) Result.success(response.body()!!)
            else Result.failure(Exception("Failed to fetch species library"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun analyzeSpace(request: SpaceAnalysisRequest, language: String = "en"): Result<SpaceAnalysisResponse> {
        return try {
            val response = api.identifySpace(request, language)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorBody = response.errorBody()?.string()
                Result.failure(Exception(errorBody ?: "Space analysis failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
