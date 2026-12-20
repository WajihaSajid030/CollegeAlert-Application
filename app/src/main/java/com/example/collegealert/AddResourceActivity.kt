package com.example.collegealert

import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.collegealert.data.AppDatabase
import com.example.collegealert.data.Resource
import kotlinx.coroutines.launch

/** Used for both "Add resource" and "Edit resource" (when started with EXTRA_ID). */
class AddResourceActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "resource_id"
    }

    private var editId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_resource)

        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etDescription = findViewById<EditText>(R.id.etDescription)
        val etLink = findViewById<EditText>(R.id.etLink)
        val btnSave = findViewById<Button>(R.id.btnSave)

        editId = intent.getLongExtra(EXTRA_ID, -1L)
        if (editId != -1L) {
            findViewById<TextView>(R.id.tvHeading).text = "Edit Resource"
            btnSave.text = "Update Resource"
            lifecycleScope.launch {
                val r = AppDatabase.get(applicationContext).resourceDao().getById(editId)
                if (r == null) {
                    Toast.makeText(this@AddResourceActivity, "This resource no longer exists", Toast.LENGTH_SHORT).show()
                    finish()
                    return@launch
                }
                etTitle.setText(r.title)
                etDescription.setText(r.description)
                etLink.setText(r.link)
            }
        }

        btnSave.setOnClickListener {
            val title = Validation.text(etTitle, "Title", 2, 100)
            val desc = Validation.text(etDescription, "Description", 2, 300, required = false)
            val link = Validation.text(etLink, "Link", 4, 300, required = false)

            if (link != null && link.isNotEmpty() && !Patterns.WEB_URL.matcher(link).matches()) {
                etLink.error = "Enter a valid link, e.g. https://example.com"
                return@setOnClickListener
            }
            if (title == null || desc == null || link == null) return@setOnClickListener

            lifecycleScope.launch {
                val dao = AppDatabase.get(applicationContext).resourceDao()
                if (editId == -1L) {
                    dao.insert(Resource(title = title, description = desc, link = link))
                } else {
                    dao.update(Resource(editId, title, desc, link))
                }
                finish()
            }
        }
    }
}
