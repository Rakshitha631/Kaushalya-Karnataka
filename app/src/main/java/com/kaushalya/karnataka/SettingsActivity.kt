package com.kaushalya.karnataka

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class SettingsActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        prefs = getSharedPreferences("KaushalyaPrefs", MODE_PRIVATE)

        val etName    = findViewById<EditText>(R.id.etName)
        val etEmail   = findViewById<EditText>(R.id.etEmail)
        val btnSave   = findViewById<Button>(R.id.btnSaveProfile)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        // Load current logged in user
        val currentEmail = prefs.getString("user_email", "") ?: ""
        etName.setText(prefs.getString("user_name", ""))
        etEmail.setText(currentEmail)
        etEmail.isEnabled = false

        btnSave.setOnClickListener {
            val newName = etName.text.toString().trim()
            if (newName.isEmpty()) {
                Toast.makeText(this, "Name cannot be empty!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Update in all_users store too
            val usersJson = prefs.getString("all_users", "{}") ?: "{}"
            val usersObj  = JSONObject(usersJson)
            if (usersObj.has(currentEmail)) {
                val userObj = usersObj.getJSONObject(currentEmail)
                userObj.put("name", newName)
                usersObj.put(currentEmail, userObj)
            }

            prefs.edit()
                .putString("user_name", newName)
                .putString("all_users", usersObj.toString())
                .apply()

            Toast.makeText(this, "Profile saved!", Toast.LENGTH_SHORT).show()
        }

        btnLogout.setOnClickListener {
            android.app.AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes") { _, _ ->
                    prefs.edit()
                        .putBoolean("is_logged_in", false)
                        .remove("user_name")
                        .remove("user_email")
                        .apply()
                    Toast.makeText(this, "Logged out!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finishAffinity()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}