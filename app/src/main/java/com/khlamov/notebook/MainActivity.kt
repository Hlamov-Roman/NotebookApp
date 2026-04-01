package com.khlamov.notebook

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.khlamov.notebook.model.Importance
import com.khlamov.notebook.model.Note
import com.khlamov.notebook.ui.theme.NotebookAppTheme
import java.util.Date
import androidx.compose.ui.graphics.Color as ComposeColor

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val testNotes = listOf(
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

        setContent {
            NotebookAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NoteList(
                        notes = testNotes,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun NoteList(notes: List<Note>, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(notes) { note ->
            NoteCard(note)
        }
    }
}

@Composable
fun NoteCard(note: Note) {
    val bgColor = ComposeColor(note.color)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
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
