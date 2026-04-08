package com.simats.growsmart.data.repo

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("GrowsmartSession", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_PHONE = "user_phone"
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_REMINDERS = "receive_reminders"
        private const val KEY_WEATHER_ALERTS = "weather_alerts"
        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_PROFILE_IMAGE = "profile_image"
    }

    fun saveUser(id: Int, name: String, email: String, phone: String = "") {
        prefs.edit().apply {
            putInt(KEY_USER_ID, id)
            putString(KEY_USER_NAME, name)
            putString(KEY_USER_EMAIL, email)
            if (phone.isNotEmpty()) {
                putString(KEY_USER_PHONE, phone)
            }
            apply()
        }
    }
    
    fun saveProfileImage(url: String) {
        prefs.edit().putString(KEY_PROFILE_IMAGE, url).apply()
    }
    
    fun savePhone(phone: String) {
        prefs.edit().putString(KEY_USER_PHONE, phone).apply()
    }

    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)
    fun getUserName(): String = prefs.getString(KEY_USER_NAME, "User") ?: "User"
    fun getUserEmail(): String = prefs.getString(KEY_USER_EMAIL, "") ?: ""
    fun getUserPhone(): String = prefs.getString(KEY_USER_PHONE, "") ?: ""
    fun getProfileImage(): String = prefs.getString(KEY_PROFILE_IMAGE, "") ?: ""

    // Settings
    fun isDarkMode(): Boolean = prefs.getBoolean(KEY_DARK_MODE, false)
    fun setDarkMode(enabled: Boolean) = prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()

    fun receiveReminders(): Boolean = prefs.getBoolean(KEY_REMINDERS, true)
    fun setReceiveReminders(enabled: Boolean) = prefs.edit().putBoolean(KEY_REMINDERS, enabled).apply()

    fun receiveWeatherAlerts(): Boolean = prefs.getBoolean(KEY_WEATHER_ALERTS, true)
    fun setReceiveWeatherAlerts(enabled: Boolean) = prefs.edit().putBoolean(KEY_WEATHER_ALERTS, enabled).apply()

    fun getLanguage(): String = prefs.getString(KEY_LANGUAGE, "en") ?: "en"
    fun setLanguage(lang: String) = prefs.edit().putString(KEY_LANGUAGE, lang).apply()

    fun logout() {
        prefs.edit().apply {
            remove(KEY_USER_ID)
            remove(KEY_USER_NAME)
            remove(KEY_USER_EMAIL)
            remove(KEY_USER_PHONE)
            remove(KEY_PROFILE_IMAGE)
            apply()
        }
    }

    fun isLoggedIn(): Boolean = getUserId() != -1
}
