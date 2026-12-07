package com.example.storagelab

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import com.example.storagelab.databinding.ActivityTask4Binding

class Task4Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask4Binding
    private val prefs by lazy { getSharedPreferences("app_prefs", Context.MODE_PRIVATE) }

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask4Binding.inflate(layoutInflater)
        setContentView(b.root)

        // RUN Step 2: save with apply()
        b.btnSave.setOnClickListener {
            val name = b.etName.text.toString()
            val age = b.etAge.text.toString().toIntOrNull() ?: 0
            prefs.edit().putString("name", name).putInt("age", age).apply()
            show("Saved (apply): $name, $age")
        }

        // RUN Step 2 + INVESTIGATE Step 6: load + all keys
        b.btnLoad.setOnClickListener {
            val name = prefs.getString("name", "")
            val age = try { prefs.getInt("age", 0) } catch (e: ClassCastException) { -1 }
            show("Loaded: name=$name, age=$age")
            prefs.all.forEach { (k, v) -> show("  $k = $v (${v?.javaClass?.simpleName})") }
        }

        // INVESTIGATE Step 5: commit()
        b.btnCommit.setOnClickListener {
            val ok = prefs.edit().putString("name", b.etName.text.toString()).commit()
            show("commit succeeded = $ok")
        }

        // MODIFY A
        b.btnSaveDark.setOnClickListener {
            prefs.edit().putBoolean("dark", true).apply()
            show("Saved dark = true")
        }
        b.btnClear.setOnClickListener {
            prefs.edit().clear().apply()
            show("All keys cleared")
        }
        b.btnRemoveAge.setOnClickListener {
            prefs.edit().remove("age").apply()
            show("age removed")
        }

        // MODIFY B
        b.btnActivityPrefs.setOnClickListener {
            getPreferences(Context.MODE_PRIVATE).edit().putString("note", "hi").apply()
            show("Saved to shared_prefs/$localClassName.xml")
        }

        // MODIFY C
        b.btnWrongType.setOnClickListener {
            prefs.edit().putString("age", "25").apply()
            try {
                show("age = ${prefs.getInt("age", 0)}")
            } catch (e: ClassCastException) {
                show("${e.javaClass.simpleName}: ${e.message}")
            }
        }

        // MODIFY D
        b.btnSaveKtx.setOnClickListener {
            val name = b.etName.text.toString()
            prefs.edit { putString("name", name) }
            show("Saved (KTX): $name")
        }

        b.btnClearOutput.setOnClickListener { b.tvOutput.text = "" }
    }
}