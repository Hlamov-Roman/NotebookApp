package com.khlamov.notebook.data

import java.io.File

object NoteStore {
    val notebook = FileNotebook()
    private var file: File? = null

    fun init(filesDir: File) {
        file = File(filesDir, "notes.json")
        notebook.loadFromFile(file!!)
    }

    fun save() {
        file?.let { notebook.saveToFile(it) }
    }
}
