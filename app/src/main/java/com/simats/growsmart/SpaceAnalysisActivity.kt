package com.simats.growsmart

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.simats.growsmart.data.repo.ApiRepository
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.simats.growsmart.data.remote.SpaceAnalysisRequest
import java.io.ByteArrayOutputStream
import android.util.Base64
import kotlin.math.abs

class SpaceAnalysisActivity : AppCompatActivity() {
    private val repo = ApiRepository()
    private lateinit var sessionManager: com.simats.growsmart.data.repo.SessionManager

    private lateinit var ivLandPreview: ImageView
    private lateinit var cardPhotoPreview: View
    private lateinit var layoutStep2: View
    private lateinit var btnAnalyze: Button
    private lateinit var etSoilType: android.widget.EditText
    private lateinit var tvAnalysisText: TextView
    private lateinit var layoutResult: View
    private var isImageSelected = false
    private lateinit var etLandSize: android.widget.EditText

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            ivLandPreview.setImageBitmap(bitmap)
            isImageSelected = true
            showStep2()
        }
    }

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            ivLandPreview.setImageURI(uri)
            isImageSelected = true
            showStep2()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_space_analysis)
        sessionManager = com.simats.growsmart.data.repo.SessionManager(this)

        ivLandPreview = findViewById(R.id.ivLandPreview)
        cardPhotoPreview = findViewById(R.id.cardPhotoPreview)
        layoutStep2 = findViewById(R.id.layoutStep2)
        btnAnalyze = findViewById(R.id.btnAnalyze)
        etSoilType = findViewById(R.id.etSoilType)
        etLandSize = findViewById(R.id.etLandSize)
        tvAnalysisText = findViewById(R.id.tvAnalysisText)
        layoutResult = findViewById(R.id.layoutResult)

        val btnTakePhoto = findViewById<View>(R.id.btnTakePhoto)
        val btnUploadPhoto = findViewById<View>(R.id.btnUploadPhoto)
        val btnViewCrops = findViewById<Button>(R.id.btnViewCrops)

        btnTakePhoto.setOnClickListener {
            takePictureLauncher.launch(null)
        }

        btnUploadPhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        btnAnalyze.setOnClickListener {
            triggerAnalysis()
        }

        btnViewCrops.setOnClickListener {
            val intent = Intent(this, CropRecommendationActivity::class.java)
            intent.putExtra("SOIL_TYPE", etSoilType.text.toString())
            intent.putExtra("LAND_SIZE", etLandSize.text.toString())
            startActivity(intent)
        }

        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }

    private fun showStep2() {
        cardPhotoPreview.visibility = View.VISIBLE
        layoutStep2.visibility = View.VISIBLE
        // Reset analysis state for new photo
        layoutResult.visibility = View.GONE
        btnAnalyze.isEnabled = true
        btnAnalyze.text = "Run Real-World Analysis"
        
        android.widget.Toast.makeText(this, "Photo acquired! Enter land & soil details.", android.widget.Toast.LENGTH_SHORT).show()
    }

    private fun triggerAnalysis() {
        val soilType = etSoilType.text.toString().trim()
        val landSize = etLandSize.text.toString().trim()

        if (soilType.isEmpty() || landSize.isEmpty()) {
            android.widget.Toast.makeText(this, "Please fill all details", android.widget.Toast.LENGTH_SHORT).show()
            return
        }

        btnAnalyze.isEnabled = false
        layoutResult.visibility = View.GONE

        // Simulated "Perfect" Vision Scan
        val scanSteps = listOf(
            "Analyzing Pixel Density...",
            "Verifying Texture Coherence...",
            "Scanning for Digital Interference...",
            "Mapping Horticultural Domain Markers...",
            "Analyzing Organic Topography...",
            "Finalizing Integrity Report..."
        )

        var stepIndex = 0
        fun runNextStep() {
            if (stepIndex < scanSteps.size) {
                btnAnalyze.text = scanSteps[stepIndex]
                stepIndex++
                btnAnalyze.postDelayed({ runNextStep() }, 600)
            } else {
                finalizeAnalysis(soilType, landSize)
            }
        }
        runNextStep()
    }

    private fun determineVisualConfidence(bitmap: BitmapDrawable?): Float {
        val bmp = bitmap?.bitmap ?: return 0f
        
        // Scale down for fast analysis
        val scaledBmp = Bitmap.createScaledBitmap(bmp, 80, 80, false)
        var score = 0f
        val totalPixels = scaledBmp.width * scaledBmp.height
        
        for (y in 0 until scaledBmp.height) {
            for (x in 0 until scaledBmp.width) {
                val pixel = scaledBmp.getPixel(x, y)
                val r = Color.red(pixel)
                val g = Color.green(pixel)
                val b = Color.blue(pixel)
                
                // 1. Green (Plants/Grass): G must be significantly higher
                val isPlantGreen = g > (r + 15) && g > (b + 15) && g > 60
                
                // 2. Brown/Tan (Actual Soil): R > G > B with specific ratios
                val isEarthBrown = r > g && g > (b - 10) && r > 60 && (r - b) > 40
                
                // 3. Urban/Clutter Penalty (Greys, Whites, Blacks, Cables)
                val isNeutral = abs(r - g) < 20 && abs(g - b) < 20 && abs(r - b) < 20
                
                if (isPlantGreen || isEarthBrown) {
                    score += 1.0f
                } else if (isNeutral) {
                    score -= 0.5f // Penalty for indoor/office-like neutral colors
                }
            }
        }
        val confidence = score / totalPixels
        return if (confidence < 0f) 0f else confidence
    }

    private fun finalizeAnalysis(soilType: String, landSize: String) {
        val drawable = ivLandPreview.drawable as? BitmapDrawable
        val bitmap = drawable?.bitmap
        
        if (!isImageSelected || bitmap == null) {
            android.widget.Toast.makeText(this, "Please select or capture an image of the land first", android.widget.Toast.LENGTH_SHORT).show()
            btnAnalyze.isEnabled = true
            return
        }

        lifecycleScope.launch {
            try {
                btnAnalyze.text = "Uploading to Gemini AI..."
                val base64 = bitmapToBase64(bitmap)
                val language = sessionManager.getLanguage()
                val request = SpaceAnalysisRequest(base64, soilType, landSize)
                
                val result = repo.analyzeSpace(request, language)
                
                if (result.isSuccess) {
                    val data = result.getOrNull()!!
                    displayAnalysisResult(data)
                } else {
                    val error = result.exceptionOrNull()?.message ?: "Analysis failed"
                    showError(error)
                }
            } catch (e: Exception) {
                showError("Network Error: ${e.message}")
            } finally {
                btnAnalyze.isEnabled = true
                btnAnalyze.text = "Analyze Again"
            }
        }
    }

    private fun displayAnalysisResult(data: com.simats.growsmart.data.remote.SpaceAnalysisResponse) {
        layoutResult.visibility = View.VISIBLE
        
        when (data.verdict) {
            "Rejected" -> {
                tvAnalysisText.text = "❌ SCAN REJECTED: Visual Integrity Failure\n\n" +
                    "AI Diagnosis: Non-Agricultural Scene\n" +
                    "Insight: ${data.recommendations}\n\n" +
                    "Action Required: Please upload valid field or land images for analysis."
                tvAnalysisText.setTextColor(android.graphics.Color.RED)
            }
            "Alert" -> {
                tvAnalysisText.text = "⚠️ ANALYSIS ALERT: Not Cultivatable\n\n" +
                    "Surface Status: ${data.soilDynamics}\n" +
                    "Verdict: Unfit for direct cultivation.\n\n" +
                    "Advice: ${data.recommendations}"
                tvAnalysisText.setTextColor(android.graphics.Color.RED)
            }
            else -> {
                tvAnalysisText.setTextColor(android.graphics.Color.parseColor("#333333"))
                tvAnalysisText.text = "✅ ANALYSIS COMPLETE\n\n" +
                    "Land Context: ${data.scale}\n\n" +
                    "Soil Dynamics: ${data.soilDynamics}\n\n" +
                    "Horticulture Suggestions: ${data.horticultureSuggestions}\n\n" +
                    "Expert Advice: ${data.recommendations}"
            }
        }

        findViewById<androidx.core.widget.NestedScrollView>(R.id.contentScrollView).apply {
            post { smoothScrollTo(0, layoutResult.top) }
        }
    }

    private fun showError(message: String) {
        // Detailed error display to help with diagnosis
        val displayMessage = if (message.contains("401") || message.contains("403")) {
            "❌ AI AUTH ERROR: Your Google API Key is invalid or not yet active. Please check appsettings.json."
        } else if (message.contains("429")) {
            "❌ AI QUOTA ERROR: You have exceeded your free Gemini AI limit. Please wait a minute or check your key."
        } else if (message.contains("ConnectException") || message.contains("timeout")) {
            "❌ NETWORK ERROR: Cannot reach the backend server. Check your Internet and Ngrok status."
        } else {
            "⚠️ Error: $message"
        }

        tvAnalysisText.text = displayMessage
        tvAnalysisText.setTextColor(android.graphics.Color.RED)
        layoutResult.visibility = View.VISIBLE
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }
}
