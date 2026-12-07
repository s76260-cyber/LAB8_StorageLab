package com.example.storagelab

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import com.example.storagelab.databinding.ActivityRememberMeBinding

class RememberMeActivity : AppCompatActivity() {
    private lateinit var b: ActivityRememberMeBinding
    private val prefs by lazy { getSharedPreferences("remember_prefs", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityRememberMeBinding.inflate(layoutInflater)
        setContentView(b.root)

        val count = prefs.getInt("open_count", 0) + 1
        prefs.edit { putInt("open_count", count) }
        b.tvCount.text = "Opened $count time(s)"

        prefs.getString("username", null)?.let {
            b.etUsername.setText(it)
            b.cbRemember.isChecked = true
        }

        b.btnSave.setOnClickListener {
            val username = b.etUsername.text.toString().trim()
            if (b.cbRemember.isChecked) {
                if (username.isBlank()) {
                    b.tvOutput.text = "Enter a username"
                    return@setOnClickListener
                }
                prefs.edit { putString("username", username) }
                b.tvOutput.text = "Saved. Filled in next time."
            } else {
                prefs.edit { remove("username") }
                b.tvOutput.text = "Old username removed."
            }
        }
    }
}