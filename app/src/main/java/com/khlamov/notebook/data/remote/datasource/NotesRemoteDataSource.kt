package com.khlamov.notebook.data.remote.datasource

import com.khlamov.notebook.data.remote.api.TodoApiService
import com.khlamov.notebook.data.remote.mapper.toDto
import com.khlamov.notebook.data.remote.mapper.toNote
import com.khlamov.notebook.data.remote.model.TodoElementRequestDto
import com.khlamov.notebook.data.remote.model.TodoListRequestDto
import com.khlamov.notebook.domain.util.DataError
import com.khlamov.notebook.domain.util.Result
import com.khlamov.notebook.model.Note
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.slf4j.LoggerFactory
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class NotesRemoteDataSource(private val apiService: TodoApiService) {

    private val log = LoggerFactory.getLogger(NotesRemoteDataSource::class.java)
    private val mutex = Mutex()

    @Volatile
    var revision: Int = 0
        private set

    suspend fun fetchNotes(): Result<List<Note>, DataError.Network> {
        return try {
            val response = apiService.getList()
            revision = response.revision
            log.info("fetchNotes: получено {} заметок, ревизия={}", response.list.size, revision)
            Result.Success(response.list.map { it.toNote() })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            log.error("fetchNotes: ошибка", e)
            Result.Error(mapException(e))
        }
    }

    suspend fun syncNotes(notes: List<Note>): Result<List<Note>, DataError.Network> =
        mutationWithRetry {
            val request = TodoListRequestDto(list = notes.map { it.toDto() })
            val response = apiService.patchList(revision, request)
            revision = response.revision
            log.info("syncNotes: синхронизировано, ревизия={}", revision)
            response.list.map { it.toNote() }
        }

    suspend fun addNote(note: Note): Result<Note, DataError.Network> =
        mutationWithRetry {
            val request = TodoElementRequestDto(element = note.toDto())
            val response = apiService.addItem(revision, request)
            revision = response.revision
            log.info("addNote: добавлена uid={}, ревизия={}", note.uid, revision)
            response.element.toNote()
        }

    suspend fun updateNote(note: Note): Result<Note, DataError.Network> =
        mutationWithRetry {
            val request = TodoElementRequestDto(element = note.toDto())
            val response = apiService.updateItem(revision, note.uid, request)
            revision = response.revision
            log.info("updateNote: обновлена uid={}, ревизия={}", note.uid, revision)
            response.element.toNote()
        }

    suspend fun deleteNote(uid: String): Result<Note, DataError.Network> =
        mutationWithRetry {
            val response = apiService.deleteItem(revision, uid)
            revision = response.revision
            log.info("deleteNote: удалена uid={}, ревизия={}", uid, revision)
            response.element.toNote()
        }

    private suspend fun <T> mutationWithRetry(
        operation: suspend () -> T
    ): Result<T, DataError.Network> {
        return mutex.withLock {
            var delayMs = INITIAL_RETRY_DELAY_MS
            var attempt = 0
            while (true) {
                try {
                    return@withLock Result.Success(operation())
                } catch (e: HttpException) {
                    val code = e.code()
                    when {
                        code >= 500 -> {
                            attempt++
                            log.warn("Ошибка сервера ({}), попытка {}, повтор через {}мс", code, attempt, delayMs)
                            delay(delayMs)
                            delayMs = (delayMs * 2).coerceAtMost(MAX_RETRY_DELAY_MS)
                        }
                        code == 400 -> {
                            attempt++
                            if (attempt > MAX_REVISION_RETRIES) {
                                log.error("Превышен лимит попыток при 400")
                                return@withLock Result.Error(DataError.Network.REVISION_MISMATCH)
                            }
                            log.warn("Ошибка 400, подтягиваю актуальное состояние (попытка {})", attempt)
                            try {
                                val response = apiService.getList()
                                revision = response.revision
                                log.info("Актуальная ревизия={}, повторяю операцию", revision)
                            } catch (syncError: CancellationException) {
                                throw syncError
                            } catch (syncError: Exception) {
                                log.error("Не удалось подтянуть ревизию", syncError)
                                return@withLock Result.Error(DataError.Network.REVISION_MISMATCH)
                            }
                        }
                        else -> {
                            log.error("HTTP ошибка {}", code, e)
                            return@withLock Result.Error(mapHttpCode(code))
                        }
                    }
                } catch (e: IOException) {
                    attempt++
                    log.warn("Сетевая ошибка, попытка {}, повтор через {}мс", attempt, delayMs, e)
                    delay(delayMs)
                    delayMs = (delayMs * 2).coerceAtMost(MAX_RETRY_DELAY_MS)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    log.error("Неизвестная ошибка", e)
                    return@withLock Result.Error(DataError.Network.UNKNOWN)
                }
            }
            @Suppress("UNREACHABLE_CODE")
            error("unreachable")
        }
    }

    private fun mapException(e: Exception): DataError.Network = when (e) {
        is HttpException -> mapHttpCode(e.code())
        is IOException -> DataError.Network.NO_INTERNET
        else -> DataError.Network.UNKNOWN
    }

    private fun mapHttpCode(code: Int): DataError.Network = when (code) {
        400 -> DataError.Network.REVISION_MISMATCH
        401 -> DataError.Network.UNAUTHORIZED
        404 -> DataError.Network.NOT_FOUND
        in 500..599 -> DataError.Network.SERVER_ERROR
        else -> DataError.Network.UNKNOWN
    }

    companion object {
        private const val INITIAL_RETRY_DELAY_MS = 2_000L
        private const val MAX_RETRY_DELAY_MS = 30_000L
        private const val MAX_REVISION_RETRIES = 3
    }
}
