package com.example.storagelab.room

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "courses")
data class Course(
    @PrimaryKey val code: String,
    val title: String,
    val credit: Int
    // migration v2: add  , val lecturer: String? = null
)

@Dao
interface CourseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun add(c: Course)
    @Delete suspend fun delete(c: Course)

    @Query("SELECT * FROM courses ORDER BY code")
    fun all(): Flow<List<Course>>

    @Query("SELECT * FROM courses WHERE credit = :credit ORDER BY code")
    fun byCredit(credit: Int): Flow<List<Course>>
}