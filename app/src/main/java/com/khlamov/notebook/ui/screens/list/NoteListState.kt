package com.khlamov.notebook.ui.screens.list

import com.khlamov.notebook.model.Note

sealed interface NoteListState {
    data object Loading : NoteListState
    data class Success(val notes: List<Note>) : NoteListState
}
