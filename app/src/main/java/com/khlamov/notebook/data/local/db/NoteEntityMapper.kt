package com.khlamov.notebook.data.local.db

import com.khlamov.notebook.model.Importance
import com.khlamov.notebook.model.Note
import java.util.Date

fun Note.toEntity(): NoteEntity {
    return NoteEntity(
        uid = uid,
        title = title,
        content = content,
        color = color,
        importance = importance.name,
        selfDestructDate = selfDestructDate?.time,
        done = done,
        createdAt = createdAt.time,
        changedAt = changedAt.time
    )
}

fun NoteEntity.toNote(): Note {
    return Note(
        uid = uid,
        title = title,
        content = content,
        color = color,
        importance = try {
            Importance.valueOf(importance)
        } catch (_: Exception) {
            Importance.NORMAL
        },
        selfDestructDate = selfDestructDate?.let { Date(it) },
        done = done,
        createdAt = Date(createdAt),
        changedAt = Date(changedAt)
    )
}
