package com.example.collegealert

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.collegealert.data.AppDatabase
import com.example.collegealert.data.ExamResult
import kotlinx.coroutines.launch

/** Used for both "Add result" and "Edit result" (when started with EXTRA_ID). */
class AddResultActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "result_id"
    }

    private var editId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_result)

        val etSubject = findViewById<EditText>(R.id.etSubject)
        val etMarks = findViewById<EditText>(R.id.etMarks)
        val etTotal = findViewById<EditText>(R.id.etTotal)
        val btnSave = findViewById<Button>(R.id.btnSave)

        editId = intent.getLongExtra(EXTRA_ID, -1L)
        if (editId != -1L) {
            findViewById<TextView>(R.id.tvHeading).text = "Edit Result"
            btnSave.text = "Update Result"
            lifecycleScope.launch {
                val r = AppDatabase.get(applicationContext).resultDao().getById(editId)
                if (r == null) {
                    Toast.makeText(this@AddResultActivity, "This result no longer exists", Toast.LENGTH_SHORT).show()
                    finish()
                    return@launch
                }
                etSubject.setText(r.subject)
                etMarks.setText(r.marksObtained.toString())
                etTotal.setText(r.totalMarks.toString())
            }
        }

        btnSave.setOnClickListener {
            val subject = Validation.text(etSubject, "Subject", 2, 50)
            val total = Validation.number(etTotal, "Total marks", 1, 1000)
            val marks = Validation.number(etMarks, "Marks obtained", 0, 1000)

            if (marks != null && total != null && marks > total) {
                etMarks.error = "Marks cannot be more than total marks ($total)"
                return@setOnClickListener
            }
            if (subject == null || marks == null || total == null) return@setOnClickListener

            lifecycleScope.launch {
                val dao = AppDatabase.get(applicationContext).resultDao()
                if (editId == -1L) {
                    dao.insert(ExamResult(subject = subject, marksObtained = marks, totalMarks = total))
                } else {
                    dao.update(ExamResult(editId, subject, marks, total))
                }
                finish()
            }
        }
    }
}
