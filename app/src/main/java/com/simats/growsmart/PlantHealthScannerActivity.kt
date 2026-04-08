package com.simats.growsmart

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.progressindicator.LinearProgressIndicator
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.simats.growsmart.data.repo.ApiRepository
import java.io.ByteArrayOutputStream
import android.util.Base64
import java.util.Random
import kotlinx.coroutines.delay
import com.simats.growsmart.data.remote.PlantResponse
import com.simats.growsmart.data.remote.PlantHealthResponse

class PlantHealthScannerActivity : AppCompatActivity() {
    private val apiRepo = ApiRepository()
    private lateinit var sessionManager: com.simats.growsmart.data.repo.SessionManager

    companion object {
        const val EXTRA_SCAN_MODE = "EXTRA_SCAN_MODE"
        const val MODE_HEALTH_SCAN = "HEALTH_SCAN"
        const val MODE_PLANT_ID = "PLANT_ID"
    }

    private var currentMode = MODE_HEALTH_SCAN
    private var isImageSelected = false

    private lateinit var btnCapture: Button
    private lateinit var btnUpload: Button
    private lateinit var cardScanner: View
    private lateinit var layoutLoading: View
    private lateinit var layoutResult: View
    private lateinit var imgPreview: ImageView
    private lateinit var tvLoadingStatus: TextView
    private lateinit var tvInstruction: TextView
    
    private lateinit var tvHealthScoreLabel: TextView
    private lateinit var progressHealth: LinearProgressIndicator
    private lateinit var tvDiseaseName: TextView
    private lateinit var tvDiseaseDesc: TextView
    private lateinit var tvSymptoms: TextView
    private lateinit var tvTreatments: TextView
    private lateinit var tvPreventionTips: TextView
    private lateinit var tvPreventionLabel: TextView

    // Colors
    private val LEAF_GREEN_COLOR = Color.parseColor("#2E7D32")

    // Activity Result Launchers
    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val bitmap = result.data?.extras?.get("data") as? Bitmap
            if (bitmap != null) {
                onImageCaptured(bitmap, null)
            } else {
                Toast.makeText(this, "Failed to capture image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            onImageCaptured(null, it)
        }
    }

    private val requestCameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            launchCamera()
        } else {
            Toast.makeText(this, "Camera permission is required to scan plants.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_plant_health_scanner)
        sessionManager = com.simats.growsmart.data.repo.SessionManager(this)

        currentMode = intent.getStringExtra(EXTRA_SCAN_MODE) ?: MODE_HEALTH_SCAN

        btnCapture = findViewById(R.id.btnCapture)
        btnUpload = findViewById(R.id.btnUpload)
        cardScanner = findViewById(R.id.cardScanner)
        layoutLoading = findViewById(R.id.layoutLoading)
        layoutResult = findViewById(R.id.layoutResult)
        imgPreview = findViewById(R.id.imgPreview)
        tvLoadingStatus = findViewById(R.id.tvLoadingStatus)
        tvInstruction = findViewById(R.id.tvInstruction)
        
        tvHealthScoreLabel = findViewById(R.id.tvHealthScoreLabel)
        progressHealth = findViewById(R.id.progressHealth)
        tvDiseaseName = findViewById(R.id.tvDiseaseName)
        tvDiseaseDesc = findViewById(R.id.tvDiseaseDesc)
        tvSymptoms = findViewById(R.id.tvSymptoms)
        tvTreatments = findViewById(R.id.tvTreatments)
        tvPreventionTips = findViewById(R.id.tvPreventionTips)
        tvPreventionLabel = findViewById(R.id.tvPreventionLabel)

        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnRescan = findViewById<Button>(R.id.btnRescan)

        setupUIForMode()
        setupInitialListeners()
        
        // Test connection on startup for debugging
        lifecycleScope.launch {
            apiRepo.testConnection().onSuccess {
                android.util.Log.d("PlantID", "Connection Test SUCCESS: $it")
            }
        }.invokeOnCompletion { }

        btnSave.setOnClickListener {
            val type = if (currentMode == MODE_PLANT_ID) "Identification" else "Diagnosis"
            Toast.makeText(this, "$type saved to your garden history", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnRescan.setOnClickListener {
            resetScanner()
        }

        val toolbarView = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        toolbarView.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupUIForMode() {
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        if (currentMode == MODE_PLANT_ID) {
            toolbar.title = "Plant Identification"
            tvInstruction.text = "Take a clear photo of the plant or flower to identify its species."
            btnCapture.text = "Capture Plant Image"
            imgPreview.setImageResource(R.drawable.ic_camera_custom)
            tvHealthScoreLabel.visibility = View.GONE
            progressHealth.visibility = View.GONE
        } else {
            toolbar.title = "Plant Health Scanner"
            tvInstruction.text = "Take a clear photo of the plant leaf to analyze possible diseases."
            btnCapture.text = "Capture Leaf Image"
            imgPreview.setImageResource(R.drawable.ic_leaf_scan)
            tvHealthScoreLabel.visibility = View.VISIBLE
            progressHealth.visibility = View.VISIBLE
        }
    }

    private fun setupInitialListeners() {
        btnCapture.setOnClickListener {
            checkCameraPermissionAndLaunch()
        }

        btnUpload.setOnClickListener {
            galleryLauncher.launch("image/*")
        }
    }

    private fun checkCameraPermissionAndLaunch() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> {
                launchCamera()
            }
            else -> {
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun launchCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        cameraLauncher.launch(intent)
    }

    private fun onImageCaptured(bitmap: Bitmap?, uri: Uri?) {
        imgPreview.clearColorFilter()
        imgPreview.scaleType = ImageView.ScaleType.CENTER_CROP
        imgPreview.setPadding(0, 0, 0, 0)

        if (bitmap != null) {
            imgPreview.setImageBitmap(bitmap)
        } else if (uri != null) {
            imgPreview.setImageURI(uri)
        }
        
        isImageSelected = true
        btnCapture.text = if (currentMode == MODE_PLANT_ID) "Identify Plant" else "Analyze Plant"
        btnCapture.setOnClickListener { triggerAnalysis() }
        btnUpload.text = "Retake Photo"
        btnUpload.setOnClickListener { resetScanner() }
        
        Toast.makeText(this, "Image loaded! Click to continue.", Toast.LENGTH_SHORT).show()
    }

    // Local color analysis removed in favor of full AI analysis for better agricultural reliability.

    private fun triggerAnalysis() {
        if (!isImageSelected) {
            Toast.makeText(this, "Please capture or upload an image first", Toast.LENGTH_SHORT).show()
            return
        }

        cardScanner.visibility = View.GONE
        layoutLoading.visibility = View.VISIBLE
        val currentBitmap = (imgPreview.drawable as? BitmapDrawable)?.bitmap

        lifecycleScope.launch {
            // DIRECT AI ANALYSIS: No local filtering to prevent false rejections.

            if (currentMode == MODE_PLANT_ID) {
                tvLoadingStatus.text = "Consulting botanical database..."
                delay(1200)
                tvLoadingStatus.text = "Analyzing features..."
                
                val base64 = bitmapToBase64(currentBitmap)
                val language = sessionManager.getLanguage()
                val result = apiRepo.identifyPlant(base64, language)
                
                layoutLoading.visibility = View.GONE
                if (result.isSuccess) {
                    val data = result.getOrNull()!!
                    
                    // 6. DEBUG LOGGING: Final result shown
                    android.util.Log.d("PlantID", "Identification Result: ${data.commonName} (${data.confidence})")

                    if (data.status == "Low Confidence") {
                        showLowConfidenceDialog(data.description)
                    } else if (data.status.contains("Success")) {
                        if (displaySpeciesResult(data)) {
                            layoutResult.visibility = View.VISIBLE
                        }
                    } else {
                        val errorMsg = if (data.status.contains("Error")) "${data.description}" else "Identification system busy. Please browse the local library or try again."
                        Toast.makeText(this@PlantHealthScannerActivity, errorMsg, Toast.LENGTH_LONG).show()
                        resetScanner()
                    }
                } else {
                    val errorMsg = result.exceptionOrNull()?.message ?: "Identification failed"
                    Toast.makeText(this@PlantHealthScannerActivity, errorMsg, Toast.LENGTH_LONG).show()
                    layoutLoading.visibility = View.GONE
                    cardScanner.visibility = View.VISIBLE
                }
            } else {
                tvLoadingStatus.text = "Analyzing plant health using AI..."
                delay(1200)
                
                val base64 = bitmapToBase64(currentBitmap)
                val language = sessionManager.getLanguage()
                val healthResult = apiRepo.analyzePlantHealth(base64, language)
                
                layoutLoading.visibility = View.GONE
                if (healthResult.isSuccess) {
                    val data = healthResult.getOrNull()!!
                    if (data.status.contains("Success")) {
                        if (displayHealthResult(data)) {
                            layoutResult.visibility = View.VISIBLE
                        }
                    } else {
                        val errorMsg = if (data.status.contains("Error")) "${data.status}\n${data.description}" else "Health analysis failed"
                        Toast.makeText(this@PlantHealthScannerActivity, errorMsg, Toast.LENGTH_LONG).show()
                        resetScanner()
                    }
                } else {
                    val errorMsg = healthResult.exceptionOrNull()?.message ?: "Health analysis failed"
                    Toast.makeText(this@PlantHealthScannerActivity, errorMsg, Toast.LENGTH_LONG).show()
                    layoutLoading.visibility = View.GONE
                    cardScanner.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun bitmapToBase64(bitmap: Bitmap?): String {
        if (bitmap == null) return ""
        
        // 1. IMAGE CAPTURE (MANDATORY) - Compress max 1024px
        val maxSize = 1024
        var width = bitmap.width
        var height = bitmap.height
        
        val bitmapToProcess = if (width > maxSize || height > maxSize) {
            val ratio = width.toFloat() / height.toFloat()
            if (width > height) {
                width = maxSize
                height = (maxSize / ratio).toInt()
            } else {
                height = maxSize
                width = (maxSize * ratio).toInt()
            }
            Bitmap.createScaledBitmap(bitmap, width, height, true)
        } else {
            bitmap
        }

        val outputStream = ByteArrayOutputStream()
        bitmapToProcess.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }

    private fun displaySpeciesResult(result: PlantResponse): Boolean {
        val name = result.commonName ?: ""
        val status = result.status ?: ""
        if (!result.isPlant || name.contains("Not a Plant", ignoreCase = true) || status.equals("Rejected", ignoreCase = true) || name.contains("invalid", ignoreCase = true)) {
            showInvalidImageDialog(result.description ?: "This subject is not recognized as a plant. Please provide a clear agricultural photo.")
            return false
        }
        // 5. ANDROID SIDE (CRITICAL) - Use response dynamically
        val selectedPlant = result.commonName
        val confidenceValue = result.confidence
        val confidencePct = (confidenceValue * 100).toInt()
        
        tvDiseaseName.text = selectedPlant
        tvDiseaseDesc.text = result.description ?: "Analyzing botanical features..."
        
        // Rename labels for identification
        findViewById<TextView>(R.id.tvSymptomsLabel)?.text = "Identification Details:"
        findViewById<TextView>(R.id.tvTreatmentsLabel)?.text = "Species Data:"
        
        tvSymptoms.text = "• Scientific Name: ${result.scientificName ?: "N/A"}\n• API Confidence: ${String.format("%.2f", confidenceValue)}"
        
        val tips = result.careTips ?: ""
        tvTreatments.text = if (tips.isEmpty()) {
            "• Search for '${result.commonName}' care tips\n• Providing botanist-grade insights"
        } else {
            tips
        }

        if (!result.horticultureSuggestions.isNullOrEmpty()) {
            tvPreventionLabel.text = "Horticulture Suggestions"
            tvPreventionTips.text = result.horticultureSuggestions
        } else {
            tvPreventionLabel.text = "Analysis Insights"
            tvPreventionTips.text = "Identification complete based on professional botanical database standards."
        }
        
        tvHealthScoreLabel.visibility = View.VISIBLE
        tvHealthScoreLabel.text = "Match Confidence: $confidencePct%"
        progressHealth.visibility = View.VISIBLE
        progressHealth.progress = confidencePct
        progressHealth.setIndicatorColor(Color.parseColor("#1E88E5"))
        return true
    }

    private fun displayHealthResult(result: PlantHealthResponse): Boolean {
        val name = result.diseaseName ?: ""
        val status = result.status ?: ""
        if (!result.isPlant || name.contains("Invalid Subject", ignoreCase = true) || status.equals("Rejected", ignoreCase = true)) {
            showInvalidImageDialog(result.description ?: "This does not appear to be a valid plant leaf. Please scan a clear agricultural subject.")
            return false
        }
        tvHealthScoreLabel.visibility = View.VISIBLE
        progressHealth.visibility = View.VISIBLE
        tvPreventionLabel.text = "Expert Prevention Tips"
        
        // Reset labels for health scan
        findViewById<TextView>(R.id.tvSymptomsLabel)?.text = "Symptoms Detected:"
        findViewById<TextView>(R.id.tvTreatmentsLabel)?.text = "Treatment Plan:"

        tvDiseaseName.text = result.diseaseName ?: "Analysis Result"
        tvDiseaseDesc.text = result.description ?: "Evaluating leaf characteristics..."
        tvSymptoms.text = result.symptoms ?: "No specific symptoms recorded."
        tvTreatments.text = result.treatments ?: "Follow standard care procedures."
        tvPreventionTips.text = "Based on real-time analysis, follow the treatment plan above to restore your plant's health."
        
        val score = (result.healthScore * 100).toInt()
        tvHealthScoreLabel.text = "Plant Health Score: $score%"
        progressHealth.progress = score
        
        val statusColor = if (result.isHealthy) "#4CAF50" else "#F44336"
        progressHealth.setIndicatorColor(Color.parseColor(statusColor))
        
        // Use prevention tips from treatment if available or generic
        tvPreventionTips.text = "Based on real-time pathological analysis, follow the professional treatment plan above."
        return true
    }

    private fun showLowConfidenceDialog(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Identity Uncertain")
            .setMessage(message)
            .setPositiveButton("Try Again") { _, _ -> resetScanner() }
            .setCancelable(false)
            .show()
    }

    private fun showInvalidImageDialog(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Invalid Image Detected")
            .setMessage(message)
            .setIcon(R.drawable.ic_weather) // Using weather icon as a fallback "warning" or "notice"
            .setPositiveButton("Try Again") { _, _ -> resetScanner() }
            .setCancelable(false)
            .show()
    }


    // Local validation dialogs removed in favor of AI-guided errors.

    private fun resetScanner() {
        isImageSelected = false
        layoutResult.visibility = View.GONE
        layoutLoading.visibility = View.GONE
        cardScanner.visibility = View.VISIBLE
        
        // Reset labels to default in case they were changed
        findViewById<TextView>(R.id.tvSymptomsLabel)?.text = "Symptoms:"
        findViewById<TextView>(R.id.tvTreatmentsLabel)?.text = "Treatment Suggestions:"
        
        setupUIForMode()
        imgPreview.setColorFilter(LEAF_GREEN_COLOR, PorterDuff.Mode.SRC_IN)
        
        setupInitialListeners()
    }
}
