package com.khlamov.notebook.domain.usecase

import com.khlamov.notebook.domain.repository.NoteRepository

class SyncNotesUseCase(private val repository: NoteRepository) {
    suspend operator fun invoke() = repository.syncNotes()
}
