package com.khlamov.notebook.domain.usecase

import com.khlamov.notebook.domain.repository.NoteRepository
import com.khlamov.notebook.model.Note
import kotlinx.coroutines.flow.Flow

class GetNoteByIdUseCase(private val repository: NoteRepository) {
    operator fun invoke(uid: String): Flow<Note?> = repository.getNoteById(uid)
}
