package com.khlamov.notebook.ui.screens.list

import android.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.khlamov.notebook.model.Importance
import com.khlamov.notebook.model.Note
import com.khlamov.notebook.ui.navigation.NavigationDestination
import com.khlamov.notebook.ui.theme.NotebookAppTheme
import java.util.Date
import androidx.compose.ui.graphics.Color as ComposeColor

object NoteListDestination : NavigationDestination {
    override val route = "note_list"
    override val title = "Заметки"
}

private val testNotes = listOf(
    Note(
        title = "Купить продукты",
        content = "Молоко, хлеб, яйца, сыр",
        importance = Importance.HIGH,
        color = Color.parseColor("#FFCDD2")
    ),
    Note(
        title = "Самоуничтожающаяся заметка",
        content = "Эта заметка исчезнет через час",
        importance = Importance.HIGH,
        color = Color.parseColor("#FFF9C4"),
        selfDestructDate = Date(System.currentTimeMillis() + 3_600_000)
    ),
    Note(
        title = "Заметка без цвета",
        content = "Белый цвет по умолчанию, важность обычная"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteListScreen(
    onNoteClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(NoteListDestination.title) })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNoteClick) {
                Icon(Icons.Filled.Add, contentDescription = "Новая заметка")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(testNotes) { note ->
                NoteCard(note = note, onClick = onNoteClick)
            }
        }
    }
}

@Composable
private fun NoteCard(
    note: Note,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = ComposeColor(note.color)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = when (note.importance) {
                        Importance.HIGH -> "!!!"
                        Importance.NORMAL -> ""
                        Importance.LOW -> "..."
                    },
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
            if (note.selfDestructDate != null) {
                Text(
                    text = "Самоуничтожится",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NoteListScreenPreview() {
    NotebookAppTheme {
        NoteListScreen(onNoteClick = {})
    }
}

@Preview(showBackground = true)
@Composable
fun NoteCardPreview() {
    NotebookAppTheme {
        NoteCard(
            note = Note(
                title = "Тестовая заметка",
                content = "Содержимое заметки",
                importance = Importance.HIGH,
                color = Color.parseColor("#FFCDD2")
            ),
            onClick = {}
        )
    }
}
