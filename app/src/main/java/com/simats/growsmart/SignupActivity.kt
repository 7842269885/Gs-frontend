package com.simats.growsmart

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.simats.growsmart.data.repo.MockRepository
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class SignupActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Apply theme before setContentView
        val sessionManager = com.simats.growsmart.data.repo.SessionManager(this)
        if (sessionManager.isDarkMode()) {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO)
        }

        setContentView(R.layout.activity_signup)

        val btnCreateAccount = findViewById<MaterialButton>(R.id.btn_create_account)
        val tvLogin = findViewById<TextView>(R.id.tv_login_from_signup)
        val etName = findViewById<TextInputEditText>(R.id.et_signup_name)
        val etEmail = findViewById<TextInputEditText>(R.id.et_signup_email)
        val etPassword = findViewById<TextInputEditText>(R.id.et_signup_password)
        val btnBack = findViewById<android.widget.ImageButton>(R.id.btn_back)

        btnBack.setOnClickListener {
            finish()
        }

        btnCreateAccount.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            
            // Validation logic
            if (name.isEmpty()) {
                etName.error = "Full Name is required"
                etName.requestFocus()
                return@setOnClickListener
            }

            if (email.isEmpty()) {
                etEmail.error = "Email Address is required"
                etEmail.requestFocus()
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = "Please enter a valid email address"
                etEmail.requestFocus()
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                etPassword.error = "Password is required"
                etPassword.requestFocus()
                return@setOnClickListener
            }

            if (password.length < 6) {
                etPassword.error = "Password must be at least 6 characters"
                etPassword.requestFocus()
                return@setOnClickListener
            }

            // If all validations pass
            val apiRepo = com.simats.growsmart.data.repo.ApiRepository()
            
            // Show a simple unblocking loading state
            btnCreateAccount.isEnabled = false
            btnCreateAccount.text = "Registering..."

            lifecycleScope.launch {
                val result = apiRepo.register(com.simats.growsmart.data.remote.UserDto(name = name, email = email, passwordHash = password))
                btnCreateAccount.isEnabled = true
                btnCreateAccount.text = "Create Account"
                
                if (result.isSuccess) {
                    val user = result.getOrNull()
                    if (user != null) {
                        com.simats.growsmart.data.repo.SessionManager(this@SignupActivity)
                            .saveUser(user.id, user.name, user.email)
                    }
                    android.widget.Toast.makeText(this@SignupActivity, "Registered to SQL Backend!", android.widget.Toast.LENGTH_SHORT).show()
                    // Still update MockRepo purely so the rest of the UI doesn't crash until fully migrated
                    MockRepository.getInstance().updateUser(name = name, email = email)
                    startActivity(Intent(this@SignupActivity, ProfileSetupActivity::class.java))
                    finish()
                } else {
                    android.widget.Toast.makeText(this@SignupActivity, result.exceptionOrNull()?.message ?: "Error", android.widget.Toast.LENGTH_LONG).show()
                }
            }
        }

        // Redirect back to login
        tvLogin.setOnClickListener {
            finish()
        }
    }
}
