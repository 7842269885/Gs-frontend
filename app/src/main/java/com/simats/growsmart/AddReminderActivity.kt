package com.simats.growsmart

import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.textfield.TextInputEditText
import com.simats.growsmart.data.models.Notification
import com.simats.growsmart.data.models.Reminder
import java.util.*
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class AddReminderActivity : AppCompatActivity() {

    private lateinit var etTitle: TextInputEditText
    private lateinit var etMessage: TextInputEditText
    private lateinit var etTime: TextInputEditText
    private lateinit var spinnerType: AutoCompleteTextView
    private lateinit var spinnerRepeat: AutoCompleteTextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_reminder)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        etTitle = findViewById(R.id.etTitle)
        etMessage = findViewById(R.id.etMessage)
        etTime = findViewById(R.id.etTime)
        spinnerType = findViewById(R.id.spinnerType)
        spinnerRepeat = findViewById(R.id.spinnerRepeat)

        setupSpinners()

        etTime.setOnClickListener {
            showTimePicker()
        }

        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            addReminder()
        }
    }

    private fun setupSpinners() {
        val types = arrayOf("WATER", "FERTILIZE", "HARVEST")
        val adapterType = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, types)
        spinnerType.setAdapter(adapterType)
        spinnerType.setText(types[0], false)

        val repeats = arrayOf("None", "Daily", "Weekly")
        val adapterRepeat = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, repeats)
        spinnerRepeat.setAdapter(adapterRepeat)
        spinnerRepeat.setText(repeats[0], false)
    }

    private fun showTimePicker() {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        TimePickerDialog(this, { _, h, m ->
            val amPm = if (h < 12) "AM" else "PM"
            val displayHour = if (h > 12) h - 12 else if (h == 0) 12 else h
            etTime.setText(String.format("%02d:%02d %s", displayHour, m, amPm))
        }, hour, minute, false).show()
    }

    private fun addReminder() {
        val title = etTitle.text.toString()
        val message = etMessage.text.toString()
        val time = etTime.text.toString()
        val type = spinnerType.text.toString()
        val repeat = spinnerRepeat.text.toString()

        if (title.isEmpty() || time.isEmpty()) {
            Toast.makeText(this, "Title and Time are required", Toast.LENGTH_SHORT).show()
            return
        }

        val sessionManager = com.simats.growsmart.data.repo.SessionManager(this)
        val userId = sessionManager.getUserId()
        val apiRepo = com.simats.growsmart.data.repo.ApiRepository()

        lifecycleScope.launch {
            val notificationDto = com.simats.growsmart.data.remote.NotificationDto(
                userId = userId,
                title = title,
                message = message,
                type = type,
                isRead = false,
                createdAt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US).format(java.util.Date())
            )

            val result = apiRepo.createNotification(notificationDto)
            if (result.isSuccess) {
                Toast.makeText(this@AddReminderActivity, "Reminder added successfully", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@AddReminderActivity, "Failed: ${result.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
