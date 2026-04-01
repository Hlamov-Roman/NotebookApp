package com.khlamov.notebook.data.local

import com.khlamov.notebook.data.FileNotebook
import com.khlamov.notebook.model.Note
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import java.io.File

class NotesLocalDataSource(
    private val notebook: FileNotebook,
    private val file: File
) {

    private val _notesFlow = MutableStateFlow<List<Note>>(emptyList())

    init {
        notebook.loadFromFile(file)
        refreshFlow()
    }

    fun getAllNotes(): Flow<List<Note>> = _notesFlow.asStateFlow()

    fun currentNotes(): List<Note> = _notesFlow.value

    fun getNoteById(uid: String): Flow<Note?> = _notesFlow.map { notes ->
        notes.find { it.uid == uid }
    }

    fun saveNote(note: Note) {
        notebook.addOrUpdate(note)
        notebook.saveToFile(file)
        refreshFlow()
    }

    fun deleteNote(uid: String) {
        notebook.delete(uid)
        notebook.saveToFile(file)
        refreshFlow()
    }

    fun replaceAll(notes: List<Note>) {
        notebook.replaceAll(notes)
        notebook.saveToFile(file)
        refreshFlow()
    }

    private fun refreshFlow() {
        _notesFlow.value = notebook.notes
    }
}
