package com.khlamov.notebook.ui.screens.edit.components

import android.graphics.Color
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.khlamov.notebook.ui.theme.NotebookAppTheme
import androidx.compose.ui.graphics.Color as ComposeColor

val noteColors = listOf(
    Color.WHITE,
    Color.parseColor("#FFCDD2"),
    Color.parseColor("#E1BEE7"),
    Color.parseColor("#BBDEFB"),
    Color.parseColor("#C8E6C9"),
    Color.parseColor("#FFF9C4"),
    Color.parseColor("#FFE0B2")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorSelector(
    selectedColor: Int,
    onColorSelected: (Int) -> Unit,
    onOpenColorPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Цвет",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            noteColors.forEach { color ->
                ColorSquare(
                    color = color,
                    isSelected = selectedColor == color,
                    onClick = { onColorSelected(color) }
                )
            }
            PaletteSquare(
                customColor = if (selectedColor !in noteColors) selectedColor else null,
                isSelected = selectedColor !in noteColors,
                onClick = { onOpenColorPicker() },
                onLongClick = { onOpenColorPicker() }
            )
        }
    }
}

@Composable
fun ColorSquare(
    color: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(ComposeColor(color))
            .border(2.dp, ComposeColor.Black, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            Text("✓", color = ComposeColor.Black)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PaletteSquare(
    customColor: Int?,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rainbowBrush = Brush.sweepGradient(
        listOf(
            ComposeColor.Red,
            ComposeColor.Yellow,
            ComposeColor.Green,
            ComposeColor.Cyan,
            ComposeColor.Blue,
            ComposeColor.Magenta,
            ComposeColor.Red
        )
    )

    Box(
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(6.dp))
            .then(
                if (customColor != null) {
                    Modifier.background(ComposeColor(customColor))
                } else {
                    Modifier.background(rainbowBrush)
                }
            )
            .border(2.dp, ComposeColor.Black, RoundedCornerShape(6.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            Text("✓", color = ComposeColor.Black)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ColorSelectorPreview() {
    NotebookAppTheme {
        ColorSelector(
            selectedColor = Color.WHITE,
            onColorSelected = {},
            onOpenColorPicker = {}
        )
    }
}
