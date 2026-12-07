package com.example.storagelab

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask6Binding

class Task6Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask6Binding
    private lateinit var db: SQLiteDatabase

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private fun openDb() {
        db = openOrCreateDatabase("school", MODE_PRIVATE, null)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask6Binding.inflate(layoutInflater)
        setContentView(b.root)
        openDb()

        // RUN Step 2
        b.btnCreate.setOnClickListener {
            db.execSQL("CREATE TABLE IF NOT EXISTS students (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, email TEXT)")
            show("Table students is ready")
        }

        // RUN Step 3
        b.btnInsert.setOnClickListener {
            try {
                db.execSQL("INSERT INTO students (name, email) VALUES ('Bart', 'bart@fox.com')")
                db.execSQL("INSERT INTO students (name, email) VALUES ('Milhouse', 'milhouse@fox.com')")
                db.execSQL("INSERT INTO students (name, email) VALUES ('Lisa', 'lisa@fox.com')")
                db.execSQL("INSERT INTO students (name, email) VALUES ('Ralph', 'ralph@fox.com')")
                show("4 rows inserted")
            } catch (e: SQLiteException) {
                show("Error: ${e.message}")
            }
        }

        // RUN Step 4
        b.btnCount.setOnClickListener {
            try {
                db.rawQuery("SELECT COUNT(*) FROM students", null).use { c ->
                    if (c.moveToFirst()) show("Row count: ${c.getInt(0)}")
                }
            } catch (e: SQLiteException) {
                show("Error: ${e.message}")
            }
        }

        // MODIFY A
        b.btnBad.setOnClickListener {
            try {
                db.execSQL("CREAT TABLE x (id INTEGER)")
            } catch (e: SQLiteException) {
                show("SQLiteException: ${e.message}")
            }
        }

        // MODIFY B: no transaction
        b.btnBrokenNoTx.setOnClickListener {
            try {
                db.execSQL("INSERT INTO students (name, email) VALUES ('A1', 'a1@fox.com')")
                db.execSQL("INSERT INTO students (name, email) VALUES ('A2', 'a2@fox.com')")
                db.execSQL("INSRT INTO students (name, email) VALUES ('A3', 'a3@fox.com')")
                db.execSQL("INSERT INTO students (name, email) VALUES ('A4', 'a4@fox.com')")
            } catch (e: SQLiteException) {
                show("No tx: 2 rows were still inserted")
            }
        }

        // MODIFY B: with transaction
        b.btnBrokenTx.setOnClickListener {
            db.beginTransaction()
            try {
                db.execSQL("INSERT INTO students (name, email) VALUES ('T1', 't1@fox.com')")
                db.execSQL("INSERT INTO students (name, email) VALUES ('T2', 't2@fox.com')")
                db.execSQL("INSRT INTO students (name, email) VALUES ('T3', 't3@fox.com')")
                db.execSQL("INSERT INTO students (name, email) VALUES ('T4', 't4@fox.com')")
                db.setTransactionSuccessful()
            } catch (e: SQLiteException) {
                show("With tx: 0 rows inserted (rolled back)")
            } finally {
                db.endTransaction()
            }
        }

        // MODIFY C
        b.btnDrop.setOnClickListener {
            db.close()
            show("deleteDatabase = ${deleteDatabase("school")}")
            openDb()
        }

        // MAKE
        b.btnCourses.setOnClickListener {
            db.execSQL("CREATE TABLE IF NOT EXISTS courses (code TEXT PRIMARY KEY, title TEXT, credit INTEGER)")
            db.execSQL("INSERT OR REPLACE INTO courses VALUES ('CSM3123', 'Native Mobile Programming', 3)")
            db.execSQL("INSERT OR REPLACE INTO courses VALUES ('CSM3114', 'Mobile App Development', 3)")
            db.execSQL("INSERT OR REPLACE INTO courses VALUES ('CSF3233', 'Cybersecurity', 2)")
            db.rawQuery("SELECT COUNT(*) FROM courses WHERE credit = ?", arrayOf("3")).use { c ->
                if (c.moveToFirst()) show("Courses with 3 credits: ${c.getInt(0)}")
            }
        }

        b.btnClear.setOnClickListener { b.tvOutput.text = "" }
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }
}