package com.example.collegealert

import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.collegealert.data.AppDatabase
import com.example.collegealert.data.Resource
import kotlinx.coroutines.launch

class ResourcesActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_resources)

        recyclerView = findViewById(R.id.recyclerView)
        tvEmpty = findViewById(R.id.tvEmpty)
        recyclerView.layoutManager = LinearLayoutManager(this)

        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            startActivity(Intent(this, AddResourceActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        lifecycleScope.launch {
            val list = AppDatabase.get(applicationContext).resourceDao().getAll()
            if (list.isEmpty()) {
                recyclerView.visibility = View.GONE
                tvEmpty.visibility = View.VISIBLE
                return@launch
            }
            recyclerView.visibility = View.VISIBLE
            tvEmpty.visibility = View.GONE

            val uiItems = list.map {
                ListItemUi(
                    title = it.title,
                    subtitle = it.description.ifBlank { it.link },
                    tag = if (it.link.isNotBlank()) "Link" else "Note",
                    tagColorRes = if (it.link.isNotBlank()) R.color.tag_purple else R.color.text_grey
                )
            }
            recyclerView.adapter = SimpleListAdapter(
                uiItems,
                onClick = { pos ->
                    startActivity(
                        Intent(this@ResourcesActivity, AddResourceActivity::class.java)
                            .putExtra(AddResourceActivity.EXTRA_ID, list[pos].id)
                    )
                },
                onLongClick = { pos -> showOptions(list[pos]) }
            )
        }
    }

    private fun showOptions(item: Resource) {
        val hasLink = item.link.isNotBlank()
        val options = if (hasLink) arrayOf("Open link", "Delete") else arrayOf("Delete")
        AlertDialog.Builder(this)
            .setTitle(item.title)
            .setItems(options) { _, which ->
                if (hasLink && which == 0) openLink(item.link) else confirmDelete(item)
            }
            .show()
    }

    private fun openLink(link: String) {
        val url = if (link.startsWith("http://") || link.startsWith("https://")) link else "https://$link"
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No app found to open this link", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Could not open this link", Toast.LENGTH_SHORT).show()
        }
    }

    private fun confirmDelete(item: Resource) {
        AlertDialog.Builder(this)
            .setTitle("Delete Resource")
            .setMessage("Delete \"${item.title}\"?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    AppDatabase.get(applicationContext).resourceDao().delete(item)
                    loadData()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
