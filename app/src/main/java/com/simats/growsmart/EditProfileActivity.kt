package com.simats.growsmart

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import androidx.appcompat.widget.Toolbar
import com.simats.growsmart.data.repo.ApiRepository
import com.simats.growsmart.data.repo.SessionManager
import com.simats.growsmart.data.remote.ProfileDto
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.bumptech.glide.Glide
import android.provider.MediaStore
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream

class EditProfileActivity : AppCompatActivity() {

    private val apiRepo = ApiRepository()
    private lateinit var sessionManager: SessionManager
    private lateinit var etName: TextInputEditText
    private lateinit var etPhone: TextInputEditText
    private lateinit var etSpace: TextInputEditText
    private lateinit var etLocation: TextInputEditText
    private lateinit var spinnerGardenType: AutoCompleteTextView
    private lateinit var spinnerExperience: AutoCompleteTextView
    private lateinit var ivProfileImage: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        etName = findViewById(R.id.etName)
        etPhone = findViewById(R.id.etPhone)
        etSpace = findViewById(R.id.etSpace)
        etLocation = findViewById(R.id.etLocation)
        spinnerGardenType = findViewById(R.id.spinnerGardenType)
        spinnerExperience = findViewById(R.id.spinnerExperience)
        ivProfileImage = findViewById(R.id.ivProfileImage)



        sessionManager = SessionManager(this)
        val userId = sessionManager.getUserId()

        // Set initial name from session
        etName.setText(sessionManager.getUserName())



        if (userId != -1) {
            lifecycleScope.launch {
                val result = apiRepo.getProfile(userId)
                if (result.isSuccess) {
                    val profile = result.getOrNull()
                    etSpace.setText(profile?.gardenSize ?: "")
                    etLocation.setText(profile?.location ?: "")
                    if (!profile?.phone.isNullOrEmpty()) {
                        etPhone.setText(profile?.phone)
                    } else {
                        etPhone.setText(sessionManager.getUserPhone())
                    }
                    setupSpinners(profile?.userType ?: "Terrace", "Beginner")
                } else {
                    etPhone.setText(sessionManager.getUserPhone())
                    setupSpinners("Terrace", "Beginner")
                }
            }
        } else {
            etPhone.setText(sessionManager.getUserPhone())
            setupSpinners("Terrace", "Beginner")
        }

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            saveProfile()
        }

        findViewById<Button>(R.id.btnCancel).setOnClickListener {
            finish()
        }
    }

    private fun setupSpinners(currentGardenType: String, currentExp: String?) {
        val gardenTypes = arrayOf("Terrace", "Balcony", "Backyard", "Indoor")
        val adapterGarden = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, gardenTypes)
        spinnerGardenType.setAdapter(adapterGarden)
        spinnerGardenType.setText(currentGardenType, false)

        val expLevels = arrayOf("Beginner", "Intermediate", "Expert")
        val adapterExp = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, expLevels)
        spinnerExperience.setAdapter(adapterExp)
        spinnerExperience.setText(currentExp ?: "Beginner", false)
    }

    private fun saveProfile() {
        val name = etName.text.toString()
        val phone = etPhone.text.toString()
        val space = etSpace.text.toString()
        val location = etLocation.text.toString()
        val gardenType = spinnerGardenType.text.toString()

        val userId = sessionManager.getUserId()
        if (userId != -1) {
            val btnSave = findViewById<Button>(R.id.btnSave)
            btnSave.isEnabled = false
            btnSave.text = "Saving..."

            lifecycleScope.launch {
                val profileDto = ProfileDto(
                    userId = userId,
                    userType = gardenType,
                    location = location,
                    gardenSize = space,
                    phone = phone,
                    primaryInterest = "General",
                    receiveReminders = true,
                    receiveWeatherAlerts = true,
                    profileImage = sessionManager.getProfileImage()
                )
                
                val result = apiRepo.updateProfile(userId, profileDto)
                if (result.isSuccess) {
                    // Update session name if it changed
                    if (name != sessionManager.getUserName() || phone != sessionManager.getUserPhone()) {
                        sessionManager.saveUser(userId, name, sessionManager.getUserEmail(), phone)
                        sessionManager.savePhone(phone)
                    }
                    
                    // Sync with MockRepository
                    com.simats.growsmart.data.repo.MockRepository.getInstance().updateUser(
                        name = name,
                        location = location,
                        gardenType = gardenType,
                        spaceSize = space
                    )

                    Toast.makeText(this@EditProfileActivity, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    btnSave.isEnabled = true
                    btnSave.text = "Save Changes"
                    val error = result.exceptionOrNull()?.message ?: "Update failed"
                    Toast.makeText(this@EditProfileActivity, "Failed to update profile: $error", Toast.LENGTH_LONG).show()
                }
            }
        } else {
            Toast.makeText(this, "Session expired, please login again", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
