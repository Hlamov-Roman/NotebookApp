package com.khlamov.notebook.data.remote.api

import com.khlamov.notebook.data.remote.model.TodoElementRequestDto
import com.khlamov.notebook.data.remote.model.TodoElementResponseDto
import com.khlamov.notebook.data.remote.model.TodoListRequestDto
import com.khlamov.notebook.data.remote.model.TodoListResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface TodoApiService {

    @GET("list")
    suspend fun getList(): TodoListResponseDto

    @PATCH("list")
    suspend fun patchList(
        @Header("X-Last-Known-Revision") revision: Int,
        @Body request: TodoListRequestDto
    ): TodoListResponseDto

    @GET("list/{id}")
    suspend fun getItem(
        @Path("id") id: String
    ): TodoElementResponseDto

    @POST("list")
    suspend fun addItem(
        @Header("X-Last-Known-Revision") revision: Int,
        @Body request: TodoElementRequestDto
    ): TodoElementResponseDto

    @PUT("list/{id}")
    suspend fun updateItem(
        @Header("X-Last-Known-Revision") revision: Int,
        @Path("id") id: String,
        @Body request: TodoElementRequestDto
    ): TodoElementResponseDto

    @DELETE("list/{id}")
    suspend fun deleteItem(
        @Header("X-Last-Known-Revision") revision: Int,
        @Path("id") id: String
    ): TodoElementResponseDto
}
