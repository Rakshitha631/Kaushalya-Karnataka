package com.kaushalya.karnataka

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = getSharedPreferences("KaushalyaPrefs", MODE_PRIVATE)

        if (prefs.getBoolean("is_logged_in", false)) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_login)

        val etEmail     = findViewById<EditText>(R.id.inputEmail)
        val etPassword  = findViewById<EditText>(R.id.inputPassword)
        val btnLogin    = findViewById<Button>(R.id.btnLogin)
        val btnRegister = findViewById<Button>(R.id.btnRegisterLogin)

        btnLogin.setOnClickListener {
            val email    = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val usersJson = prefs.getString("all_users", "{}") ?: "{}"
            val usersObj  = JSONObject(usersJson)

            if (!usersObj.has(email)) {
                Toast.makeText(this, "No account found! Please register.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val userObj       = usersObj.getJSONObject(email)
            val savedPassword = userObj.getString("password")

            if (password == savedPassword) {
                val savedName  = userObj.getString("name")
                // ✅ also save phone if user registered as worker
                val savedPhone = userObj.optString("phone", "")

                prefs.edit()
                    .putBoolean("is_logged_in", true)
                    .putString("user_name",  savedName)
                    .putString("user_email", email)
                    .putString("user_phone", savedPhone)
                    .apply()

                Toast.makeText(this, "Welcome, $savedName!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Wrong password!", Toast.LENGTH_SHORT).show()
            }
        }

        btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}