package com.example.collegealert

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
import com.example.collegealert.data.TimeTableEntry
import kotlinx.coroutines.launch
import java.util.Locale

/** Used for both "Add class" and "Edit class" (when started with EXTRA_ID). */
class AddTimeTableActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "timetable_id"
    }

    private val days = arrayOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    private var startMinutes = -1
    private var endMinutes = -1
    private var editId: Long = -1L
    private lateinit var etTime: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_timetable)

        val spinnerDay = findViewById<Spinner>(R.id.spinnerDay)
        val etSubject = findViewById<EditText>(R.id.etSubject)
        val etRoom = findViewById<EditText>(R.id.etRoom)
        val btnSave = findViewById<Button>(R.id.btnSave)
        etTime = findViewById(R.id.etTime)

        spinnerDay.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, days)

        editId = intent.getLongExtra(EXTRA_ID, -1L)
        if (editId != -1L) {
            findViewById<TextView>(R.id.tvHeading).text = "Edit Class"
            btnSave.text = "Update Class"
            lifecycleScope.launch {
                val e = AppDatabase.get(applicationContext).timeTableDao().getById(editId)
                if (e == null) {
                    Toast.makeText(this@AddTimeTableActivity, "This class no longer exists", Toast.LENGTH_SHORT).show()
                    finish()
                    return@launch
                }
                spinnerDay.setSelection(days.indexOf(e.day).coerceAtLeast(0))
                etSubject.setText(e.subject)
                etRoom.setText(e.room)
                startMinutes = e.startMinutes
                endMinutes = e.endMinutes
                showTime()
            }
        }

        // Time is chosen with two time pickers (start, then end) - no free-text typing, so no bad formats.
        etTime.setOnClickListener {
            val initStart = if (startMinutes >= 0) startMinutes else 9 * 60
            TimePickerDialog(this, { _, h1, m1 ->
                val chosenStart = h1 * 60 + m1
                val initEnd = if (endMinutes > chosenStart) endMinutes else minOf(chosenStart + 60, 23 * 60 + 59)
                TimePickerDialog(this, { _, h2, m2 ->
                    startMinutes = chosenStart
                    endMinutes = h2 * 60 + m2
                    showTime()
                    if (endMinutes <= startMinutes) {
                        etTime.error = "End time must be after start time"
                    } else {
                        etTime.error = null
                    }
                }, initEnd / 60, initEnd % 60, false).apply { setTitle("Select END time") }.show()
            }, initStart / 60, initStart % 60, false).apply { setTitle("Select START time") }.show()
        }

        btnSave.setOnClickListener {
            val subject = Validation.text(etSubject, "Subject", 2, 50)
            val room = Validation.text(etRoom, "Room", 1, 20)

            var timeOk = true
            if (startMinutes < 0 || endMinutes < 0) {
                etTime.error = "Please choose start and end time"
                timeOk = false
            } else if (endMinutes <= startMinutes) {
                etTime.error = "End time must be after start time"
                timeOk = false
            }
            if (subject == null || room == null || !timeOk) return@setOnClickListener

            val entry = TimeTableEntry(
                id = if (editId == -1L) 0 else editId,
                day = spinnerDay.selectedItem.toString(),
                subject = subject,
                room = room,
                time = timeText(),
                startMinutes = startMinutes,
                endMinutes = endMinutes
            )
            lifecycleScope.launch {
                val dao = AppDatabase.get(applicationContext).timeTableDao()
                if (editId == -1L) dao.insert(entry) else dao.update(entry)
                finish()
            }
        }
    }

    private fun showTime() {
        etTime.setText(timeText())
    }

    private fun timeText(): String =
        if (startMinutes < 0 || endMinutes < 0) "" else "${format(startMinutes)} - ${format(endMinutes)}"

    private fun format(minutes: Int): String {
        val h24 = minutes / 60
        val m = minutes % 60
        val h12 = if (h24 % 12 == 0) 12 else h24 % 12
        val ampm = if (h24 < 12) "AM" else "PM"
        return String.format(Locale.US, "%02d:%02d %s", h12, m, ampm)
    }
}
