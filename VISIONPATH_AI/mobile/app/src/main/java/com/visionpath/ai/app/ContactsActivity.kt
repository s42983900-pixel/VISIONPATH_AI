package com.visionpath.ai.app

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.visionpath.ai.R
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

/** Add or remove the people who are texted when the user presses the emergency button. */
class ContactsActivity : BaseAssistActivity() {
    private lateinit var list: TextView
    private var contacts = JSONArray()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contacts)
        list = findViewById(R.id.tvList)
        val name = findViewById<EditText>(R.id.etContactName)
        val phone = findViewById<EditText>(R.id.etContactPhone)

        findViewById<Button>(R.id.btnAddContact).setOnClickListener {
            lifecycleScope.launch {
                try {
                    ApiClient.request(this@ContactsActivity, "POST", "/emergency/contacts",
                        JSONObject().put("name", name.text.toString()).put("phone", phone.text.toString()))
                    name.text.clear(); phone.text.clear()
                    speech.speak("Contact added.", true)
                    load()
                } catch (e: Exception) { speech.speak(e.message ?: "Could not add the contact.", true) }
            }
        }
        findViewById<Button>(R.id.btnRemoveLast).setOnClickListener {
            if (contacts.length() == 0) { speech.speak("There are no contacts to remove.", true); return@setOnClickListener }
            val id = contacts.getJSONObject(contacts.length() - 1).getInt("id")
            lifecycleScope.launch {
                try {
                    ApiClient.request(this@ContactsActivity, "DELETE", "/emergency/contacts/$id")
                    speech.speak("Contact removed.", true)
                    load()
                } catch (e: Exception) { speech.speak("Could not remove the contact.", true) }
            }
        }
        load()
    }

    private fun load() {
        lifecycleScope.launch {
            try {
                contacts = ApiClient.request(this@ContactsActivity, "GET", "/emergency/contacts").getJSONArray("contacts")
                SessionStore.cacheContacts(this@ContactsActivity, contacts.toString())   // offline copy for emergencies
                list.text = if (contacts.length() == 0) "No contacts saved yet."
                else (0 until contacts.length()).joinToString("\n") {
                    val c = contacts.getJSONObject(it); "${c.getString("name")}: ${c.getString("phone")}"
                }
            } catch (e: Exception) {
                list.text = "Could not load contacts. Check your connection."
            }
        }
    }
}
