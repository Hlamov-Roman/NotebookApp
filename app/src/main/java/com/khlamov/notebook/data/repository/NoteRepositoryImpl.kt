package com.khlamov.notebook.data.repository

import com.khlamov.notebook.data.local.NotesLocalDataSource
import com.khlamov.notebook.data.remote.datasource.NotesRemoteDataSource
import com.khlamov.notebook.domain.repository.NoteRepository
import com.khlamov.notebook.domain.util.onSuccess
import com.khlamov.notebook.model.Note
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory
import java.util.Date

class NoteRepositoryImpl(
    private val localDataSource: NotesLocalDataSource,
    private val remoteDataSource: NotesRemoteDataSource,
    private val appScope: CoroutineScope
) : NoteRepository {

    private val log = LoggerFactory.getLogger(NoteRepositoryImpl::class.java)

    override fun getAllNotes(): Flow<List<Note>> =
        localDataSource.getAllNotes()

    override fun getNoteById(uid: String): Flow<Note?> =
        localDataSource.getNoteById(uid)

    override suspend fun saveNote(note: Note) {
        val noteWithTimestamp = note.copy(changedAt = Date())
        localDataSource.saveNote(noteWithTimestamp)
        syncInBackground()
    }

    override suspend fun deleteNote(uid: String) {
        localDataSource.deleteNote(uid)
        syncInBackground()
    }

    override suspend fun syncNotes() {
        remoteDataSource.fetchNotes()
            .onSuccess { serverNotes ->
                localDataSource.replaceAll(serverNotes)
                log.info("syncNotes: загружено {} заметок с сервера", serverNotes.size)
            }
    }

    private fun syncInBackground() {
        appScope.launch {
            val allNotes = localDataSource.currentNotes()
            remoteDataSource.syncNotes(allNotes)
                .onSuccess { serverNotes ->
                    localDataSource.replaceAll(serverNotes)
                    log.info("sync: синхронизировано с сервером")
                }
        }
    }
}
