package com.simats.growsmart

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.switchmaterial.SwitchMaterial
import com.simats.growsmart.data.repo.ApiRepository
import com.simats.growsmart.data.repo.SessionManager
import kotlinx.coroutines.launch

class SettingsActivity : BaseActivity() {
    private lateinit var sessionManager: SessionManager
    private val apiRepository = ApiRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        sessionManager = SessionManager(this)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressed() }

        setupSwitches()
        setupAccountActions()
        setupLanguageAction()
    }

    private fun setupSwitches() {
        val swReminders = findViewById<SwitchMaterial>(R.id.switchReminders)
        val swWeather = findViewById<SwitchMaterial>(R.id.switchWeather)
        val swDarkMode = findViewById<SwitchMaterial>(R.id.switchDarkMode)

        // Load initial states
        swReminders.isChecked = sessionManager.receiveReminders()
        swWeather.isChecked = sessionManager.receiveWeatherAlerts()
        swDarkMode.isChecked = sessionManager.isDarkMode()

        // Set listeners
        swReminders.setOnCheckedChangeListener { _, isChecked ->
            sessionManager.setReceiveReminders(isChecked)
        }

        swWeather.setOnCheckedChangeListener { _, isChecked ->
            sessionManager.setReceiveWeatherAlerts(isChecked)
        }

        swDarkMode.setOnCheckedChangeListener { _, isChecked ->
            sessionManager.setDarkMode(isChecked)
            applyTheme(isChecked)
        }
    }

    private fun setupLanguageAction() {
        val btnLanguage = findViewById<LinearLayout>(R.id.btnLanguage)
        val tvCurrentLanguage = findViewById<android.widget.TextView>(R.id.tvCurrentLanguage)

        // Set initial label
        val currentLang = sessionManager.getLanguage()
        tvCurrentLanguage.text = when(currentLang) {
            "hi" -> "हिन्दी (Hindi)"
            "te" -> "తెలుగు (Telugu)"
            else -> "English"
        }

        btnLanguage.setOnClickListener {
            val languages = arrayOf("English", "हिन्दी (Hindi)", "తెలుగు (Telugu)")
            val codes = arrayOf("en", "hi", "te")
            val checkedItem = codes.indexOf(currentLang)

            MaterialAlertDialogBuilder(this)
                .setTitle("Select Language")
                .setSingleChoiceItems(languages, checkedItem) { dialog, which ->
                    val selectedCode = codes[which]
                    if (selectedCode != currentLang) {
                        setLocale(selectedCode)
                    }
                    dialog.dismiss()
                }
                .show()
        }
    }

    private fun setLocale(languageCode: String) {
        sessionManager.setLanguage(languageCode)
        
        // Restart to apply changes via BaseActivity.attachBaseContext
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }

    private fun setupAccountActions() {
        findViewById<LinearLayout>(R.id.btnDeleteAccount).setOnClickListener {
            showDeleteConfirmationDialog()
        }
    }

    private fun showDeleteConfirmationDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Delete Account")
            .setMessage("Are you sure you want to delete your account? This action cannot be undone and all your data will be permanently removed.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                performAccountDeletion()
            }
            .show()
    }

    private fun performAccountDeletion() {
        val userId = sessionManager.getUserId()
        if (userId == -1) {
            Toast.makeText(this, "Error: User ID not found", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val result = apiRepository.deleteAccount(userId)
            if (result.isSuccess) {
                Toast.makeText(this@SettingsActivity, "Account deleted successfully", Toast.LENGTH_LONG).show()
                sessionManager.logout()
                
                val intent = Intent(this@SettingsActivity, SignupActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this@SettingsActivity, "Failed to delete account: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun applyTheme(isDark: Boolean) {
        if (isDark) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
        // Recreate to apply theme immediately
        recreate()
    }
}
