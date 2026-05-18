package com.kaushalya.karnataka

import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream

class AddWorkerActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var layoutImagePreviews: LinearLayout
    private val selectedImageBase64List = mutableListOf<String>()
    private val PICK_IMAGES_REQUEST = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_worker)

        prefs               = getSharedPreferences("KaushalyaPrefs", MODE_PRIVATE)
        layoutImagePreviews = findViewById(R.id.layoutImagePreviews)

        val inputName        = findViewById<EditText>(R.id.inputName)
        val inputCategory    = findViewById<EditText>(R.id.inputCategory)
        val inputLocation    = findViewById<EditText>(R.id.inputLocation)
        val inputPhone       = findViewById<EditText>(R.id.inputPhone)
        val inputExperience  = findViewById<EditText>(R.id.inputExperience)
        val inputDescription = findViewById<EditText>(R.id.inputDescription)
        val inputPrice       = findViewById<EditText>(R.id.inputPrice)
        val btnPickImages    = findViewById<Button>(R.id.btnPickImages)
        val btnRegister      = findViewById<Button>(R.id.btnRegister)

        // Pre-fill name from logged in user
        inputName.setText(prefs.getString("user_name", ""))

        btnPickImages.setOnClickListener {
            if (selectedImageBase64List.size >= 5) {
                Toast.makeText(this, "Maximum 5 images allowed!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            startActivityForResult(intent, PICK_IMAGES_REQUEST)
        }

        btnRegister.setOnClickListener {
            val name        = inputName.text.toString().trim()
            val category    = inputCategory.text.toString().trim()
            val location    = inputLocation.text.toString().trim()
            val phone       = inputPhone.text.toString().trim()
            val experience  = inputExperience.text.toString().trim()
            val description = inputDescription.text.toString().trim()
            val price       = inputPrice.text.toString().trim()

            if (name.isEmpty() || category.isEmpty() || location.isEmpty() ||
                phone.isEmpty() || experience.isEmpty() || price.isEmpty()) {
                Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (phone.length < 10) {
                Toast.makeText(this, "Enter a valid 10-digit phone number!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val imagesJsonArray = JSONArray()
            selectedImageBase64List.forEach { imagesJsonArray.put(it) }

            val workersJson  = prefs.getString("registered_workers", "[]") ?: "[]"
            val workersArray = JSONArray(workersJson)

            val newWorker = JSONObject()
            val newId     = (WorkerRepository.getAll().size + workersArray.length() + 1).toString()
            newWorker.put("id",          newId)
            newWorker.put("name",        name)
            newWorker.put("skill",       category)
            newWorker.put("location",    location)
            newWorker.put("phone",       phone)
            newWorker.put("experience",  experience)
            newWorker.put("description", description.ifEmpty { "$category specialist available for hire" })
            newWorker.put("costPerDay",  price)
            newWorker.put("rating",      0.0)
            newWorker.put("ratingCount", 0)
            newWorker.put("workImages",  imagesJsonArray)

            workersArray.put(newWorker)

            prefs.edit()
                .putString("registered_workers", workersArray.toString())
                .apply()

            // ✅ Save phone to logged in user's account so owner check works
            val email     = prefs.getString("user_email", "") ?: ""
            val usersJson = prefs.getString("all_users", "{}") ?: "{}"
            val usersObj  = JSONObject(usersJson)
            if (usersObj.has(email)) {
                val userObj = usersObj.getJSONObject(email)
                userObj.put("phone", phone)
                usersObj.put(email, userObj)
                prefs.edit()
                    .putString("all_users", usersObj.toString())
                    .putString("user_phone", phone)
                    .apply()
            }

            Toast.makeText(this, "Registered successfully as $category worker!", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_IMAGES_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            val clipData = data.clipData
            if (clipData != null) {
                val count = minOf(clipData.itemCount, 5 - selectedImageBase64List.size)
                for (i in 0 until count) {
                    val uri = clipData.getItemAt(i).uri
                    addImagePreview(uri)
                }
            } else {
                data.data?.let { uri ->
                    if (selectedImageBase64List.size < 5) addImagePreview(uri)
                }
            }
        }
    }

    private fun addImagePreview(uri: Uri) {
        try {
            val inputStream  = contentResolver.openInputStream(uri)
            val bitmap       = BitmapFactory.decodeStream(inputStream)
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 50, outputStream)
            val base64 = Base64.encodeToString(outputStream.toByteArray(), Base64.DEFAULT)
            selectedImageBase64List.add(base64)

            val imageView = ImageView(this)
            val size      = resources.getDimensionPixelSize(android.R.dimen.app_icon_size) * 2
            val params    = LinearLayout.LayoutParams(size, size)
            params.setMargins(8, 0, 8, 0)
            imageView.layoutParams = params
            imageView.scaleType    = ImageView.ScaleType.CENTER_CROP
            imageView.setImageBitmap(bitmap)
            imageView.setOnClickListener {
                layoutImagePreviews.removeView(imageView)
                selectedImageBase64List.remove(base64)
                Toast.makeText(this, "Image removed", Toast.LENGTH_SHORT).show()
            }
            layoutImagePreviews.addView(imageView)
            Toast.makeText(this, "${selectedImageBase64List.size}/5 images added. Tap to remove.", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to load image!", Toast.LENGTH_SHORT).show()
        }
    }
}