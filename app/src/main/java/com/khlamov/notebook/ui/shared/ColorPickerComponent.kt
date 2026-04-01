package com.khlamov.notebook.ui.shared

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.khlamov.notebook.ui.theme.NotebookAppTheme

@Composable
fun ColorPickerDialog(
    hue: Float,
    saturation: Float,
    brightness: Float,
    onHueAndSaturationChange: (Float, Float) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val currentColor = Color.hsv(hue, saturation, brightness)
    val animatedColor by animateColorAsState(
        targetValue = currentColor,
        animationSpec = tween(300),
        label = "colorPreview"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Выбор цвета") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(animatedColor)
                        .border(2.dp, Color.Black, RoundedCornerShape(12.dp))
                )

                Text("Яркость", style = MaterialTheme.typography.titleSmall)
                BrightnessSlider(
                    brightness = brightness,
                    hue = hue,
                    saturation = saturation,
                    onBrightnessChange = onBrightnessChange
                )

                Text("Цвет", style = MaterialTheme.typography.titleSmall)
                ColorPicker(
                    hue = hue,
                    saturation = saturation,
                    brightness = brightness,
                    onColorChange = onHueAndSaturationChange
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Выбрать")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@Composable
private fun BrightnessSlider(
    brightness: Float,
    hue: Float,
    saturation: Float,
    onBrightnessChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Slider(
        value = brightness,
        onValueChange = onBrightnessChange,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun ColorPicker(
    hue: Float,
    saturation: Float,
    brightness: Float,
    onColorChange: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedHueFraction by animateFloatAsState(
        targetValue = hue / 360f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
        label = "hue"
    )
    val animatedSatFraction by animateFloatAsState(
        targetValue = 1f - saturation,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
        label = "saturation"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, Color.Gray, RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val h = (offset.x / size.width).coerceIn(0f, 1f) * 360f
                    val s = 1f - (offset.y / size.height).coerceIn(0f, 1f)
                    onColorChange(h, s)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val h = (change.position.x / size.width).coerceIn(0f, 1f) * 360f
                    val s = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                    onColorChange(h, s)
                }
            }
    ) {
        val hueColors = (0..360 step 30).map { Color.hsv(it.toFloat(), 1f, brightness) }
        drawRect(Brush.horizontalGradient(hueColors))

        drawRect(
            Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.hsv(0f, 0f, brightness))
            )
        )

        val crossX = animatedHueFraction * size.width
        val crossY = animatedSatFraction * size.height
        val crossRadius = 12.dp.toPx()

        drawCircle(
            color = Color.White.copy(alpha = pulseAlpha),
            radius = crossRadius * pulseScale,
            center = Offset(crossX, crossY),
            style = Stroke(width = 2.dp.toPx())
        )

        drawCircle(
            color = Color.hsv(hue, saturation, brightness),
            radius = crossRadius,
            center = Offset(crossX, crossY)
        )
        drawCircle(
            color = Color.White,
            radius = crossRadius,
            center = Offset(crossX, crossY),
            style = Stroke(width = 3.dp.toPx())
        )
        drawCircle(
            color = Color.Black,
            radius = crossRadius + 1.5.dp.toPx(),
            center = Offset(crossX, crossY),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ColorPickerPreview() {
    NotebookAppTheme {
        ColorPicker(
            hue = 180f,
            saturation = 0.8f,
            brightness = 1f,
            onColorChange = { _, _ -> },
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun BrightnessSliderPreview() {
    NotebookAppTheme {
        BrightnessSlider(
            brightness = 0.7f,
            hue = 200f,
            saturation = 0.8f,
            onBrightnessChange = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
