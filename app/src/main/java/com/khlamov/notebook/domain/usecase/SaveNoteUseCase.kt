package com.khlamov.notebook.domain.usecase

import com.khlamov.notebook.domain.repository.NoteRepository
import com.khlamov.notebook.model.Note

class SaveNoteUseCase(private val repository: NoteRepository) {
    suspend operator fun invoke(note: Note) = repository.saveNote(note)
}
