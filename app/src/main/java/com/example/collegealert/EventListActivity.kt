package com.example.collegealert

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.collegealert.data.AppDatabase
import com.example.collegealert.data.Event
import kotlinx.coroutines.launch

class EventListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var etSearch: EditText
    private lateinit var spinnerFilter: Spinner
    private lateinit var btnSort: Button

    private var allEvents: List<Event> = emptyList()
    private var soonestFirst = true
    private val filterOptions = arrayOf("All categories", "General", "Exam", "Seminar", "Deadline", "Sports", "Workshop")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_event_list)

        recyclerView = findViewById(R.id.recyclerView)
        tvEmpty = findViewById(R.id.tvEmpty)
        etSearch = findViewById(R.id.etSearch)
        spinnerFilter = findViewById(R.id.spinnerFilter)
        btnSort = findViewById(R.id.btnSort)
        recyclerView.layoutManager = LinearLayoutManager(this)

        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }

        // Search
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                applyFilters()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Filter by category
        spinnerFilter.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, filterOptions)
        spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                applyFilters()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Sort by date
        btnSort.setOnClickListener {
            soonestFirst = !soonestFirst
            btnSort.text = if (soonestFirst) "Sort: Soonest first" else "Sort: Latest first"
            applyFilters()
        }

        findViewById<Button>(R.id.btnAddEvent).setOnClickListener {
            startActivity(Intent(this, AddEventActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadEvents()
    }

    private fun loadEvents() {
        lifecycleScope.launch {
            allEvents = AppDatabase.get(applicationContext).eventDao().getAll()
            applyFilters()
        }
    }

    private fun applyFilters() {
        val query = etSearch.text.toString().trim()
        val category = if (spinnerFilter.selectedItemPosition <= 0) null
        else filterOptions[spinnerFilter.selectedItemPosition]

        var result = allEvents.filter { e ->
            (category == null || e.category == category) &&
                    (query.isEmpty() ||
                            e.title.contains(query, ignoreCase = true) ||
                            e.location.contains(query, ignoreCase = true) ||
                            e.category.contains(query, ignoreCase = true))
        }
        result = if (soonestFirst) result.sortedBy { it.dateTime } else result.sortedByDescending { it.dateTime }
        displayEvents(result)
    }

    private fun displayEvents(events: List<Event>) {
        if (events.isEmpty()) {
            recyclerView.visibility = View.GONE
            tvEmpty.visibility = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            tvEmpty.visibility = View.GONE
            recyclerView.adapter = EventAdapter(
                events,
                onClick = { event ->
                    startActivity(
                        Intent(this, AddEventActivity::class.java)
                            .putExtra(AddEventActivity.EXTRA_ID, event.id)
                    )
                },
                onLongClick = { event -> showDeleteDialog(event) }
            )
        }
    }

    private fun showDeleteDialog(event: Event) {
        AlertDialog.Builder(this)
            .setTitle("Delete Event")
            .setMessage("Delete \"${event.title}\"?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    AppDatabase.get(applicationContext).eventDao().delete(event)
                    NotificationHelper.cancelEvent(applicationContext, event.id)
                    loadEvents()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
