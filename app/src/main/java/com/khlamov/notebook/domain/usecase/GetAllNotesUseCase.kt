package com.khlamov.notebook.domain.usecase

import com.khlamov.notebook.domain.repository.NoteRepository
import com.khlamov.notebook.model.Note
import kotlinx.coroutines.flow.Flow

class GetAllNotesUseCase(private val repository: NoteRepository) {
    operator fun invoke(): Flow<List<Note>> = repository.getAllNotes()
}
