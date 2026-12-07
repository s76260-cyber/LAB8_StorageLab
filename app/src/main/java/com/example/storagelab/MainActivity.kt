package com.example.storagelab

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import com.example.storagelab.databinding.ActivityMainBinding
import com.example.storagelab.notes.CampusNotesActivity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var b: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        lifecycleScope.launch {
            val dark = dataStore.data.first()[Keys.DARK] ?: false
            AppCompatDelegate.setDefaultNightMode(
                if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO)
        }

        val screens: List<Pair<String, Class<out Activity>>> = listOf(
            "Task 2: Files" to Task2Activity::class.java,
            "Task 3: Shared storage" to Task3Activity::class.java,
            "Task 4: SharedPreferences" to Task4Activity::class.java,
            "Task 4 Make: Remember Me" to RememberMeActivity::class.java,
            "Task 5: DataStore" to Task5Activity::class.java,
            "Task 5 Make: App Settings" to AppSettingsActivity::class.java,
            "Task 6: SQLite basics" to Task6Activity::class.java,
            "Task 7: CRUD" to Task7Activity::class.java,
            "Task 8: Cursor" to Task8Activity::class.java,
            "Task 9: Import .sql" to Task9Activity::class.java,
            "Task 10: Room" to Task10Activity::class.java,
            "Task 10 Make: Course Manager" to CourseActivity::class.java,
            "Task 11: CampusNotes" to CampusNotesActivity::class.java
        )
        screens.forEach { (label, cls) ->
            b.container.addView(Button(this).apply {
                text = label
                isAllCaps = false
                setOnClickListener { startActivity(Intent(this@MainActivity, cls)) }
            })
        }
    }
}