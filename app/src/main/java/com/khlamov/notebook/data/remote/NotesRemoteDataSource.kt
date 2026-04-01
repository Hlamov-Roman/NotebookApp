package com.khlamov.notebook.data.remote

import com.khlamov.notebook.model.Note
import org.slf4j.LoggerFactory

class NotesRemoteDataSource {

    private val log = LoggerFactory.getLogger(NotesRemoteDataSource::class.java)

    suspend fun fetchNotes(): List<Note> {
        log.info("fetchNotes: загрузка заметок с бэкенда (заглушка)")
        return emptyList()
    }

    suspend fun pushNote(note: Note) {
        log.info("pushNote: отправка заметки uid={}, title='{}' на бэкенд (заглушка)", note.uid, note.title)
    }

    suspend fun deleteNote(uid: String) {
        log.info("deleteNote: удаление заметки uid={} с бэкенда (заглушка)", uid)
    }

    suspend fun pushAllNotes(notes: List<Note>) {
        log.info("pushAllNotes: отправка {} заметок на бэкенд (заглушка)", notes.size)
    }
}
