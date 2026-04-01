package com.khlamov.notebook.ui.screens.list

import androidx.lifecycle.ViewModel
import com.khlamov.notebook.data.NoteStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class NoteListViewModel : ViewModel() {

    private val _state = MutableStateFlow<NoteListState>(NoteListState.Loading)
    val state: StateFlow<NoteListState> = _state.asStateFlow()

    init {
        loadNotes()
    }

    fun loadNotes() {
        _state.value = NoteListState.Success(notes = NoteStore.notebook.notes)
    }

    fun deleteNote(uid: String) {
        NoteStore.notebook.delete(uid)
        NoteStore.save()
        loadNotes()
    }
}
