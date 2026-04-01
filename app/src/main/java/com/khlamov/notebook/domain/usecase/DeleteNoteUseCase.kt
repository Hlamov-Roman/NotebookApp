package com.khlamov.notebook.domain.usecase

import com.khlamov.notebook.domain.repository.NoteRepository

class DeleteNoteUseCase(private val repository: NoteRepository) {
    suspend operator fun invoke(uid: String) = repository.deleteNote(uid)
}
