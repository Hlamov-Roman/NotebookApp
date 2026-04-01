package com.khlamov.notebook.ui.screens.edit

import android.graphics.Color
import com.khlamov.notebook.model.Importance
import java.util.Date

data class NoteUiState(
    val title: String = "",
    val content: String = "",
    val importance: Importance = Importance.NORMAL,
    val color: Int = Color.WHITE,
    val destructEnabled: Boolean = false,
    val destructDate: Date? = null,
    val isEntryValid: Boolean = false,
    val showColorPicker: Boolean = false,
    val pickerHue: Float = 0f,
    val pickerSaturation: Float = 1f,
    val pickerBrightness: Float = 1f
)
