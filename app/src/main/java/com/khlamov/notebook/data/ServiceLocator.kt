package com.khlamov.notebook.data

import com.khlamov.notebook.data.local.NotesLocalDataSource
import com.khlamov.notebook.data.remote.NotesRemoteDataSource
import com.khlamov.notebook.data.repository.NoteRepositoryImpl
import com.khlamov.notebook.domain.repository.NoteRepository
import java.io.File

object ServiceLocator {

    lateinit var noteRepository: NoteRepository
        private set

    fun init(filesDir: File) {
        val notebook = FileNotebook()
        val localDataSource = NotesLocalDataSource(notebook, File(filesDir, "notes.json"))
        val remoteDataSource = NotesRemoteDataSource()
        noteRepository = NoteRepositoryImpl(localDataSource, remoteDataSource)
    }
}
