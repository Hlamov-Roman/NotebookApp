package com.khlamov.notebook.data

import android.content.Context
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.khlamov.notebook.data.local.NotesLocalDataSource
import com.khlamov.notebook.data.local.db.AppDatabase
import com.khlamov.notebook.data.remote.api.TodoApiService
import com.khlamov.notebook.data.remote.datasource.NotesRemoteDataSource
import com.khlamov.notebook.data.repository.NoteRepositoryImpl
import com.khlamov.notebook.domain.repository.NoteRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

object ServiceLocator {

    private const val BASE_URL = "https://hive.mrdekk.ru/todo/"
    private const val AUTH_TOKEN = "23723f84-e73e-46ba-bbe0-e84e5b48f99f"

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var noteRepository: NoteRepository
        private set

    fun init(context: Context) {
        val database = AppDatabase.create(context)
        val localDataSource = NotesLocalDataSource(database.noteDao())

        val apiService = createApiService()
        val remoteDataSource = NotesRemoteDataSource(apiService)

        noteRepository = NoteRepositoryImpl(localDataSource, remoteDataSource, appScope)
    }

    private fun createApiService(): TodoApiService {
        val authInterceptor = Interceptor { chain ->
            val request = chain.request().newBuilder()
                .header("Authorization", "Bearer $AUTH_TOKEN")
                .build()
            chain.proceed(request)
        }

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()

        val json = Json {
            ignoreUnknownKeys = true
            explicitNulls = false
            encodeDefaults = true
        }
        val contentType = "application/json".toMediaType()

        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()

        return retrofit.create(TodoApiService::class.java)
    }
}
