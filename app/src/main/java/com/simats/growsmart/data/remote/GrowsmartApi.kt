package com.simats.growsmart.data.remote

import retrofit2.Response
import retrofit2.http.*

interface GrowsmartApi {
    
    // --- Auth Endpoints ---
    @POST("api/Auth/register")
    suspend fun register(@Body user: UserDto): Response<UserDto>

    @POST("api/Auth/login")
    suspend fun login(@Body loginDto: LoginDto): Response<UserDto>

    @DELETE("api/Auth/delete-account/{userId}")
    suspend fun deleteAccount(@Path("userId") userId: Int): Response<Unit>
    
    @POST("api/Auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): Response<Unit>

    @POST("api/Auth/verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): Response<Unit>

    @POST("api/Auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): Response<Unit>

    // --- Profile Endpoints ---
    @GET("api/Profile/{userId}")
    suspend fun getProfile(@Path("userId") userId: Int): Response<ProfileDto>

    @PUT("api/Profile/{userId}")
    suspend fun updateProfile(@Path("userId") userId: Int, @Body profile: ProfileDto): Response<Unit>

    @Multipart
    @POST("api/Profile/upload-image/{userId}")
    suspend fun uploadProfileImage(
        @Path("userId") userId: Int,
        @Part file: okhttp3.MultipartBody.Part
    ): Response<Map<String, String>>

    // --- Plants Endpoints ---
    @GET("api/Plants/user/{userId}")
    suspend fun getUserPlants(@Path("userId") userId: Int): Response<List<PlantDto>>

    @GET("api/Plants/{id}")
    suspend fun getPlant(@Path("id") id: Int): Response<PlantDto>

    @POST("api/Plants")
    suspend fun addPlant(@Body plant: PlantDto): Response<PlantDto>

    @PUT("api/Plants/{id}")
    suspend fun updatePlant(@Path("id") id: Int, @Body plant: PlantDto): Response<Unit>

    @DELETE("api/Plants/{id}")
    suspend fun deletePlant(@Path("id") id: Int): Response<Unit>

    // --- Notifications Endpoints ---
    @GET("api/Notifications/user/{userId}")
    suspend fun getUserNotifications(@Path("userId") userId: Int): Response<List<NotificationDto>>

    @POST("api/Notifications")
    suspend fun createNotification(@Body notification: NotificationDto): Response<NotificationDto>

    @PUT("api/Notifications/{id}/read")
    suspend fun markNotificationAsRead(@Path("id") id: Int): Response<Unit>

    @GET("api/Notifications/unread-count/{userId}")
    suspend fun getUnreadNotificationsCount(@Path("userId") userId: Int): Response<Int>

    // --- Garden Summary Endpoints ---
    @GET("api/Garden/summary/{userId}")
    suspend fun getGardenSummary(@Path("userId") userId: Int): Response<GardenSummaryDto>

    // --- Tasks Endpoints ---
    @GET("api/Tasks/today/{userId}")
    suspend fun getTodayTasks(@Path("userId") userId: Int): Response<List<GardenTaskDto>>

    @GET("api/Tasks/urgent/{userId}")
    suspend fun getUrgentTasks(@Path("userId") userId: Int): Response<List<GardenTaskDto>>

    // --- Recommendations Endpoints ---
    @GET("api/Recommendations/{userId}")
    suspend fun getRecommendations(@Path("userId") userId: Int): Response<List<RecommendationDto>>

    // --- Insights Endpoints ---
    @GET("api/Weather/current")
    suspend fun getCurrentWeather(): Response<WeatherDto>

    @GET("api/Weather/hourly")
    suspend fun getHourlyForecast(): Response<List<HourlyForecastDto>>

    @GET("api/Weather/impact")
    suspend fun getWeatherImpact(): Response<List<WeatherImpactDto>>

    @GET("api/Weather/alerts")
    suspend fun getWeatherAlerts(): Response<List<WeatherAlertDto>>

    @GET("api/Weather/forecast")
    suspend fun get7DayForecast(): Response<List<DailyForecastDto>>

    @GET("api/Insights/garden")
    suspend fun getGardenInsights(): Response<List<String>>

    @GET("api/Insights/tips")
    suspend fun getTips(): Response<List<TipDto>>

    // --- Task Actions ---
    @POST("api/Tasks/complete/{plantId}/{taskType}")
    suspend fun completeTask(@Path("plantId") plantId: Int, @Path("taskType") taskType: String): Response<Unit>

    // --- Identity Endpoints ---
    @GET("api/Plant/ping")
    suspend fun ping(): Response<Map<String, String>>

    @POST("api/Plant/identify")
    suspend fun identifyPlant(
        @Body request: PlantRequest,
        @Header("Accept-Language") language: String
    ): Response<PlantResponse>

    @POST("api/Plant/health")
    suspend fun identifyHealth(
        @Body request: PlantRequest,
        @Header("Accept-Language") language: String
    ): Response<PlantHealthResponse>

    @POST("api/Plant/space-analyze")
    suspend fun identifySpace(
        @Body request: SpaceAnalysisRequest,
        @Header("Accept-Language") language: String
    ): Response<SpaceAnalysisResponse>

    @GET("api/Species")
    suspend fun getSpecies(): Response<List<PlantSpecies>>
}
