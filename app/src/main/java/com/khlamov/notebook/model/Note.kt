package com.khlamov.notebook.model

import android.graphics.Color
import java.util.Date
import java.util.UUID

data class Note(
    val uid: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    val color: Int = Color.WHITE,
    val importance: Importance = Importance.NORMAL,
    val selfDestructDate: Date? = null,
    val done: Boolean = false,
    val createdAt: Date = Date(),
    val changedAt: Date = Date()
) {
    companion object
}
