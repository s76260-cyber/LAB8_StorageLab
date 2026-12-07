package com.example.storagelab

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

data class Student(val id: Int, val name: String, val email: String)

class DbHelper(ctx: Context) : SQLiteOpenHelper(ctx, "school.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        Log.d("LAB", "onCreate called")
        db.execSQL("CREATE TABLE students (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, email TEXT)")
    }

    override fun onUpgrade(db: SQLiteDatabase, o: Int, n: Int) {
        Log.d("LAB", "onUpgrade $o -> $n")
        // Slide 19 version (Investigation 2: data is lost)
        db.execSQL("DROP TABLE IF EXISTS students")
        onCreate(db)

        // MODIFY A: delete the 2 lines above, use this line, set the version to 2
        // if (o < 2) db.execSQL("ALTER TABLE students ADD COLUMN phone TEXT")
    }

    // Task 8 Make
    fun search(term: String): List<Student> {
        val list = mutableListOf<Student>()
        readableDatabase.query("students", arrayOf("id", "name", "email"),
            "name LIKE ?", arrayOf("%$term%"), null, null, "name ASC").use { c ->
            val iId = c.getColumnIndexOrThrow("id")
            val iName = c.getColumnIndexOrThrow("name")
            val iEmail = c.getColumnIndexOrThrow("email")
            while (c.moveToNext()) {
                list.add(Student(c.getInt(iId), c.getString(iName), c.getString(iEmail)))
            }
        }
        return list
    }
}