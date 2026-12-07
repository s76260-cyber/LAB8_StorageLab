package com.example.storagelab

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab.databinding.ActivityTask5Binding
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.IOException

class Task5Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask5Binding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask5Binding.inflate(layoutInflater)
        setContentView(b.root)

        // RUN Step 2: write
        b.btnSave.setOnClickListener {
            val name = b.etName.text.toString()
            val age = b.etAge.text.toString().toIntOrNull() ?: 0
            lifecycleScope.launch {
                dataStore.edit { prefs ->
                    prefs[Keys.NAME] = name
                    prefs[Keys.AGE] = age
                }
                show("Saved: $name, $age")
            }
        }

        // RUN Step 3: read once
        b.btnRead.setOnClickListener {
            lifecycleScope.launch {
                val prefs = dataStore.data.first()
                show("Read: ${prefs[Keys.NAME] ?: ""}, ${prefs[Keys.AGE] ?: 0}")
            }
        }

        // RUN Step 4 + MODIFY B: observe live
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dataStore.data
                    .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
                    .map { it[Keys.NAME] ?: "(none yet)" }
                    .collect {
                        Log.d("LAB", "collect: $it")
                        b.tvLive.text = "Current name: $it"
                    }
            }
        }

        // MODIFY A: dark mode
        b.swDark.setOnCheckedChangeListener { _, checked ->
            lifecycleScope.launch { dataStore.edit { it[Keys.DARK] = checked } }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dataStore.data.map { it[Keys.DARK] ?: false }.distinctUntilChanged().collect { dark ->
                    if (b.swDark.isChecked != dark) b.swDark.isChecked = dark
                    AppCompatDelegate.setDefaultNightMode(
                        if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO)
                }
            }
        }

        b.btnClear.setOnClickListener { b.tvOutput.text = "" }
    }
}