package com.khlamov.notebook.ui.screens.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import com.khlamov.notebook.ui.navigation.NavigationDestination
import com.khlamov.notebook.ui.screens.edit.components.ColorSelector
import com.khlamov.notebook.ui.screens.edit.components.ContentField
import com.khlamov.notebook.ui.screens.edit.components.DestructDateSelector
import com.khlamov.notebook.ui.screens.edit.components.ImportanceSelector
import com.khlamov.notebook.ui.screens.edit.components.TitleField
import com.khlamov.notebook.ui.shared.ColorPickerDialog
import com.khlamov.notebook.ui.theme.NotebookAppTheme

object EditNoteDestination : NavigationDestination {
    override val route = "edit_note"
    override val title = "Заметка"
    const val NOTE_ID_ARG = "noteId"
    val routeWithArgs = "$route?$NOTE_ID_ARG={$NOTE_ID_ARG}"
    fun createRoute(noteId: String? = null) =
        if (noteId != null) "$route?$NOTE_ID_ARG=$noteId" else route
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditNoteScreen(
    viewModel: EditNoteViewModel,
    onNavigateBack: () -> Unit
) {
    val state = viewModel.uiState

    if (state.showColorPicker) {
        ColorPickerDialog(
            hue = state.pickerHue,
            saturation = state.pickerSaturation,
            brightness = state.pickerBrightness,
            onHueAndSaturationChange = { h, s ->
                viewModel.handleAction(UpdateAction.PickerHueAndSaturation(h, s))
            },
            onBrightnessChange = { b ->
                viewModel.handleAction(UpdateAction.PickerBrightness(b))
            },
            onConfirm = { viewModel.handleAction(UpdateAction.ConfirmColorPicker) },
            onDismiss = { viewModel.handleAction(UpdateAction.DismissColorPicker) }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(EditNoteDestination.title) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .imePadding()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            NoteInputForm(
                state = state,
                onAction = viewModel::handleAction
            )

            Button(
                onClick = {
                    viewModel.saveNote()
                    onNavigateBack()
                },
                enabled = state.isEntryValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Сохранить")
            }
        }
    }
}

@Composable
private fun NoteInputForm(
    state: NoteUiState,
    onAction: (UpdateAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TitleField(
            value = state.title,
            onValueChange = { onAction(UpdateAction.Title(it)) }
        )

        ContentField(
            value = state.content,
            onValueChange = { onAction(UpdateAction.Content(it)) }
        )

        ImportanceSelector(
            selected = state.importance,
            onSelected = { onAction(UpdateAction.SetImportance(it)) }
        )

        ColorSelector(
            selectedColor = state.color,
            onColorSelected = { onAction(UpdateAction.Color(it)) },
            onOpenColorPicker = { onAction(UpdateAction.OpenColorPicker) }
        )

        DestructDateSelector(
            enabled = state.destructEnabled,
            onEnabledChange = { onAction(UpdateAction.DestructEnabled(it)) },
            date = state.destructDate,
            onDateSelected = { onAction(UpdateAction.DestructDate(it)) }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EditNoteScreenPreview() {
    NotebookAppTheme {
        EditNoteScreen(
            viewModel = EditNoteViewModel(SavedStateHandle()),
            onNavigateBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun NoteInputFormPreview() {
    NotebookAppTheme {
        NoteInputForm(
            state = NoteUiState(title = "Тест", content = "Содержимое"),
            onAction = {}
        )
    }
}
