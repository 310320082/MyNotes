package com.example.androidnotes.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.androidnotes.Note
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Insert
    suspend fun inser(note: Note): Long
    @Delete
    suspend fun delete(note: Note)
    @Query("SELECT * FROM Note ORDER BY time ASC")
    fun getAllNotes(): Flow<List<Note>>
}