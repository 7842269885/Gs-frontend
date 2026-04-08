package com.simats.growsmart

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar

class LegalActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_legal)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressed() }

        val type = intent.getStringExtra("TYPE") ?: "TERMS"
        val title = findViewById<TextView>(R.id.tvLegalTitle)
        val content = findViewById<TextView>(R.id.tvLegalContent)

        if (type == "TERMS") {
            title.text = "Terms & Conditions"
            content.text = "Welcome to GrowSmart. By using this app, you agree to our terms. We provide horticultural advice and garden management tools. You are responsible for the health of your plants. Our AI recommendations are for guidance only.\n\n1. User Responsibility: You must provide accurate information.\n2. Privacy: Your data is protected as per our privacy policy.\n3. Content: All content provided is property of GrowSmart."
        } else {
            title.text = "Privacy Policy"
            content.text = "Your privacy is important to us. GrowSmart collects data about your garden and location to provide better recommendations. We do not sell your personal data to third parties.\n\nData usage:\n- Location: To fetch local weather alerts.\n- Garden Data: To provide optimized care tips.\n- Profile Info: For personalizing your experience."
        }
    }
}
