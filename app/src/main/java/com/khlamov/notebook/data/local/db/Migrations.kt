package com.khlamov.notebook.data.local.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Миграция 1→2: importance из TEXT (имя enum) в INTEGER (ordinal).
 * LOW→0, NORMAL→1, HIGH→2
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE notes_new (
                uid TEXT NOT NULL,
                title TEXT NOT NULL,
                content TEXT NOT NULL,
                color INTEGER NOT NULL,
                importance INTEGER NOT NULL DEFAULT 1,
                self_destruct_date INTEGER,
                done INTEGER NOT NULL,
                created_at INTEGER NOT NULL,
                changed_at INTEGER NOT NULL,
                PRIMARY KEY(uid)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            INSERT INTO notes_new (uid, title, content, color, importance, self_destruct_date, done, created_at, changed_at)
            SELECT uid, title, content, color,
                CASE importance
                    WHEN 'LOW' THEN 0
                    WHEN 'NORMAL' THEN 1
                    WHEN 'HIGH' THEN 2
                    ELSE 1
                END,
                self_destruct_date, done, created_at, changed_at
            FROM notes
            """.trimIndent()
        )
        db.execSQL("DROP TABLE notes")
        db.execSQL("ALTER TABLE notes_new RENAME TO notes")
    }
}

/**
 * Миграция 2→3: переименование колонки self_destruct_date → deadline.
 */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE notes_new (
                uid TEXT NOT NULL,
                title TEXT NOT NULL,
                content TEXT NOT NULL,
                color INTEGER NOT NULL,
                importance INTEGER NOT NULL DEFAULT 1,
                deadline INTEGER,
                done INTEGER NOT NULL,
                created_at INTEGER NOT NULL,
                changed_at INTEGER NOT NULL,
                PRIMARY KEY(uid)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            INSERT INTO notes_new (uid, title, content, color, importance, deadline, done, created_at, changed_at)
            SELECT uid, title, content, color, importance, self_destruct_date, done, created_at, changed_at
            FROM notes
            """.trimIndent()
        )
        db.execSQL("DROP TABLE notes")
        db.execSQL("ALTER TABLE notes_new RENAME TO notes")
    }
}
