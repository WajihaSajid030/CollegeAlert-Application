package com.example.collegealert

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.collegealert.data.AppDatabase
import com.example.collegealert.data.Assignment
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Used for both "Add assignment" and "Edit assignment" (when started with EXTRA_ID). */
class AddAssignmentActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "assignment_id"
    }

    private var selectedDate: Long = 0
    private var originalDate: Long = 0
    private var editId: Long = -1L
    private var editIsDone = false
    private lateinit var tvSelectedDate: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_assignment)

        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etSubject = findViewById<EditText>(R.id.etSubject)
        val btnSave = findViewById<Button>(R.id.btnSave)
        tvSelectedDate = findViewById(R.id.tvSelectedDate)

        editId = intent.getLongExtra(EXTRA_ID, -1L)
        if (editId != -1L) {
            findViewById<TextView>(R.id.tvHeading).text = "Edit Assignment"
            btnSave.text = "Update Assignment"
            lifecycleScope.launch {
                val a = AppDatabase.get(applicationContext).assignmentDao().getById(editId)
                if (a == null) {
                    Toast.makeText(this@AddAssignmentActivity, "This assignment no longer exists", Toast.LENGTH_SHORT).show()
                    finish()
                    return@launch
                }
                etTitle.setText(a.title)
                etSubject.setText(a.subject)
                selectedDate = a.dueDate
                originalDate = a.dueDate
                editIsDone = a.isDone
                updateDateLabel()
            }
        }

        findViewById<Button>(R.id.btnPickDate).setOnClickListener {
            val cal = Calendar.getInstance()
            if (selectedDate != 0L) cal.timeInMillis = selectedDate
            DatePickerDialog(this, { _, y, m, d ->
                cal.set(y, m, d, 0, 0, 0)
                cal.set(Calendar.MILLISECOND, 0)
                selectedDate = cal.timeInMillis
                updateDateLabel()
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        btnSave.setOnClickListener {
            val title = Validation.text(etTitle, "Title", 3, 100)
            val subject = Validation.text(etSubject, "Subject", 2, 50)

            var dateOk = true
            if (selectedDate == 0L) {
                Toast.makeText(this, "Please pick a due date", Toast.LENGTH_SHORT).show()
                dateOk = false
            } else if (selectedDate != originalDate && selectedDate < startOfToday()) {
                Toast.makeText(this, "Due date cannot be in the past", Toast.LENGTH_SHORT).show()
                dateOk = false
            }
            if (title == null || subject == null || !dateOk) return@setOnClickListener

            lifecycleScope.launch {
                val dao = AppDatabase.get(applicationContext).assignmentDao()
                val saved: Assignment
                if (editId == -1L) {
                    val newItem = Assignment(title = title, subject = subject, dueDate = selectedDate)
                    saved = newItem.copy(id = dao.insert(newItem))
                } else {
                    saved = Assignment(editId, title, subject, selectedDate, editIsDone)
                    dao.update(saved)
                }
                NotificationHelper.scheduleAssignment(applicationContext, saved)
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

    private fun startOfToday(): Long {
        val c = Calendar.getInstance()
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private fun updateDateLabel() {
        tvSelectedDate.text = if (selectedDate == 0L) {
            "No date selected"
        } else {
            "Due: " + SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(Date(selectedDate))
        }
    }
}
