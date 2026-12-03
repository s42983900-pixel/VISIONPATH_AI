package com.visionpath.ai.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.visionpath.ai.R
import kotlinx.coroutines.launch
import org.json.JSONObject

/** Screen 1: registration and login. */
class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (SessionStore.token(this) != null) { openHome(); return }
        setContentView(R.layout.activity_login)

        val name = findViewById<EditText>(R.id.etName)
        val email = findViewById<EditText>(R.id.etEmail)
        val password = findViewById<EditText>(R.id.etPassword)
        val message = findViewById<TextView>(R.id.tvMessage)
        val login = findViewById<Button>(R.id.btnLogin)
        val register = findViewById<Button>(R.id.btnRegister)

        fun submit(path: String, body: JSONObject) {
            login.isEnabled = false; register.isEnabled = false
            message.text = "Please wait"
            lifecycleScope.launch {
                try {
                    val res = ApiClient.request(this@LoginActivity, "POST", path, body)
                    SessionStore.save(this@LoginActivity, res.getString("token"), res.getJSONObject("user").getString("name"))
                    openHome()
                } catch (e: Exception) {
                    message.text = e.message ?: "Could not connect to the server"
                } finally {
                    login.isEnabled = true; register.isEnabled = true
                }
            }
        }

        login.setOnClickListener {
            submit("/auth/login", JSONObject().put("email", email.text.toString()).put("password", password.text.toString()))
        }
        register.setOnClickListener {
            submit("/auth/register", JSONObject().put("name", name.text.toString())
                .put("email", email.text.toString()).put("password", password.text.toString()))
        }
    }

    private fun openHome() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
