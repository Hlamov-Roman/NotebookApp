package com.khlamov.notebook.ui.screens.edit

import android.graphics.Color
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class EditNoteViewModel : ViewModel() {

    var uiState by mutableStateOf(NoteUiState())
        private set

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
