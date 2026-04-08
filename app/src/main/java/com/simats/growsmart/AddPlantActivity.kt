package com.simats.growsmart

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.simats.growsmart.data.models.UserPlant
import com.simats.growsmart.data.repo.MockRepository
import java.text.SimpleDateFormat
import java.util.*
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class AddPlantActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_plant)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        val etPlantName = findViewById<TextInputEditText>(R.id.etPlantName)
        val etPlantingDate = findViewById<TextInputEditText>(R.id.etPlantingDate)
        val etNotes = findViewById<TextInputEditText>(R.id.etNotes)
        val spinnerFrequency = findViewById<AutoCompleteTextView>(R.id.spinnerFrequency)
        val btnSave = findViewById<MaterialButton>(R.id.btnSavePlant)

        // Setup Date Picker
        val calendar = Calendar.getInstance()
        val dateSetListener = DatePickerDialog.OnDateSetListener { _, year, month, day ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, day)
            val format = "dd/MM/yyyy"
            val sdf = SimpleDateFormat(format, Locale.US)
            etPlantingDate.setText(sdf.format(calendar.time))
        }

        etPlantingDate.setOnClickListener {
            DatePickerDialog(this, dateSetListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        // Setup Frequency Dropdown
        val frequencies = arrayOf("Daily", "Twice Daily", "Every Alternate Day", "Weekly")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, frequencies)
        spinnerFrequency.setAdapter(adapter)

        btnSave.setOnClickListener {
            val name = etPlantName.text.toString()
            val date = etPlantingDate.text.toString()
            
            if (name.isEmpty() || date.isEmpty()) {
                Toast.makeText(this, "Please fill in all mandatory fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnSave.isEnabled = false
            btnSave.text = "Saving..."

            val sessionManager = com.simats.growsmart.data.repo.SessionManager(this@AddPlantActivity)
            val userId = sessionManager.getUserId()
            
            val apiRepo = com.simats.growsmart.data.repo.ApiRepository()
            lifecycleScope.launch {
                // Convert dd/MM/yyyy to yyyy-MM-dd for backend compatibility
                val inputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.US)
                val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val isoDate = try {
                    val parsedDate = inputFormat.parse(date)
                    outputFormat.format(parsedDate!!)
                } catch (e: Exception) {
                    date // fallback if parsing fails
                }

                val plantDto = com.simats.growsmart.data.remote.PlantDto(
                    userId = userId,
                    name = name,
                    datePlanted = isoDate,
                    waterFrequencyDays = if(spinnerFrequency.text.toString().contains("Daily")) 1 else 3
                )

                val result = apiRepo.addPlant(plantDto)

                btnSave.isEnabled = true
                btnSave.text = "Save Plant"

                if (result.isSuccess) {
                    Toast.makeText(this@AddPlantActivity, "$name added to SQL backend!", Toast.LENGTH_LONG).show()
                    finish()
                } else {
                    val errorMsg = result.exceptionOrNull()?.message ?: "Unknown Error"
                    android.app.AlertDialog.Builder(this@AddPlantActivity)
                        .setTitle("Plant Add Failed")
                        .setMessage("Details: $errorMsg")
                        .setPositiveButton("OK", null)
                        .show()
                }
            }
        }
    }
}
