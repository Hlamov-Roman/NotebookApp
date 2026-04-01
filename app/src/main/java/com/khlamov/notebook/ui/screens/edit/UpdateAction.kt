package com.khlamov.notebook.ui.screens.edit

import com.khlamov.notebook.model.Importance
import java.util.Date

sealed interface UpdateAction {
    data class Title(val title: String) : UpdateAction
    data class Content(val content: String) : UpdateAction
    data class SetImportance(val importance: Importance) : UpdateAction
    data class Color(val color: Int) : UpdateAction
    data class DestructEnabled(val enabled: Boolean) : UpdateAction
    data class DestructDate(val date: Date?) : UpdateAction
    data object OpenColorPicker : UpdateAction
    data object DismissColorPicker : UpdateAction
    data object ConfirmColorPicker : UpdateAction
    data class PickerHueAndSaturation(val hue: Float, val saturation: Float) : UpdateAction
    data class PickerBrightness(val brightness: Float) : UpdateAction
}
