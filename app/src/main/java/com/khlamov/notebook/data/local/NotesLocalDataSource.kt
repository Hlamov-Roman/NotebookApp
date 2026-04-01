package com.khlamov.notebook.data.local

import com.khlamov.notebook.data.local.db.NoteDao
import com.khlamov.notebook.data.local.db.toEntity
import com.khlamov.notebook.data.local.db.toNote
import com.khlamov.notebook.model.Note
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.slf4j.LoggerFactory

class NotesLocalDataSource(private val noteDao: NoteDao) {

    private val log = LoggerFactory.getLogger(NotesLocalDataSource::class.java)

    fun getAllNotes(): Flow<List<Note>> =
        noteDao.getAllNotes().map { entities -> entities.map { it.toNote() } }

    fun getNoteById(uid: String): Flow<Note?> =
        noteDao.getNoteById(uid).map { it?.toNote() }

    suspend fun currentNotes(): List<Note> =
        noteDao.getAllNotes().first().map { it.toNote() }

    suspend fun saveNote(note: Note) {
        noteDao.insertOrUpdate(note.toEntity())
        log.info("saveNote: uid={}, title='{}'", note.uid, note.title)
    }

    suspend fun deleteNote(uid: String) {
        noteDao.deleteById(uid)
        log.info("deleteNote: uid={}", uid)
    }

    suspend fun replaceAll(notes: List<Note>) {
        noteDao.deleteAll()
        noteDao.insertAll(notes.map { it.toEntity() })
        log.info("replaceAll: заменено на {} заметок", notes.size)
    }
}
