package com.khlamov.notebook.domain.repository

import com.khlamov.notebook.model.Note
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun getAllNotes(): Flow<List<Note>>
    fun getNoteById(uid: String): Flow<Note?>
    suspend fun saveNote(note: Note)
    suspend fun deleteNote(uid: String)
    suspend fun syncNotes()
}
