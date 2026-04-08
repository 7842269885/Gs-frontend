package com.simats.growsmart

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar

class GuideTopicDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_guide_topic_detail)

        val title = intent.getStringExtra("TOPIC_TITLE") ?: "Guide Topic"
        val content = intent.getStringExtra("TOPIC_CONTENT") ?: "Details coming soon..."

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = title
        toolbar.setNavigationOnClickListener { finish() }

        findViewById<TextView>(R.id.tvTopicTitle).text = title
        findViewById<TextView>(R.id.tvTopicContent).text = content
    }
}
