package com.kaushalya.karnataka

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class RegisterActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        prefs = getSharedPreferences("KaushalyaPrefs", MODE_PRIVATE)

        val etName      = findViewById<EditText>(R.id.inputRegName)
        val etPhone     = findViewById<EditText>(R.id.inputRegPhone)
        val etEmail     = findViewById<EditText>(R.id.inputRegEmail)
        val etPassword  = findViewById<EditText>(R.id.inputRegPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegisterNow)

        btnRegister.setOnClickListener {
            val name     = etName.text.toString().trim()
            val phone    = etPhone.text.toString().trim()
            val email    = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            // Validation
            if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (phone.length < 10) {
                Toast.makeText(this, "Enter a valid 10-digit phone number!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Enter a valid email!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, "Password must be at least 6 characters!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Load existing users
            val usersJson = prefs.getString("all_users", "{}") ?: "{}"
            val usersObj  = JSONObject(usersJson)

            // Check if email already registered
            if (usersObj.has(email)) {
                Toast.makeText(this, "Email already registered! Please login.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Save new user with phone
            val userObj = JSONObject()
            userObj.put("name",     name)
            userObj.put("phone",    phone)
            userObj.put("email",    email)
            userObj.put("password", password)
            usersObj.put(email, userObj)

            prefs.edit()
                .putString("all_users", usersObj.toString())
                .apply()

            Toast.makeText(this, "Account created! Please login.", Toast.LENGTH_LONG).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finishAffinity()
        }
    }
}