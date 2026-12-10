package com.example.androidnotes.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.androidnotes.Note


    @Database(
        entities = [Note::class],
        version = 1
    )
 abstract class NoteBase:  RoomDatabase() {
        abstract fun noteDao(): NoteDao

        companion object {
            private var INSTANCE: NoteBase? = null
            fun getDataBace(context: Context): NoteBase {
                return INSTANCE ?: synchronized(this) {
                    val instance = Room.databaseBuilder(
                        context.applicationContext,
                        NoteBase::class.java,
                        "notes_database"
                    ).build()

                    INSTANCE = instance
                    instance

                }
            }
        }
    }