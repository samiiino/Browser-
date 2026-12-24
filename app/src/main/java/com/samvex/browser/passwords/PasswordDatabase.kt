package com.samvex.browser.passwords

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

internal class PasswordDatabase(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    init {
        PasswordVaultCrypto.init(context)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE $TABLE (
                $COL_ID         INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE      TEXT    NOT NULL DEFAULT '',
                $COL_URL        TEXT    NOT NULL DEFAULT '',
                $COL_USERNAME   TEXT    NOT NULL DEFAULT '',
                $COL_PASSWORD   TEXT    NOT NULL DEFAULT '',
                $COL_NOTES      TEXT    NOT NULL DEFAULT '',
                $COL_CREATED_AT INTEGER NOT NULL DEFAULT 0,
                $COL_UPDATED_AT INTEGER NOT NULL DEFAULT 0
            )"""
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    private fun seal(value: String): String = PasswordVaultCrypto.encrypt(value)

    private fun unseal(value: String?): String =
        runCatching { PasswordVaultCrypto.decrypt(value.orEmpty()) }.getOrDefault("")

    private fun values(entry: PasswordEntry): ContentValues = ContentValues().apply {
        put(COL_TITLE, seal(entry.title))
        put(COL_URL, seal(entry.url))
        put(COL_USERNAME, seal(entry.username))
        put(COL_PASSWORD, seal(entry.password))
        put(COL_NOTES, seal(entry.notes))
        put(COL_CREATED_AT, entry.createdAt)
        put(COL_UPDATED_AT, entry.updatedAt)
    }

    fun readAll(): List<PasswordEntry> {
        val result = ArrayList<PasswordEntry>()
        readableDatabase.query(TABLE, null, null, null, null, null, "$COL_UPDATED_AT DESC").use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow(COL_ID)
            val titleIndex = cursor.getColumnIndexOrThrow(COL_TITLE)
            val urlIndex = cursor.getColumnIndexOrThrow(COL_URL)
            val usernameIndex = cursor.getColumnIndexOrThrow(COL_USERNAME)
            val passwordIndex = cursor.getColumnIndexOrThrow(COL_PASSWORD)
            val notesIndex = cursor.getColumnIndexOrThrow(COL_NOTES)
            val createdIndex = cursor.getColumnIndexOrThrow(COL_CREATED_AT)
            val updatedIndex = cursor.getColumnIndexOrThrow(COL_UPDATED_AT)
            while (cursor.moveToNext()) {
                if (PasswordVaultCrypto.isLegacy(cursor.getString(passwordIndex).orEmpty())) legacyNeedsMigration = true
                result.add(
                    PasswordEntry(
                        id = cursor.getLong(idIndex),
                        title = unseal(cursor.getString(titleIndex)),
                        url = unseal(cursor.getString(urlIndex)),
                        username = unseal(cursor.getString(usernameIndex)),
                        password = unseal(cursor.getString(passwordIndex)),
                        notes = unseal(cursor.getString(notesIndex)),
                        createdAt = cursor.getLong(createdIndex),
                        updatedAt = cursor.getLong(updatedIndex)
                    )
                )
            }
        }
        if (legacyNeedsMigration) migrateLegacy(result)
        return result
    }

    @Volatile private var legacyNeedsMigration = false

    /** Re-encrypts rows written by older versions with the fast in-process data key, in one transaction. */
    private fun migrateLegacy(entries: List<PasswordEntry>) {
        runCatching {
            val db = writableDatabase
            db.beginTransaction()
            try {
                entries.filter { it.password.isNotEmpty() }.forEach { db.update(TABLE, values(it), "$COL_ID = ?", arrayOf(it.id.toString())) }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
            legacyNeedsMigration = false
        }
    }

    fun insert(entry: PasswordEntry): Long = writableDatabase.insert(TABLE, null, values(entry))

    fun insertAll(entries: List<PasswordEntry>, onProgress: ((Int, Int) -> Unit)? = null) {
        if (entries.isEmpty()) return
        val db = writableDatabase
        db.beginTransaction()
        try {
            entries.forEachIndexed { index, entry ->
                db.insert(TABLE, null, values(entry))
                if (onProgress != null && (index % 5 == 4 || index == entries.lastIndex)) onProgress(index + 1, entries.size)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun update(entry: PasswordEntry) {
        writableDatabase.update(TABLE, values(entry), "$COL_ID = ?", arrayOf(entry.id.toString()))
    }

    fun delete(id: Long) {
        writableDatabase.delete(TABLE, "$COL_ID = ?", arrayOf(id.toString()))
    }

    fun deleteAll() {
        writableDatabase.delete(TABLE, null, null)
    }

    companion object {
        const val DB_NAME = "samvex_passwords.db"
        const val DB_VERSION = 1
        const val TABLE = "passwords"
        const val COL_ID = "id"
        const val COL_TITLE = "title"
        const val COL_URL = "url"
        const val COL_USERNAME = "username"
        const val COL_PASSWORD = "password"
        const val COL_NOTES = "notes"
        const val COL_CREATED_AT = "created_at"
        const val COL_UPDATED_AT = "updated_at"
    }
}
