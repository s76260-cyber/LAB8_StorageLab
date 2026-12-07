package com.example.storagelab

import android.content.ContentValues
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask7Binding

class Task7Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask7Binding
    private val helper by lazy { DbHelper(this) }
    private val db by lazy { helper.writableDatabase }

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private fun listAll(header: String? = null) {
        b.tvOutput.text = ""
        header?.let { show(it) }
        db.rawQuery("SELECT id, name, email FROM students ORDER BY id", null).use { c ->
            show("--- ${c.count} rows ---")
            while (c.moveToNext()) show("${c.getInt(0)} | ${c.getString(1)} | ${c.getString(2)}")
        }
    }

    private fun emailExists(email: String): Boolean =
        db.rawQuery("SELECT 1 FROM students WHERE email = ?", arrayOf(email)).use { it.count > 0 }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask7Binding.inflate(layoutInflater)
        setContentView(b.root)

        // CREATE (+ Make validation)
        b.btnInsert.setOnClickListener {
            val name = b.etName.text.toString().trim()
            val email = b.etEmail.text.toString().trim()
            when {
                name.isBlank() -> show("Name must not be blank")
                !email.contains("@") -> show("Email must contain @")
                emailExists(email) -> show("Email already exists")
                else -> {
                    val cv = ContentValues().apply { put("name", name); put("email", email) }
                    val rowId = db.insert("students", null, cv)
                    listAll(if (rowId == -1L) "Insert failed" else "New row, id = $rowId")
                }
            }
        }

        // READ
        b.btnList.setOnClickListener { listAll() }

        // UPDATE
        b.btnUpdate.setOnClickListener {
            val cv = ContentValues().apply { put("email", b.etEmail.text.toString()) }
            val n = db.update("students", cv, "id = ?", arrayOf(b.etId.text.toString()))
            listAll("$n rows updated")
        }

        // DELETE (+ Make confirmation)
        b.btnDelete.setOnClickListener {
            val id = b.etId.text.toString().trim()
            if (id.isBlank()) { show("Enter an id"); return@setOnClickListener }
            AlertDialog.Builder(this)
                .setTitle("Delete student")
                .setMessage("Delete id $id?")
                .setPositiveButton("Delete") { _, _ ->
                    val n = db.delete("students", "id = ?", arrayOf(id))
                    listAll("$n rows deleted")
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // INVESTIGATE 3: SQL injection
        b.btnSearchUnsafe.setOnClickListener {
            val q = b.etName.text.toString()
            try {
                db.rawQuery("SELECT id, name FROM students WHERE name = '" + q + "'", null).use { c ->
                    show("[unsafe] ${c.count} results")
                }
            } catch (e: Exception) {
                show("[unsafe] error: ${e.message}")
            }
        }
        b.btnSearchSafe.setOnClickListener {
            val q = b.etName.text.toString()
            db.rawQuery("SELECT id, name FROM students WHERE name = ?", arrayOf(q)).use { c ->
                show("[safe] ${c.count} results")
            }
        }

        // MODIFY B: replace()
        b.btnReplace.setOnClickListener {
            val cv = ContentValues().apply {
                b.etId.text.toString().toIntOrNull()?.let { put("id", it) }
                put("name", b.etName.text.toString())
                put("email", b.etEmail.text.toString())
            }
            listAll("replace() row id ${db.replace("students", null, cv)}")
        }

        // MODIFY C: execSQL update
        b.btnUpdateExec.setOnClickListener {
            db.execSQL("UPDATE students SET email = ? WHERE id = ?",
                arrayOf<Any>(b.etEmail.text.toString(), b.etId.text.toString()))
            listAll("execSQL update done")
        }

        b.btnClear.setOnClickListener { b.tvOutput.text = "" }
    }

    override fun onDestroy() {
        helper.close()
        super.onDestroy()
    }
}