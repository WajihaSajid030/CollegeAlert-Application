package com.example.collegealert

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.collegealert.data.AppDatabase
import com.example.collegealert.data.Assignment
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AssignmentsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var spinnerFilter: Spinner
    private lateinit var btnSort: Button

    private var all: List<Assignment> = emptyList()
    private var soonestFirst = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assignments)

        recyclerView = findViewById(R.id.recyclerView)
        tvEmpty = findViewById(R.id.tvEmpty)
        spinnerFilter = findViewById(R.id.spinnerFilter)
        btnSort = findViewById(R.id.btnSort)
        recyclerView.layoutManager = LinearLayoutManager(this)
        btnSort.text = "Sort: Due soonest"

        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            startActivity(Intent(this, AddAssignmentActivity::class.java))
        }

        // Filter: All / Pending / Done
        spinnerFilter.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item,
            arrayOf("All assignments", "Pending only", "Done only")
        )
        spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                render()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Sort by due date
        btnSort.setOnClickListener {
            soonestFirst = !soonestFirst
            btnSort.text = if (soonestFirst) "Sort: Due soonest" else "Sort: Due latest"
            render()
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        lifecycleScope.launch {
            all = AppDatabase.get(applicationContext).assignmentDao().getAll()
            render()
        }
    }

    private fun render() {
        val filtered = when (spinnerFilter.selectedItemPosition) {
            1 -> all.filter { !it.isDone }
            2 -> all.filter { it.isDone }
            else -> all
        }
        val shown = if (soonestFirst) filtered.sortedBy { it.dueDate } else filtered.sortedByDescending { it.dueDate }

        if (shown.isEmpty()) {
            recyclerView.visibility = View.GONE
            tvEmpty.visibility = View.VISIBLE
            return
        }
        recyclerView.visibility = View.VISIBLE
        tvEmpty.visibility = View.GONE

        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val uiItems = shown.map {
            ListItemUi(
                title = it.title,
                subtitle = "${it.subject} • Due: ${sdf.format(Date(it.dueDate))}",
                tag = if (it.isDone) "Done" else "Pending",
                tagColorRes = if (it.isDone) R.color.tag_teal else R.color.tag_orange
            )
        }
        recyclerView.adapter = SimpleListAdapter(
            uiItems,
            onClick = { pos ->
                startActivity(
                    Intent(this, AddAssignmentActivity::class.java)
                        .putExtra(AddAssignmentActivity.EXTRA_ID, shown[pos].id)
                )
            },
            onLongClick = { pos -> showOptions(shown[pos]) }
        )
    }

    private fun showOptions(item: Assignment) {
        val toggleLabel = if (item.isDone) "Mark as pending" else "Mark as done"
        AlertDialog.Builder(this)
            .setTitle(item.title)
            .setItems(arrayOf(toggleLabel, "Delete")) { _, which ->
                if (which == 0) toggleDone(item) else confirmDelete(item)
            }
            .show()
    }

    private fun toggleDone(item: Assignment) {
        lifecycleScope.launch {
            val updated = item.copy(isDone = !item.isDone)
            AppDatabase.get(applicationContext).assignmentDao().update(updated)
            NotificationHelper.scheduleAssignment(applicationContext, updated)
            loadData()
        }
    }

    private fun confirmDelete(item: Assignment) {
        AlertDialog.Builder(this)
            .setTitle("Delete Assignment")
            .setMessage("Delete \"${item.title}\"?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    AppDatabase.get(applicationContext).assignmentDao().delete(item)
                    NotificationHelper.cancelAssignment(applicationContext, item.id)
                    loadData()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
