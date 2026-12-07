package com.example.storagelab.notes

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val createdAt: Long,
    val attachmentPath: String? = null
)

@Dao
interface NoteDao {
    @Insert suspend fun insert(n: Note): Long
    @Update suspend fun update(n: Note)
    @Delete suspend fun delete(n: Note)

    @Query("SELECT * FROM notes WHERE title LIKE '%' || :term || '%' ORDER BY createdAt DESC")
    fun searchByTitle(term: String): Flow<List<Note>>
}

// Version plan: v1 now; next schema change -> version 2 + Migration(1, 2)
@Database(entities = [Note::class], version = 1, exportSchema = false)
abstract class NotesDb : RoomDatabase() {
    abstract fun notes(): NoteDao

    companion object {
        @Volatile private var INSTANCE: NotesDb? = null

        fun get(ctx: Context): NotesDb = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(ctx.applicationContext, NotesDb::class.java, "campus_notes.db")
                .build().also { INSTANCE = it }
        }
    }
}