package com.khlamov.notebook.data.remote.mapper

import android.graphics.Color
import com.khlamov.notebook.data.remote.model.TodoItemDto
import com.khlamov.notebook.model.Importance
import com.khlamov.notebook.model.Note
import java.util.Date

private const val DEVICE_ID = "android-notebook-app"

fun Note.toDto(): TodoItemDto {
    return TodoItemDto(
        id = uid,
        text = buildApiText(title, content),
        importance = importance.toApiString(),
        deadline = selfDestructDate?.time?.div(1000),
        done = done,
        color = if (color != Color.WHITE) color.toHexColor() else null,
        createdAt = createdAt.time / 1000,
        changedAt = changedAt.time / 1000,
        lastUpdatedBy = DEVICE_ID
    )
}

fun TodoItemDto.toNote(): Note {
    val (title, content) = parseApiText(text)
    return Note(
        uid = id,
        title = title,
        content = content,
        color = color.toIntColor(),
        importance = importanceFromApi(importance),
        selfDestructDate = deadline?.let { Date(it * 1000) },
        done = done,
        createdAt = Date(createdAt * 1000),
        changedAt = Date(changedAt * 1000)
    )
}

private fun Importance.toApiString(): String = when (this) {
    Importance.LOW -> "low"
    Importance.NORMAL -> "basic"
    Importance.HIGH -> "important"
}

private fun importanceFromApi(value: String): Importance = when (value) {
    "low" -> Importance.LOW
    "important" -> Importance.HIGH
    else -> Importance.NORMAL
}

private fun buildApiText(title: String, content: String): String {
    return if (content.isBlank()) title else "$title\n$content"
}

private fun parseApiText(text: String): Pair<String, String> {
    val newlineIndex = text.indexOf('\n')
    return if (newlineIndex == -1) {
        text to ""
    } else {
        text.substring(0, newlineIndex) to text.substring(newlineIndex + 1)
    }
}

fun String?.toIntColor(): Int {
    if (this == null) return Color.WHITE
    return try {
        Color.parseColor(this)
    } catch (_: Exception) {
        Color.WHITE
    }
}

fun Int.toHexColor(): String {
    return String.format("#%06X", 0xFFFFFF and this)
}
