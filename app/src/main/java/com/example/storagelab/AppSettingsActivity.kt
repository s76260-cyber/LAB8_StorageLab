package com.example.storagelab

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab.databinding.ActivityAppSettingsBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AppSettingsActivity : AppCompatActivity() {
    private lateinit var b: ActivityAppSettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityAppSettingsBinding.inflate(layoutInflater)
        setContentView(b.root)

        // Refill saved values once, then attach listeners
        lifecycleScope.launch {
            val p = dataStore.data.first()
            b.etDisplayName.setText(p[Keys.NAME] ?: "")
            b.swDark.isChecked = p[Keys.DARK] ?: false
            when (p[Keys.FONT_SIZE] ?: 1) {
                0 -> b.rbSmall.isChecked = true
                2 -> b.rbLarge.isChecked = true
                else -> b.rbMedium.isChecked = true
            }
            b.swDark.setOnCheckedChangeListener { _, checked ->
                lifecycleScope.launch { dataStore.edit { it[Keys.DARK] = checked } }
            }
            b.rgFont.setOnCheckedChangeListener { _, id ->
                val size = when (id) { b.rbSmall.id -> 0; b.rbLarge.id -> 2; else -> 1 }
                lifecycleScope.launch { dataStore.edit { it[Keys.FONT_SIZE] = size } }
            }
        }

        b.btnSaveName.setOnClickListener {
            val name = b.etDisplayName.text.toString().trim()
            lifecycleScope.launch { dataStore.edit { it[Keys.NAME] = name } }
        }

        // Live updates
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dataStore.data.collect { p ->
                    val name = p[Keys.NAME] ?: "(no name)"
                    val dark = p[Keys.DARK] ?: false
                    val font = p[Keys.FONT_SIZE] ?: 1
                    b.tvPreview.text = "Hello, $name"
                    b.tvPreview.textSize = when (font) { 0 -> 14f; 2 -> 24f; else -> 18f }
                    b.tvOutput.text = "name=$name, dark=$dark, fontSize=$font"
                    AppCompatDelegate.setDefaultNightMode(
                        if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO)
                }
            }
        }
    }
}