package com.simats.growsmart

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.simats.growsmart.data.remote.ForgotPasswordRequest
import com.simats.growsmart.data.remote.ResetPasswordRequest
import com.simats.growsmart.data.remote.VerifyOtpRequest
import com.simats.growsmart.data.repo.ApiRepository
import kotlinx.coroutines.launch

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var layoutStepEmail: LinearLayout
    private lateinit var layoutStepOtp: LinearLayout
    private lateinit var layoutStepReset: LinearLayout
    
    private lateinit var etEmail: TextInputEditText
    private lateinit var etOtp: TextInputEditText
    private lateinit var etNewPassword: TextInputEditText
    private lateinit var etConfirmPassword: TextInputEditText
    
    private lateinit var tvSubtitle: TextView
    
    private val apiRepo = ApiRepository()
    private var currentEmail: String = ""
    private var currentOtp: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        // Initialize Views
        layoutStepEmail = findViewById(R.id.layout_step_email)
        layoutStepOtp = findViewById(R.id.layout_step_otp)
        layoutStepReset = findViewById(R.id.layout_step_reset)
        
        etEmail = findViewById(R.id.et_forgot_email)
        etOtp = findViewById(R.id.et_forgot_otp)
        etNewPassword = findViewById(R.id.et_new_password)
        etConfirmPassword = findViewById(R.id.et_confirm_new_password)
        
        tvSubtitle = findViewById(R.id.tv_subtitle)
        
        val btnSendOtp = findViewById<MaterialButton>(R.id.btn_send_otp)
        val btnVerifyOtp = findViewById<MaterialButton>(R.id.btn_verify_otp)
        val btnResetPassword = findViewById<MaterialButton>(R.id.btn_reset_password)
        val tvResendOtp = findViewById<TextView>(R.id.tv_resend_otp)

        // Step 1: Send OTP
        btnSendOtp.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (validateEmail(email)) {
                sendOtp(email)
            }
        }

        // Step 2: Verify OTP
        btnVerifyOtp.setOnClickListener {
            val otp = etOtp.text.toString().trim()
            if (otp.length == 6) {
                verifyOtp(otp)
            } else {
                Toast.makeText(this, "Please enter 6-digit code", Toast.LENGTH_SHORT).show()
            }
        }
        
        tvResendOtp.setOnClickListener {
            sendOtp(currentEmail)
        }

        // Step 3: Reset Password
        btnResetPassword.setOnClickListener {
            val newPass = etNewPassword.text.toString().trim()
            val confirmPass = etConfirmPassword.text.toString().trim()
            if (validatePasswords(newPass, confirmPass)) {
                resetPassword(newPass)
            }
        }
    }

    private fun validateEmail(email: String): Boolean {
        if (email.isEmpty()) {
            etEmail.error = "Email is required"
            return false
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Enter a valid email"
            return false
        }
        return true
    }

    private fun validatePasswords(pass: String, confirm: String): Boolean {
        if (pass.length < 6) {
            etNewPassword.error = "Min 6 characters"
            return false
        }
        if (pass != confirm) {
            etConfirmPassword.error = "Passwords do not match"
            return false
        }
        return true
    }

    private fun sendOtp(email: String) {
        currentEmail = email
        lifecycleScope.launch {
            val result = apiRepo.forgotPassword(ForgotPasswordRequest(email))
            if (result.isSuccess) {
                showOtpStep()
                Toast.makeText(this@ForgotPasswordActivity, "OTP sent to $email", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this@ForgotPasswordActivity, result.exceptionOrNull()?.message ?: "Error sending OTP", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun verifyOtp(otp: String) {
        currentOtp = otp
        lifecycleScope.launch {
            val result = apiRepo.verifyOtp(VerifyOtpRequest(currentEmail, otp))
            if (result.isSuccess) {
                showResetStep()
            } else {
                Toast.makeText(this@ForgotPasswordActivity, result.exceptionOrNull()?.message ?: "Invalid OTP", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun resetPassword(newPass: String) {
        lifecycleScope.launch {
            val result = apiRepo.resetPassword(ResetPasswordRequest(currentEmail, currentOtp, newPass))
            if (result.isSuccess) {
                Toast.makeText(this@ForgotPasswordActivity, "Password updated! Please login.", Toast.LENGTH_LONG).show()
                finish() // Go back to login
            } else {
                Toast.makeText(this@ForgotPasswordActivity, result.exceptionOrNull()?.message ?: "Reset failed", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showOtpStep() {
        layoutStepEmail.visibility = View.GONE
        layoutStepReset.visibility = View.GONE
        layoutStepOtp.visibility = View.VISIBLE
        tvSubtitle.text = "Enter the 6-digit code sent to $currentEmail"
    }

    private fun showResetStep() {
        layoutStepEmail.visibility = View.GONE
        layoutStepOtp.visibility = View.GONE
        layoutStepReset.visibility = View.VISIBLE
        tvSubtitle.text = "Create a new strong password"
    }
}
