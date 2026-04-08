package com.simats.growsmart

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Apply theme before setContentView
        val sessionManager = com.simats.growsmart.data.repo.SessionManager(this)
        if (sessionManager.isDarkMode()) {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO)
        }

        setContentView(R.layout.activity_login)

        val btnLogin = findViewById<MaterialButton>(R.id.btn_login)
        val etEmail = findViewById<TextInputEditText>(R.id.et_login_email)
        val etPassword = findViewById<TextInputEditText>(R.id.et_login_password)
        val tvSignUp = findViewById<TextView>(R.id.tv_sign_up)
        val tvForgotPassword = findViewById<TextView>(R.id.tv_forgot_password)

        // Bypassing to MainActivity with validation
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty()) {
                etEmail.error = "Email is required"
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

            // Real network login
            val apiRepo = com.simats.growsmart.data.repo.ApiRepository()
            btnLogin.isEnabled = false
            btnLogin.text = "Logging in..."

            lifecycleScope.launch {
                val result = apiRepo.login(com.simats.growsmart.data.remote.LoginDto(email = email, password = password))
                btnLogin.isEnabled = true
                btnLogin.text = "Login"

                if (result.isSuccess) {
                    val user = result.getOrNull()
                    if (user != null) {
                        com.simats.growsmart.data.repo.SessionManager(this@LoginActivity)
                            .saveUser(user.id, user.name, user.email)
                        
                        // Sync with MockRepository for parts of the app still using it
                        com.simats.growsmart.data.repo.MockRepository.getInstance().updateUser(
                            name = user.name,
                            email = user.email
                        )
                        
                        android.widget.Toast.makeText(this@LoginActivity, "Logged in! User ID saved: ${user.id}", android.widget.Toast.LENGTH_LONG).show()
                    }
                    startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                    finish()
                } else {
                    android.widget.Toast.makeText(this@LoginActivity, result.exceptionOrNull()?.message ?: "Invalid Credentials", android.widget.Toast.LENGTH_LONG).show()
                }
            }
        }

        // Navigate to Sign Up Activity
        tvSignUp.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }
        
        // Navigation for Forgot Password
        tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }
    }
}
