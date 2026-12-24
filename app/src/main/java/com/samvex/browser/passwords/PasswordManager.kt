package com.samvex.browser.passwords

import android.content.Context

object PasswordManager {

    @Volatile
    private var database: PasswordDatabase? = null

    private fun db(context: Context): PasswordDatabase =
        database ?: synchronized(this) {
            database ?: PasswordDatabase(context).also { database = it }
        }

    fun getAll(context: Context): List<PasswordEntry> = db(context).readAll()

    fun add(context: Context, entry: PasswordEntry): Long = db(context).insert(entry)

    fun update(context: Context, entry: PasswordEntry) {
        db(context).update(entry.copy(updatedAt = System.currentTimeMillis()))
    }

    fun delete(context: Context, id: Long) = db(context).delete(id)

    fun deleteAll(context: Context) = db(context).deleteAll()

    fun importEntries(context: Context, incoming: List<PasswordEntry>, onProgress: ((Int, Int) -> Unit)? = null): ImportSummary {
        val database = db(context)
        val seen = HashSet<String>()
        database.readAll().forEach { seen.add(signature(it)) }
        val fresh = ArrayList<PasswordEntry>()
        var duplicates = 0
        for (entry in incoming) {
            if (seen.add(signature(entry))) fresh.add(entry) else duplicates++
        }
        database.insertAll(fresh, onProgress)
        return ImportSummary(imported = fresh.size, duplicates = duplicates)
    }

    private fun signature(entry: PasswordEntry): String =
        PasswordHosts.normalizedUrl(entry.url) + "\u0000" + entry.username + "\u0000" + entry.password
}
