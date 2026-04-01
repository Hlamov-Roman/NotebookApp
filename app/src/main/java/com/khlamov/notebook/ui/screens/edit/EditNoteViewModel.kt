package com.khlamov.notebook.ui.screens.edit

import android.graphics.Color
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.khlamov.notebook.data.NoteStore
import com.khlamov.notebook.model.Note

class EditNoteViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val noteId: String? = savedStateHandle[EditNoteDestination.NOTE_ID_ARG]

    var uiState by mutableStateOf(NoteUiState())
        private set

    init {
        if (noteId != null) {
            val note = NoteStore.notebook.notes.find { it.uid == noteId }
            if (note != null) {
                val hsv = floatArrayOf(0f, 1f, 1f)
                Color.colorToHSV(note.color, hsv)
                uiState = NoteUiState(
                    title = note.title,
                    content = note.content,
                    importance = note.importance,
                    color = note.color,
                    destructEnabled = note.selfDestructDate != null,
                    destructDate = note.selfDestructDate,
                    isEntryValid = note.title.isNotBlank(),
                    pickerHue = hsv[0],
                    pickerSaturation = hsv[1],
                    pickerBrightness = hsv[2]
                )
            }
        }
    }

    fun saveNote() {
        val note = Note(
            uid = noteId ?: java.util.UUID.randomUUID().toString(),
            title = uiState.title,
            content = uiState.content,
            importance = uiState.importance,
            color = uiState.color,
            selfDestructDate = if (uiState.destructEnabled) uiState.destructDate else null
        )
        NoteStore.notebook.addOrUpdate(note)
        NoteStore.save()
    }

    fun handleAction(action: UpdateAction) {
        uiState = when (action) {
            is UpdateAction.Title -> uiState.copy(
                title = action.title,
                isEntryValid = validateInput(uiState.copy(title = action.title))
            )
            is UpdateAction.Content -> uiState.copy(content = action.content)
            is UpdateAction.SetImportance -> uiState.copy(importance = action.importance)
            is UpdateAction.Color -> uiState.copy(color = action.color)
            is UpdateAction.DestructEnabled -> uiState.copy(
                destructEnabled = action.enabled,
                destructDate = if (!action.enabled) null else uiState.destructDate
            )
            is UpdateAction.DestructDate -> uiState.copy(destructDate = action.date)

            is UpdateAction.OpenColorPicker -> {
                val hsv = floatArrayOf(0f, 1f, 1f)
                Color.colorToHSV(uiState.color, hsv)
                uiState.copy(
                    showColorPicker = true,
                    pickerHue = hsv[0],
                    pickerSaturation = hsv[1],
                    pickerBrightness = hsv[2]
                )
            }
            is UpdateAction.DismissColorPicker -> uiState.copy(showColorPicker = false)
            is UpdateAction.ConfirmColorPicker -> {
                val argb = Color.HSVToColor(
                    floatArrayOf(uiState.pickerHue, uiState.pickerSaturation, uiState.pickerBrightness)
                )
                uiState.copy(color = argb, showColorPicker = false)
            }
            is UpdateAction.PickerHueAndSaturation -> uiState.copy(
                pickerHue = action.hue,
                pickerSaturation = action.saturation
            )
            is UpdateAction.PickerBrightness -> uiState.copy(pickerBrightness = action.brightness)
        }
    }

    private fun validateInput(state: NoteUiState = uiState): Boolean {
        return state.title.isNotBlank()
    }
}
