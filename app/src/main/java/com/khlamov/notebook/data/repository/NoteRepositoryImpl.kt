package com.khlamov.notebook.data.repository

import com.khlamov.notebook.data.local.NotesLocalDataSource
import com.khlamov.notebook.data.remote.NotesRemoteDataSource
import com.khlamov.notebook.domain.repository.NoteRepository
import com.khlamov.notebook.model.Note
import kotlinx.coroutines.flow.Flow

class NoteRepositoryImpl(
    private val localDataSource: NotesLocalDataSource,
    private val remoteDataSource: NotesRemoteDataSource
) : NoteRepository {

    override fun getAllNotes(): Flow<List<Note>> =
        localDataSource.getAllNotes()

    override fun getNoteById(uid: String): Flow<Note?> =
        localDataSource.getNoteById(uid)

    override suspend fun saveNote(note: Note) {
        localDataSource.saveNote(note)
        remoteDataSource.pushNote(note)
    }

    override suspend fun deleteNote(uid: String) {
        localDataSource.deleteNote(uid)
        remoteDataSource.deleteNote(uid)
    }
}
