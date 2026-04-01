package com.khlamov.notebook.data.remote.model

import kotlinx.serialization.Serializable

@Serializable
data class TodoElementResponseDto(
    val status: String,
    val element: TodoItemDto,
    val revision: Int
)
