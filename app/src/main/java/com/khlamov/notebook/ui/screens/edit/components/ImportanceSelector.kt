package com.khlamov.notebook.ui.screens.edit.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.khlamov.notebook.model.Importance
import com.khlamov.notebook.ui.theme.NotebookAppTheme

@Composable
fun ImportanceSelector(
    selected: Importance,
    onSelected: (Importance) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Важность",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Importance.entries.forEach { importance ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = selected == importance,
                        onClick = { onSelected(importance) }
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selected == importance,
                    onClick = { onSelected(importance) }
                )
                Text(
                    text = when (importance) {
                        Importance.LOW -> "Неважная"
                        Importance.NORMAL -> "Обычная"
                        Importance.HIGH -> "Важная"
                    },
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ImportanceSelectorPreview() {
    NotebookAppTheme {
        ImportanceSelector(selected = Importance.HIGH, onSelected = {})
    }
}
