package com.example.storagelab

import android.content.ContentValues
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask8Binding

class Task8Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask8Binding
    private val helper by lazy { DbHelper(this) }
    private val db by lazy { helper.writableDatabase }

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private fun seedIfEmpty() {
        val empty = db.rawQuery("SELECT COUNT(*) FROM students", null).use {
            it.moveToFirst() && it.getInt(0) == 0
        }
        if (!empty) return
        listOf("Bart" to "bart@fox.com", "Milhouse" to "milhouse@fox.com",
            "Lisa" to "lisa@fox.com", "Ralph" to "ralph@fox.com").forEach { (n, e) ->
            db.insert("students", null, ContentValues().apply { put("name", n); put("email", e) })
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask8Binding.inflate(layoutInflater)
        setContentView(b.root)
        seedIfEmpty()

        // RUN Step 2
        b.btnLoop.setOnClickListener {
            db.rawQuery("SELECT id, email FROM students", null).use {
                if (it.moveToFirst()) {
                    do {
                        val id = it.getInt(it.getColumnIndexOrThrow("id"))
                        val email = it.getString(it.getColumnIndexOrThrow("email"))
                        show("$id: $email")
                    } while (it.moveToNext())
                } else {
                    show("No rows")
                }
            }
        }

        // INVESTIGATE Step 3
        b.btnTrace.setOnClickListener {
            db.rawQuery("SELECT id, email FROM students", null).use { c ->
                show("count=${c.count} pos=${c.position} beforeFirst=${c.isBeforeFirst}")
                show("moveToFirst=${c.moveToFirst()} pos=${c.position} isFirst=${c.isFirst}")
                show("moveToLast=${c.moveToLast()} pos=${c.position} isLast=${c.isLast}")
                show("moveToPosition(2)=${c.moveToPosition(2)} email=${c.getString(1)}")
                show("moveToPosition(99)=${c.moveToPosition(99)} pos=${c.position}")
                show("column 0 name = ${c.getColumnName(0)}")
            }
        }

        // INVESTIGATE Step 4
        b.btnCrash.setOnClickListener {
            db.rawQuery("SELECT id, email FROM students", null).use { c ->
                try {
                    show(c.getString(1))
                } catch (e: Exception) {
                    show("${e.javaClass.simpleName}: ${e.message}")
                }
                try {
                    c.getColumnIndexOrThrow("nama")
                } catch (e: Exception) {
                    show("${e.javaClass.simpleName}: ${e.message}")
                }
                show("getColumnIndex(\"nama\") = ${c.getColumnIndex("nama")}")
            }
        }

        // MODIFY A
        b.btnQuery.setOnClickListener {
            db.query("students", arrayOf("id", "email"), "name LIKE ?", arrayOf("L%"),
                null, null, "id DESC").use { c ->
                while (c.moveToNext()) show("${c.getInt(0)}: ${c.getString(1)}")
            }
        }

        // MODIFY B
        b.btnReverse.setOnClickListener {
            db.rawQuery("SELECT id, email FROM students", null).use { c ->
                if (c.moveToLast()) {
                    do { show("${c.getInt(0)}: ${c.getString(1)}") } while (c.moveToPrevious())
                }
            }
        }

        // MODIFY C
        b.btnEmpty.setOnClickListener {
            db.rawQuery("SELECT id, email FROM students WHERE name LIKE 'Z%'", null).use { c ->
                show("count=${c.count}, moveToFirst=${c.moveToFirst()}")
                try {
                    c.moveToPosition(-1)
                    do { show(c.getString(1)) } while (c.moveToNext())
                } catch (e: Exception) {
                    show("Unchecked do-while -> ${e.javaClass.simpleName}")
                }
            }
        }

        // MAKE
        b.btnSearch.setOnClickListener {
            val students = helper.search(b.etSearch.text.toString().trim())
            val items = if (students.isEmpty()) listOf("No results")
            else students.map { "${it.name} (${it.email})" }
            b.lvStudents.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, items)
            show("${students.size} result(s)")
        }

        b.btnClear.setOnClickListener { b.tvOutput.text = "" }
    }

    override fun onDestroy() {
        helper.close()
        super.onDestroy()
    }
}