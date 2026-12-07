package com.example.storagelab

import android.database.SQLException
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask9Binding
import java.util.Scanner

class Task9Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask9Binding
    private lateinit var db: SQLiteDatabase
    private lateinit var campusDb: SQLiteDatabase

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    // RUN Step 2: original algorithm
    private fun importSql(db: SQLiteDatabase, resId: Int): Int {
        var count = 0
        var query = ""
        Scanner(resources.openRawResource(resId)).use { scan ->
            while (scan.hasNextLine()) {
                query += scan.nextLine() + "\n"
                if (query.trim().endsWith(";")) {
                    db.execSQL(query)
                    count++
                    query = ""
                }
            }
        }
        return count
    }

    // MODIFY C: skip comments/blank lines + StringBuilder
    private fun importSqlImproved(db: SQLiteDatabase, resId: Int): Int {
        var count = 0
        val query = StringBuilder()
        Scanner(resources.openRawResource(resId)).use { scan ->
            while (scan.hasNextLine()) {
                val line = scan.nextLine()
                if (line.isBlank() || line.trim().startsWith("--")) continue
                query.append(line).append("\n")
                if (query.trim().endsWith(";")) {
                    db.execSQL(query.toString())
                    count++
                    query.setLength(0)
                }
            }
        }
        return count
    }

    private fun countRows(db: SQLiteDatabase, table: String): Int =
        db.rawQuery("SELECT COUNT(*) FROM $table", null).use { if (it.moveToFirst()) it.getInt(0) else 0 }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask9Binding.inflate(layoutInflater)
        setContentView(b.root)
        db = openOrCreateDatabase("import_demo", MODE_PRIVATE, null)
        campusDb = openOrCreateDatabase("campus_demo", MODE_PRIVATE, null)

        // RUN + INVESTIGATE 1 (press twice)
        b.btnImport.setOnClickListener {
            try {
                show("${importSql(db, R.raw.school_seed)} statements executed")
            } catch (e: SQLException) {
                show("${e.javaClass.simpleName}: ${e.message}")
            }
        }

        // MODIFY A: all or nothing
        b.btnImportTx.setOnClickListener {
            db.beginTransaction()
            try {
                val n = importSqlImproved(db, R.raw.school_seed)
                db.setTransactionSuccessful()
                show("$n statements executed")
            } catch (e: SQLException) {
                show("Import cancelled: ${e.message}")
            } finally {
                db.endTransaction()
            }
        }

        b.btnList.setOnClickListener {
            try {
                db.rawQuery("SELECT code, title, credit FROM courses", null).use { c ->
                    show("--- ${c.count} courses ---")
                    while (c.moveToNext()) show("${c.getString(0)} | ${c.getString(1)} | ${c.getInt(2)}")
                }
            } catch (e: SQLException) {
                show("Error: ${e.message}")
            }
        }

        b.btnReset.setOnClickListener {
            db.close()
            deleteDatabase("import_demo")
            db = openOrCreateDatabase("import_demo", MODE_PRIVATE, null)
            show("import_demo reset")
        }

        // MAKE
        b.btnImportMake.setOnClickListener {
            campusDb.beginTransaction()
            try {
                val n = importSqlImproved(campusDb, R.raw.campus_seed)
                campusDb.setTransactionSuccessful()
                show("campus: $n statements")
            } catch (e: SQLException) {
                show("Import cancelled: ${e.message}")
            } finally {
                campusDb.endTransaction()
            }
            show("lecturers: ${countRows(campusDb, "lecturers")}, courses: ${countRows(campusDb, "courses")}")
        }

        b.btnResetMake.setOnClickListener {
            campusDb.close()
            deleteDatabase("campus_demo")
            campusDb = openOrCreateDatabase("campus_demo", MODE_PRIVATE, null)
            b.btnImportMake.performClick()
        }

        b.btnClear.setOnClickListener { b.tvOutput.text = "" }
    }

    override fun onDestroy() {
        db.close()
        campusDb.close()
        super.onDestroy()
    }
}