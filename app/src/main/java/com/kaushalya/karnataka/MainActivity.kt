package com.kaushalya.karnataka

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray

class MainActivity : AppCompatActivity() {

    private lateinit var rvWorkers: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var adapter: WorkerAdapter
    private val allWorkers = mutableListOf<Worker>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // ✅ This makes the 3-dot menu appear
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Kaushalya Karnataka"

        rvWorkers = findViewById(R.id.recyclerViewWorkers)
        etSearch  = findViewById(R.id.etSearch)

        loadWorkers()

        adapter = WorkerAdapter(allWorkers) { worker ->
            val intent = Intent(this, WorkerProfileActivity::class.java)
            intent.putExtra("workerId", worker.id)
            startActivity(intent)
        }

        rvWorkers.layoutManager = LinearLayoutManager(this)
        rvWorkers.adapter = adapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterWorkers(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(
            R.id.fabAddWorker
        ).setOnClickListener {
            startActivity(Intent(this, AddWorkerActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadWorkers()
        adapter.updateList(allWorkers)
    }

    private fun loadWorkers() {
        allWorkers.clear()
        allWorkers.addAll(WorkerRepository.getAll())

        val prefs        = getSharedPreferences("KaushalyaPrefs", MODE_PRIVATE)
        val workersJson  = prefs.getString("registered_workers", "[]") ?: "[]"
        val workersArray = JSONArray(workersJson)

        for (i in 0 until workersArray.length()) {
            val obj = workersArray.getJSONObject(i)
            allWorkers.add(
                Worker(
                    id          = obj.getString("id"),
                    name        = obj.getString("name"),
                    skill       = obj.getString("skill"),
                    phone       = obj.getString("phone"),
                    costPerDay  = obj.getString("costPerDay"),
                    location    = obj.getString("location"),
                    experience  = obj.getString("experience"),
                    description = obj.getString("description"),
                    rating      = obj.getDouble("rating"),
                    ratingCount = obj.getInt("ratingCount")
                )
            )
        }
    }

    private fun filterWorkers(query: String) {
        val filtered = allWorkers.filter {
            it.skill.contains(query, ignoreCase = true) ||
                    it.location.contains(query, ignoreCase = true) ||
                    it.name.contains(query, ignoreCase = true)
        }
        adapter.updateList(filtered)
    }

    override fun onCreateOptionsMenu(menu: android.view.Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}