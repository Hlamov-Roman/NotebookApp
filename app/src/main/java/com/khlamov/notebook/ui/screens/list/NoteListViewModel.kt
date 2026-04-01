package com.khlamov.notebook.ui.screens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.khlamov.notebook.data.ServiceLocator
import com.khlamov.notebook.domain.usecase.DeleteNoteUseCase
import com.khlamov.notebook.domain.usecase.GetAllNotesUseCase
import com.khlamov.notebook.domain.usecase.SyncNotesUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NoteListViewModel(
    getAllNotesUseCase: GetAllNotesUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase,
    private val syncNotesUseCase: SyncNotesUseCase
) : ViewModel() {

    val state: StateFlow<NoteListState> = getAllNotesUseCase()
        .map { notes -> NoteListState.Success(notes = notes) as NoteListState }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = NoteListState.Loading
        )

    init {
        syncFromServer()
    }

    fun deleteNote(uid: String) {
        viewModelScope.launch {
            deleteNoteUseCase(uid)
        }
    }

    fun syncFromServer() {
        viewModelScope.launch(Dispatchers.IO) {
            syncNotesUseCase()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = ServiceLocator.noteRepository
                return NoteListViewModel(
                    getAllNotesUseCase = GetAllNotesUseCase(repository),
                    deleteNoteUseCase = DeleteNoteUseCase(repository),
                    syncNotesUseCase = SyncNotesUseCase(repository)
                ) as T
            }
        }
    }
}
