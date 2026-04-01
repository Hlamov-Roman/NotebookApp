package com.khlamov.notebook.data.remote.model

import kotlinx.serialization.Serializable

@Serializable
data class TodoElementRequestDto(
    val status: String = "ok",
    val element: TodoItemDto
)
