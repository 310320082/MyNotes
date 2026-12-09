package com.example.androidnotes

import android.R
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.androidnotes.data.NoteBase
import com.example.androidnotes.data.NoteDao
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class NoteViewModel(
    private val database: NoteBase,
    private val scheduler: notificationsettings
) : ViewModel() {
    private val _allNote = MutableStateFlow<List<Note>>(emptyList())
    val allNote: StateFlow <List<Note>> = _allNote

    val dao: NoteDao = database.noteDao()
    init {
        viewModelScope.launch {
            dao.getAllNotes().collect { notes ->
                _allNote.value = notes
            }
        }
    }
    fun deletNote(note: Note){
        viewModelScope.launch {
            dao.delete(note)
        }
        }
    fun saveNote(title: String, text: String, time: Long) {
        viewModelScope.launch {
            val note = Note(
                0,
                title,
                text,
                time = time
            )
           val insertedId = dao.inser(note)
           val isScheduled =  scheduler.scheduleReminder(
                noteId = insertedId.toInt(),
                title = title,
                text = text,
                time = time
            )
            if (!isScheduled){
                Log.e("NotViewModel","Ошибка создание")
            }
        }
    }
}
class NoteFactoria(
    private val database: NoteBase,
    private val scheduler: notificationsettings
): ViewModelProvider.Factory{
    override fun <T : ViewModel> create(
        modelClass: Class<T>,
        extras: CreationExtras
    ): T {
        if (modelClass.isAssignableFrom(NoteViewModel::class.java))  {
            @Suppress("UNCHECKED_CAST")
        return NoteViewModel(database,scheduler) as T
    }
        throw IllegalArgumentException("Unknown ViewModel class")
    }

}