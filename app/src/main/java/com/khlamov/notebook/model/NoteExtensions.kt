package com.khlamov.notebook.model

import android.graphics.Color
import org.json.JSONObject
import java.util.Date

val Note.json: JSONObject
    get() {
        val obj = JSONObject()
        obj.put("uid", uid)
        obj.put("title", title)
        obj.put("content", content)

        if (color != Color.WHITE) {
            obj.put("color", color)
        }

        if (importance != Importance.NORMAL) {
            obj.put("importance", importance.name)
        }

        if (selfDestructDate != null) {
            obj.put("selfDestructDate", selfDestructDate.time)
        }

        return obj
    }

fun Note.Companion.parse(json: JSONObject): Note? {
    return try {
        val uid = json.getString("uid")
        val title = json.getString("title")
        val content = json.getString("content")

        val color = if (json.has("color")) json.getInt("color") else Color.WHITE

        val importance = if (json.has("importance")) {
            Importance.valueOf(json.getString("importance"))
        } else {
            Importance.NORMAL
        }

        val selfDestructDate = if (json.has("selfDestructDate")) {
            Date(json.getLong("selfDestructDate"))
        } else {
            null
        }

        Note(
            uid = uid,
            title = title,
            content = content,
            color = color,
            importance = importance,
            selfDestructDate = selfDestructDate
        )
    } catch (e: Exception) {
        null
    }
}
