package com.khlamov.notebook.data.local.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey
    @ColumnInfo(name = "uid") val uid: String,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "content") val content: String,
    @ColumnInfo(name = "color") val color: Int,
    @ColumnInfo(name = "importance") val importance: String,
    @ColumnInfo(name = "self_destruct_date") val selfDestructDate: Long?,
    @ColumnInfo(name = "done") val done: Boolean,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "changed_at") val changedAt: Long
)
