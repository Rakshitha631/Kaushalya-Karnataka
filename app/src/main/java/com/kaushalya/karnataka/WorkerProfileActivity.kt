package com.kaushalya.karnataka

import android.content.Intent
import android.content.SharedPreferences
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class WorkerProfileActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var serviceAdapter: ServiceCardAdapter
    private lateinit var reviewAdapter: ReviewAdapter
    private val serviceList = mutableListOf<ServiceCard>()
    private val reviewList  = mutableListOf<Review>()
    private var workerId    = "1"
    private var isOwner     = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_worker_profile)

        prefs    = getSharedPreferences("KaushalyaPrefs", MODE_PRIVATE)
        workerId = intent.getStringExtra("workerId") ?: "1"

        val tvName           = findViewById<TextView>(R.id.tvName)
        val tvSkill          = findViewById<TextView>(R.id.tvSkill)
        val tvLocation       = findViewById<TextView>(R.id.tvLocation)
        val tvPhone          = findViewById<TextView>(R.id.tvPhone)
        val tvExperience     = findViewById<TextView>(R.id.tvExperience)
        val tvDescription    = findViewById<TextView>(R.id.tvDescription)
        val ratingBar        = findViewById<RatingBar>(R.id.ratingBar)
        val tvRatingCount    = findViewById<TextView>(R.id.tvRatingCount)
        val btnRate          = findViewById<Button>(R.id.btnRate)
        val btnHireMe        = findViewById<Button>(R.id.btnHireMe)
        val btnWhatsApp      = findViewById<Button>(R.id.btnWhatsApp)
        val btnEditProfile   = findViewById<Button>(R.id.btnEditProfile)
        val btnAddService    = findViewById<Button>(R.id.btnAddService)
        val rvServices       = findViewById<RecyclerView>(R.id.rvServices)
        val rvReviews        = findViewById<RecyclerView>(R.id.rvReviews)
        val layoutWorkImages = findViewById<LinearLayout>(R.id.layoutWorkImages)
        val tvWorkPhotosLabel = findViewById<TextView>(R.id.tvWorkPhotosLabel)

        // Find worker
        var worker: Worker? = null
        var workImagesArray: JSONArray? = null

        val workersJson  = prefs.getString("registered_workers", "[]") ?: "[]"
        val workersArray = JSONArray(workersJson)

        for (i in 0 until workersArray.length()) {
            val obj = workersArray.getJSONObject(i)
            if (obj.getString("id") == workerId) {
                worker = Worker(
                    id          = obj.getString("id"),
                    name        = obj.getString("name"),
                    skill       = obj.getString("skill"),
                    location    = obj.getString("location"),
                    phone       = obj.getString("phone"),
                    experience  = obj.getString("experience"),
                    description = obj.getString("description"),
                    costPerDay  = obj.getString("costPerDay"),
                    rating      = obj.getDouble("rating"),
                    ratingCount = obj.getInt("ratingCount")
                )
                workImagesArray = obj.optJSONArray("workImages")
                break
            }
        }

        if (worker == null) {
            worker = WorkerRepository.getAll().find { it.id == workerId }
                ?: WorkerRepository.getAll().first()
        }

        // Check if logged in user is this worker
        val loggedInPhone = prefs.getString("user_phone", "") ?: ""
        isOwner = loggedInPhone == worker.phone

        // Set details
        tvName.text        = worker.name
        tvSkill.text       = "Skill: ${worker.skill}"
        tvLocation.text    = "📍 ${worker.location}"
        tvPhone.text       = "📞 ${worker.phone}"
        tvExperience.text  = "Experience: ${worker.experience}"
        tvDescription.text = worker.description +
                if (worker.costPerDay.isNotEmpty()) "\n💰 Cost: ₹${worker.costPerDay}/day" else ""

        // Load reviews and calculate average rating
        loadReviews(worker.name)
        val avgRating = if (reviewList.isEmpty()) worker.rating.toFloat()
        else reviewList.map { it.rating }.average().toFloat()
        ratingBar.rating   = avgRating
        tvRatingCount.text = "(${reviewList.size} ratings)"

        // Show edit button if owner
        if (isOwner) {
            btnEditProfile.visibility = View.VISIBLE
            btnAddService.visibility  = View.VISIBLE
        }

        // Setup Service Cards
        serviceAdapter = ServiceCardAdapter(
            serviceList,
            isOwner,
            onEdit   = { service, pos -> showEditServiceDialog(service, pos, worker.name) },
            onDelete = { pos -> deleteService(pos, worker.name) }
        )
        rvServices.layoutManager = LinearLayoutManager(this)
        rvServices.adapter       = serviceAdapter
        loadServices(worker.name)

        // Setup Reviews
        reviewAdapter = ReviewAdapter(reviewList)
        rvReviews.layoutManager = LinearLayoutManager(this)
        rvReviews.adapter       = reviewAdapter

        // Buttons
        btnHireMe.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL)
            intent.data = Uri.parse("tel:${worker.phone}")
            startActivity(intent)
        }

        btnWhatsApp.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse("https://wa.me/91${worker.phone}")
            startActivity(intent)
        }

        btnAddService.setOnClickListener {
            showAddServiceDialog(worker.name)
        }

        // Rate + Review
        btnRate.setOnClickListener {
            val dialogView      = layoutInflater.inflate(R.layout.dialog_rating, null)
            val dialogRatingBar = dialogView.findViewById<RatingBar>(R.id.dialogRatingBar)
            val etComment       = dialogView.findViewById<EditText>(R.id.etComment)

            android.app.AlertDialog.Builder(this)
                .setTitle("Rate ${worker.name}")
                .setView(dialogView)
                .setPositiveButton("Submit") { _, _ ->
                    val newRating = dialogRatingBar.rating
                    val comment   = etComment.text.toString().trim()
                    val loggedInName = prefs.getString("user_name", "Anonymous") ?: "Anonymous"
                    val timestamp    = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())

                    val review = Review(loggedInName, comment.ifEmpty { "👍 Recommended!" }, newRating, timestamp)
                    saveReview(worker.name, review)
                    reviewAdapter.addReview(review)

                    // Recalculate average
                    val newAvg = reviewList.map { it.rating }.average().toFloat()
                    ratingBar.rating   = newAvg
                    tvRatingCount.text = "(${reviewList.size} ratings)"

                    Toast.makeText(this, "Thanks for rating $newRating ⭐", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // Work images
        if (workImagesArray != null && workImagesArray.length() > 0) {
            for (j in 0 until workImagesArray.length()) {
                try {
                    val base64 = workImagesArray.getString(j)
                    val bytes  = Base64.decode(base64, Base64.DEFAULT)
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)

                    val imageView = ImageView(this)
                    val params    = LinearLayout.LayoutParams(400, LinearLayout.LayoutParams.MATCH_PARENT)
                    params.setMargins(8, 0, 8, 0)
                    imageView.layoutParams = params
                    imageView.scaleType    = ImageView.ScaleType.CENTER_CROP
                    imageView.setImageBitmap(bitmap)
                    imageView.setOnClickListener {
                        val fullImage = ImageView(this)
                        fullImage.setImageBitmap(bitmap)
                        fullImage.scaleType = ImageView.ScaleType.FIT_CENTER
                        android.app.AlertDialog.Builder(this)
                            .setView(fullImage)
                            .setPositiveButton("Close", null)
                            .show()
                    }
                    layoutWorkImages.addView(imageView)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } else {
            tvWorkPhotosLabel.visibility = View.GONE
            layoutWorkImages.visibility  = View.GONE
        }
    }

    // ─── Service Cards ───────────────────────────────────────────

    private fun loadServices(workerName: String) {
        serviceList.clear()
        val key      = "services_$workerName"
        val jsonStr  = prefs.getString(key, "[]") ?: "[]"
        val jsonArr  = JSONArray(jsonStr)
        for (i in 0 until jsonArr.length()) {
            val obj = jsonArr.getJSONObject(i)
            serviceList.add(ServiceCard(
                id          = obj.getString("id"),
                serviceName = obj.getString("serviceName"),
                price       = obj.getString("price"),
                priceType   = obj.getString("priceType")
            ))
        }
        serviceAdapter.updateList(serviceList)
    }

    private fun saveServices(workerName: String) {
        val jsonArr = JSONArray()
        serviceList.forEach {
            val obj = JSONObject()
            obj.put("id",          it.id)
            obj.put("serviceName", it.serviceName)
            obj.put("price",       it.price)
            obj.put("priceType",   it.priceType)
            jsonArr.put(obj)
        }
        prefs.edit().putString("services_$workerName", jsonArr.toString()).apply()
    }

    private fun showAddServiceDialog(workerName: String) {
        val layout    = layoutInflater.inflate(R.layout.dialog_add_service, null)
        val etName    = layout.findViewById<EditText>(R.id.etServiceName)
        val etPrice   = layout.findViewById<EditText>(R.id.etServicePrice)
        val spinnerType = layout.findViewById<Spinner>(R.id.spinnerPriceType)

        android.app.AlertDialog.Builder(this)
            .setTitle("➕ Add Service")
            .setView(layout)
            .setPositiveButton("Add") { _, _ ->
                val name  = etName.text.toString().trim()
                val price = etPrice.text.toString().trim()
                val type  = spinnerType.selectedItem.toString()

                if (name.isEmpty() || price.isEmpty()) {
                    Toast.makeText(this, "Fill all fields!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val service = ServiceCard(
                    id          = System.currentTimeMillis().toString(),
                    serviceName = name,
                    price       = price,
                    priceType   = type
                )
                serviceList.add(service)
                serviceAdapter.updateList(serviceList)
                saveServices(workerName)
                Toast.makeText(this, "Service added!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditServiceDialog(service: ServiceCard, position: Int, workerName: String) {
        val layout      = layoutInflater.inflate(R.layout.dialog_add_service, null)
        val etName      = layout.findViewById<EditText>(R.id.etServiceName)
        val etPrice     = layout.findViewById<EditText>(R.id.etServicePrice)
        val spinnerType = layout.findViewById<Spinner>(R.id.spinnerPriceType)

        etName.setText(service.serviceName)
        etPrice.setText(service.price)
        val types = listOf("Fixed", "Starting at")
        spinnerType.setSelection(types.indexOf(service.priceType).coerceAtLeast(0))

        android.app.AlertDialog.Builder(this)
            .setTitle("✏️ Edit Service")
            .setView(layout)
            .setPositiveButton("Save") { _, _ ->
                val name  = etName.text.toString().trim()
                val price = etPrice.text.toString().trim()
                val type  = spinnerType.selectedItem.toString()

                if (name.isEmpty() || price.isEmpty()) {
                    Toast.makeText(this, "Fill all fields!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                serviceList[position] = ServiceCard(service.id, name, price, type)
                serviceAdapter.updateList(serviceList)
                saveServices(workerName)
                Toast.makeText(this, "Service updated!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteService(position: Int, workerName: String) {
        android.app.AlertDialog.Builder(this)
            .setTitle("Delete Service?")
            .setMessage("Are you sure?")
            .setPositiveButton("Delete") { _, _ ->
                serviceList.removeAt(position)
                serviceAdapter.updateList(serviceList)
                saveServices(workerName)
                Toast.makeText(this, "Service deleted!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ─── Reviews ─────────────────────────────────────────────────

    private fun loadReviews(workerName: String) {
        reviewList.clear()
        val key     = "reviews_$workerName"
        val jsonStr = prefs.getString(key, "[]") ?: "[]"
        val jsonArr = JSONArray(jsonStr)
        for (i in 0 until jsonArr.length()) {
            val obj = jsonArr.getJSONObject(i)
            reviewList.add(Review(
                reviewerName = obj.getString("reviewerName"),
                comment      = obj.getString("comment"),
                rating       = obj.getDouble("rating").toFloat(),
                timestamp    = obj.getString("timestamp")
            ))
        }
    }

    private fun saveReview(workerName: String, review: Review) {
        val key     = "reviews_$workerName"
        val jsonStr = prefs.getString(key, "[]") ?: "[]"
        val jsonArr = JSONArray(jsonStr)
        val obj     = JSONObject()
        obj.put("reviewerName", review.reviewerName)
        obj.put("comment",      review.comment)
        obj.put("rating",       review.rating)
        obj.put("timestamp",    review.timestamp)
        jsonArr.put(obj)
        prefs.edit().putString(key, jsonArr.toString()).apply()
    }
}