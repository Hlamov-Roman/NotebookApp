package com.khlamov.notebook.data

import com.khlamov.notebook.model.Note
import com.khlamov.notebook.model.json
import com.khlamov.notebook.model.parse
import org.json.JSONArray
import org.slf4j.LoggerFactory
import java.io.File
import java.util.Date

class FileNotebook {

    private val log = LoggerFactory.getLogger(FileNotebook::class.java)
    private val _notes = mutableMapOf<String, Note>()

    val notes: List<Note>
        get() {
            removeExpired()
            return _notes.values.toList()
        }

    fun addOrUpdate(note: Note) {
        _notes[note.uid] = note
        log.info("addOrUpdate: uid={}, title='{}'", note.uid, note.title)
    }

    fun replaceAll(notes: List<Note>) {
        _notes.clear()
        for (note in notes) {
            _notes[note.uid] = note
        }
        log.info("replaceAll: заменено на {} заметок", notes.size)
    }

    fun delete(uid: String) {
        val removed = _notes.remove(uid)
        if (removed != null) {
            log.info("delete: uid={}, title='{}'", uid, removed.title)
        } else {
            log.warn("delete: заметка с uid={} не найдена", uid)
        }
    }

    fun saveToFile(file: File) {
        removeExpired()
        val array = JSONArray(_notes.values.map { it.json })
        file.writeText(array.toString())
        log.info("saveToFile: сохранено {} заметок в {}", _notes.size, file.name)
    }

    fun loadFromFile(file: File) {
        if (!file.exists()) {
            log.warn("loadFromFile: файл {} не существует", file.name)
            return
        }
        val text = file.readText().ifBlank {
            log.warn("loadFromFile: файл {} пуст", file.name)
            return
        }

        _notes.clear()
        val array = JSONArray(text)
        for (i in 0 until array.length()) {
            Note.parse(array.getJSONObject(i))?.let { _notes[it.uid] = it }
        }
        log.info("loadFromFile: загружено {} заметок из {}", _notes.size, file.name)
        removeExpired()
    }

    private fun removeExpired() {
        val now = Date()
        val expiredCount = _notes.values.count { it.selfDestructDate?.before(now) == true }
        _notes.entries.removeAll { it.value.selfDestructDate?.before(now) == true }
        if (expiredCount > 0) {
            log.warn("removeExpired: удалено {} просроченных заметок", expiredCount)
        }
    }
}
