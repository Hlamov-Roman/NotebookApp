package com.khlamov.notebook.data

import com.khlamov.notebook.model.Note
import com.khlamov.notebook.model.json
import com.khlamov.notebook.model.parse
import org.json.JSONArray
import java.io.File
import java.util.Date

class FileNotebook {

    private val _notes = mutableMapOf<String, Note>()

    val notes: List<Note>
        get() {
            removeExpired()
            return _notes.values.toList()
        }

    fun addOrUpdate(note: Note) {
        _notes[note.uid] = note
    }

    fun delete(uid: String) {
        _notes.remove(uid)
    }

    fun saveToFile(file: File) {
        removeExpired()
        val array = JSONArray(_notes.values.map { it.json })
        file.writeText(array.toString())
    }

    fun loadFromFile(file: File) {
        if (!file.exists()) return
        val text = file.readText().ifBlank { return }

        _notes.clear()
        val array = JSONArray(text)
        for (i in 0 until array.length()) {
            Note.parse(array.getJSONObject(i))?.let { _notes[it.uid] = it }
        }
        removeExpired()
    }

    private fun removeExpired() {
        val now = Date()
        _notes.entries.removeAll { it.value.selfDestructDate?.before(now) == true }
    }
}
