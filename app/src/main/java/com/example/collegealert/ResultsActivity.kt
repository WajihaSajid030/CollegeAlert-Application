package com.example.collegealert

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.collegealert.data.AppDatabase
import com.example.collegealert.data.ExamResult
import kotlinx.coroutines.launch

class ResultsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_results)

        recyclerView = findViewById(R.id.recyclerView)
        tvEmpty = findViewById(R.id.tvEmpty)
        recyclerView.layoutManager = LinearLayoutManager(this)

        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            startActivity(Intent(this, AddResultActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        lifecycleScope.launch {
            val list = AppDatabase.get(applicationContext).resultDao().getAll()
            if (list.isEmpty()) {
                recyclerView.visibility = View.GONE
                tvEmpty.visibility = View.VISIBLE
                return@launch
            }
            recyclerView.visibility = View.VISIBLE
            tvEmpty.visibility = View.GONE

            val uiItems = list.map {
                val percentage = if (it.totalMarks > 0) (it.marksObtained * 100) / it.totalMarks else 0
                val grade = when {
                    percentage >= 85 -> "A+"
                    percentage >= 70 -> "A"
                    percentage >= 60 -> "B"
                    percentage >= 50 -> "C"
                    else -> "D"
                }
                val color = if (percentage >= 60) R.color.tag_teal else R.color.tag_orange
                ListItemUi(
                    title = it.subject,
                    subtitle = "${it.marksObtained}/${it.totalMarks} ($percentage%)",
                    tag = grade,
                    tagColorRes = color
                )
            }
            recyclerView.adapter = SimpleListAdapter(
                uiItems,
                onClick = { pos ->
                    startActivity(
                        Intent(this@ResultsActivity, AddResultActivity::class.java)
                            .putExtra(AddResultActivity.EXTRA_ID, list[pos].id)
                    )
                },
                onLongClick = { pos -> confirmDelete(list[pos]) }
            )
        }
    }

    private fun confirmDelete(item: ExamResult) {
        AlertDialog.Builder(this)
            .setTitle("Delete Result")
            .setMessage("Delete \"${item.subject}\"?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    AppDatabase.get(applicationContext).resultDao().delete(item)
                    loadData()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
