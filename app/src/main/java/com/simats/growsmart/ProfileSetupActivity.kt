package com.simats.growsmart

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class ProfileSetupActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_setup)

        val etFirstName = findViewById<TextInputEditText>(R.id.etFirstName)
        val etLastName = findViewById<TextInputEditText>(R.id.etLastName)
        val spinnerCountryCode = findViewById<android.widget.AutoCompleteTextView>(R.id.spinnerCountryCode)
        val etPhone = findViewById<TextInputEditText>(R.id.etPhone)
        val etAddress = findViewById<TextInputEditText>(R.id.etAddress)
        val btnContinue = findViewById<MaterialButton>(R.id.btnContinue)
        val btnBack = findViewById<android.widget.ImageButton>(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        // Setup Country Code Dropdown
        val countryCodes = arrayOf("+91 (India)", "+1 (USA)", "+44 (UK)", "+61 (Australia)", "+81 (Japan)")
        val adapter = android.widget.ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, countryCodes)
        spinnerCountryCode.setAdapter(adapter)
        spinnerCountryCode.setText(countryCodes[0], false) // Default to India

        btnContinue.setOnClickListener {
            val firstName = etFirstName.text.toString().trim()
            val lastName = etLastName.text.toString().trim()
            val countryCode = spinnerCountryCode.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val address = etAddress.text.toString().trim()

            if (firstName.isEmpty()) {
                etFirstName.error = "First Name is required"
                etFirstName.requestFocus()
                return@setOnClickListener
            }

            if (lastName.isEmpty()) {
                etLastName.error = "Last Name is required"
                etLastName.requestFocus()
                return@setOnClickListener
            }

            if (phone.isEmpty()) {
                etPhone.error = "Phone Number is required"
                etPhone.requestFocus()
                return@setOnClickListener
            }

            // --- MANDATORY 10-DIGIT VALIDATION FOR INDIA ---
            if (countryCode.contains("+91") && phone.length != 10) {
                etPhone.error = getString(R.string.phone_error_india)
                etPhone.requestFocus()
                return@setOnClickListener
            }

            if (address.isEmpty()) {
                etAddress.error = "Address is required"
                etAddress.requestFocus()
                return@setOnClickListener
            }

            // Save Phone to Session for final profile API call
            val sessionManager = com.simats.growsmart.data.repo.SessionManager(this)
            val fullPhone = "$countryCode $phone".trim()
            sessionManager.savePhone(fullPhone)

            val apiRepo = com.simats.growsmart.data.repo.ApiRepository()
            val userId = sessionManager.getUserId()
            
            btnContinue.isEnabled = false
            btnContinue.text = "Saving..."

            lifecycleScope.launch {
                val profileResult = apiRepo.getProfile(userId)
                if (profileResult.isSuccess) {
                    val currentProfile = profileResult.getOrNull()
                    if (currentProfile != null) {
                        val updatedProfile = currentProfile.copy(
                            phone = fullPhone
                        )
                        apiRepo.updateProfile(userId, updatedProfile)
                        
                        // Update full name in session as well
                        val fullName = "$firstName $lastName".trim()
                        sessionManager.saveUser(userId, fullName, sessionManager.getUserEmail(), fullPhone)
                    }
                } else {
                    // Even if backend fails, keep session updated
                    sessionManager.savePhone(fullPhone)
                }
                
                // Navigate to next setup step: User Type
                startActivity(Intent(this@ProfileSetupActivity, UserTypeActivity::class.java))
                finish() // Important to prevent back stack issues
            }
        }
    }
}
