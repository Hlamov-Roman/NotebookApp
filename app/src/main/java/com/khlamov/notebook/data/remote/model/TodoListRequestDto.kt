package com.khlamov.notebook.data.remote.model

import kotlinx.serialization.Serializable

@Serializable
data class TodoListRequestDto(
    val status: String = "ok",
    val list: List<TodoItemDto>
)
