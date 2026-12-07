package com.example.storagelab.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Student::class, Course::class], version = 1, exportSchema = false)
abstract class AppDb : RoomDatabase() {
    abstract fun students(): StudentDao
    abstract fun courses(): CourseDao

    companion object {
        // Use this after adding phone + lecturer and setting version = 2
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE students ADD COLUMN phone TEXT")
                db.execSQL("ALTER TABLE courses ADD COLUMN lecturer TEXT")
            }
        }

        @Volatile private var INSTANCE: AppDb? = null

        fun get(ctx: Context): AppDb = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(ctx.applicationContext, AppDb::class.java, "room_school.db")
                // .addMigrations(MIGRATION_1_2)   // uncomment at version 2
                .build().also { INSTANCE = it }
        }
    }
}