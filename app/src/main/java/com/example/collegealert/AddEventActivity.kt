package com.example.collegealert

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.collegealert.data.AppDatabase
import com.example.collegealert.data.Event
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Used for both "Add event" and "Edit event" (when started with EXTRA_ID). */
class AddEventActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "event_id"
    }

    private val categories = arrayOf("General", "Exam", "Seminar", "Deadline", "Sports", "Workshop")
    private var selectedTime: Long = 0
    private var originalTime: Long = 0
    private var editId: Long = -1L
    private lateinit var tvSelectedDate: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_event)

        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etLocation = findViewById<EditText>(R.id.etLocation)
        val spinnerCategory = findViewById<Spinner>(R.id.spinnerCategory)
        val btnSave = findViewById<Button>(R.id.btnSave)
        tvSelectedDate = findViewById(R.id.tvSelectedDate)

        spinnerCategory.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)

        editId = intent.getLongExtra(EXTRA_ID, -1L)
        if (editId != -1L) {
            findViewById<TextView>(R.id.tvHeading).text = "Edit Event"
            btnSave.text = "Update Event"
            lifecycleScope.launch {
                val e = AppDatabase.get(applicationContext).eventDao().getById(editId)
                if (e == null) {
                    Toast.makeText(this@AddEventActivity, "This event no longer exists", Toast.LENGTH_SHORT).show()
                    finish()
                    return@launch
                }
                etTitle.setText(e.title)
                etLocation.setText(e.location)
                spinnerCategory.setSelection(categories.indexOf(e.category).coerceAtLeast(0))
                selectedTime = e.dateTime
                originalTime = e.dateTime
                updateDateLabel()
            }
        }

        findViewById<Button>(R.id.btnPickDate).setOnClickListener {
            val cal = Calendar.getInstance()
            if (selectedTime != 0L) cal.timeInMillis = selectedTime
            DatePickerDialog(this, { _, y, m, d ->
                TimePickerDialog(this, { _, h, min ->
                    cal.set(y, m, d, h, min, 0)
                    cal.set(Calendar.MILLISECOND, 0)
                    selectedTime = cal.timeInMillis
                    updateDateLabel()
                }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false).show()
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        btnSave.setOnClickListener {
            val title = Validation.text(etTitle, "Title", 3, 100)
            val location = Validation.text(etLocation, "Location", 2, 100)

            var dateOk = true
            if (selectedTime == 0L) {
                Toast.makeText(this, "Please pick a date and time", Toast.LENGTH_SHORT).show()
                dateOk = false
            } else if (selectedTime != originalTime && selectedTime < System.currentTimeMillis()) {
                Toast.makeText(this, "Date and time must be in the future", Toast.LENGTH_SHORT).show()
                dateOk = false
            }
            if (title == null || location == null || !dateOk) return@setOnClickListener

            val category = spinnerCategory.selectedItem.toString()
            lifecycleScope.launch {
                val dao = AppDatabase.get(applicationContext).eventDao()
                val saved: Event
                if (editId == -1L) {
                    val newEvent = Event(title = title, location = location, dateTime = selectedTime, category = category)
                    saved = newEvent.copy(id = dao.insert(newEvent))
                } else {
                    saved = Event(editId, title, location, selectedTime, category)
                    dao.update(saved)
                }
                NotificationHelper.scheduleEvent(applicationContext, saved)
                if (!NotificationHelper.canNotify(applicationContext)) {
                    Toast.makeText(
                        applicationContext,
                        "Saved. Reminders are off because notifications are not allowed.",
                        Toast.LENGTH_LONG
                    ).show()
                }
                finish()
            }
        }
    }

    private fun updateDateLabel() {
        tvSelectedDate.text = if (selectedTime == 0L) {
            "No date selected"
        } else {
            SimpleDateFormat("EEE, dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(selectedTime))
        }
    }
}
