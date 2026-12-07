package com.example.storagelab.room

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Insert suspend fun insert(s: Student)
    @Update suspend fun update(s: Student)
    @Delete suspend fun delete(s: Student)

    @Query("SELECT * FROM students")
    fun all(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE name LIKE '%' || :term || '%' ORDER BY name")
    fun search(term: String): Flow<List<Student>>

    @Query("SELECT COUNT(*) FROM students")
    fun countNow(): Int // not suspend, for Investigation 3

    @Query("SELECT COUNT(*) FROM students")
    suspend fun countSafe(): Int
}