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
import com.example.collegealert.data.TimeTableEntry
import kotlinx.coroutines.launch

class TimeTableActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmpty: TextView
    private val dayOrder = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_timetable)

        recyclerView = findViewById(R.id.recyclerView)
        tvEmpty = findViewById(R.id.tvEmpty)
        recyclerView.layoutManager = LinearLayoutManager(this)

        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            startActivity(Intent(this, AddTimeTableActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        lifecycleScope.launch {
            // sorted by day of week, then by start time
            val list = AppDatabase.get(applicationContext).timeTableDao().getAll()
                .sortedWith(compareBy({ dayOrder.indexOf(it.day) }, { it.startMinutes }))

            if (list.isEmpty()) {
                recyclerView.visibility = View.GONE
                tvEmpty.visibility = View.VISIBLE
                return@launch
            }
            recyclerView.visibility = View.VISIBLE
            tvEmpty.visibility = View.GONE

            val uiItems = list.map {
                ListItemUi(
                    title = "${it.subject} (${it.day})",
                    subtitle = "${it.room} • ${it.time}",
                    tag = it.day.take(3),
                    tagColorRes = R.color.tag_teal
                )
            }
            recyclerView.adapter = SimpleListAdapter(
                uiItems,
                onClick = { pos ->
                    startActivity(
                        Intent(this@TimeTableActivity, AddTimeTableActivity::class.java)
                            .putExtra(AddTimeTableActivity.EXTRA_ID, list[pos].id)
                    )
                },
                onLongClick = { pos -> confirmDelete(list[pos]) }
            )
        }
    }

    private fun confirmDelete(item: TimeTableEntry) {
        AlertDialog.Builder(this)
            .setTitle("Delete Class")
            .setMessage("Delete \"${item.subject}\"?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    AppDatabase.get(applicationContext).timeTableDao().delete(item)
                    loadData()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
