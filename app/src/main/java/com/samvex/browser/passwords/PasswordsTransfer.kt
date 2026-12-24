package com.samvex.browser.passwords

import com.samvex.browser.backup.ARGON2_ITERATIONS
import com.samvex.browser.backup.ARGON2_MEMORY_KB
import com.samvex.browser.backup.ARGON2_PARALLELISM
import com.samvex.browser.backup.BackupCrypto
import com.samvex.browser.backup.InvalidBackupFileException
import com.samvex.browser.backup.WrongBackupPasswordException
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.EOFException
import java.io.InputStream
import java.io.OutputStream
import java.security.GeneralSecurityException

class UnsupportedPasswordFileException : Exception()

/**
 * Import / export of the vault.
 *
 * - Encrypted container ("SAMVEXPW1"): Argon2id-derived AES-256-GCM, same primitives as Samvex backups.
 * - CSV: the de-facto interchange format (Chrome, Edge, Firefox, Bitwarden and LastPass exports all
 *   read and write it), so it works as a migration path in and out of the browser.
 */
object PasswordsTransfer {
    private val MAGIC = "SAMVEXPW1".toByteArray(Charsets.US_ASCII)
    private const val MAX_MEMORY_KB = 262_144
    private const val MAX_ITERATIONS = 10
    private const val MAX_PARALLELISM = 8
    private const val GCM_IV_SIZE = 12

    const val MAX_IMPORT_BYTES = 32 * 1024 * 1024

    fun isEncryptedContainer(bytes: ByteArray): Boolean {
        if (bytes.size < MAGIC.size) return false
        for (i in MAGIC.indices) if (bytes[i] != MAGIC[i]) return false
        return true
    }

    fun readLimited(input: InputStream, limit: Int = MAX_IMPORT_BYTES): ByteArray {
        val buffer = ByteArrayOutputStream()
        val chunk = ByteArray(16 * 1024)
        var total = 0
        while (true) {
            val read = input.read(chunk)
            if (read < 0) break
            total += read
            if (total > limit) throw InvalidBackupFileException()
            buffer.write(chunk, 0, read)
        }
        return buffer.toByteArray()
    }

    fun writeEncrypted(entries: List<PasswordEntry>, password: CharArray, out: OutputStream) {
        val payload = toJson(entries).toByteArray(Charsets.UTF_8)
        val salt = BackupCrypto.randomSalt()
        val iv = BackupCrypto.randomIv()
        val key = BackupCrypto.deriveKey(password, salt, ARGON2_MEMORY_KB, ARGON2_ITERATIONS, ARGON2_PARALLELISM)
        try {
            val header = DataOutputStream(out)
            header.write(MAGIC)
            header.writeInt(ARGON2_MEMORY_KB)
            header.writeInt(ARGON2_ITERATIONS)
            header.writeInt(ARGON2_PARALLELISM)
            header.writeShort(salt.size)
            header.write(salt)
            header.writeShort(iv.size)
            header.write(iv)
            header.flush()
            BackupCrypto.encryptStream(ByteArrayInputStream(payload), out, key, iv)
            out.flush()
        } finally {
            key.fill(0)
            payload.fill(0)
        }
    }

    fun readEncrypted(bytes: ByteArray, password: CharArray): List<PasswordEntry> {
        val input = DataInputStream(ByteArrayInputStream(bytes))
        try {
            val magic = ByteArray(MAGIC.size)
            input.readFully(magic)
            if (!magic.contentEquals(MAGIC)) throw InvalidBackupFileException()
            val memoryKB = input.readInt()
            val iterations = input.readInt()
            val parallelism = input.readInt()
            if (iterations !in 1..MAX_ITERATIONS || parallelism !in 1..MAX_PARALLELISM) throw InvalidBackupFileException()
            if (memoryKB > MAX_MEMORY_KB || memoryKB < 8 * parallelism) throw InvalidBackupFileException()
            val saltLength = input.readUnsignedShort()
            if (saltLength < 8 || saltLength > 64) throw InvalidBackupFileException()
            val salt = ByteArray(saltLength)
            input.readFully(salt)
            val ivLength = input.readUnsignedShort()
            if (ivLength != GCM_IV_SIZE) throw InvalidBackupFileException()
            val iv = ByteArray(ivLength)
            input.readFully(iv)

            val key = try {
                BackupCrypto.deriveKey(password, salt, memoryKB, iterations, parallelism)
            } catch (_: RuntimeException) {
                throw InvalidBackupFileException()
            }
            val plain = ByteArrayOutputStream()
            try {
                BackupCrypto.decryptStream(input, plain, key, iv)
            } catch (_: GeneralSecurityException) {
                throw WrongBackupPasswordException()
            } finally {
                key.fill(0)
            }
            return parseJson(String(plain.toByteArray(), Charsets.UTF_8))
        } catch (_: EOFException) {
            throw InvalidBackupFileException()
        }
    }

    private fun toJson(entries: List<PasswordEntry>): String {
        val array = JSONArray()
        entries.forEach { entry ->
            val item = JSONObject()
            item.put("title", entry.title)
            item.put("url", entry.url)
            item.put("username", entry.username)
            item.put("password", entry.password)
            item.put("notes", entry.notes)
            item.put("createdAt", entry.createdAt)
            item.put("updatedAt", entry.updatedAt)
            array.put(item)
        }
        val root = JSONObject()
        root.put("app", "SamvexBrowser")
        root.put("type", "passwords")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("entries", array)
        return root.toString()
    }

    private fun parseJson(text: String): List<PasswordEntry> {
        val root = try {
            JSONObject(text)
        } catch (_: JSONException) {
            throw InvalidBackupFileException()
        }
        if (root.optString("type") != "passwords") throw InvalidBackupFileException()
        val array = root.optJSONArray("entries") ?: throw InvalidBackupFileException()
        val now = System.currentTimeMillis()
        val result = ArrayList<PasswordEntry>(array.length())
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val created = item.optLong("createdAt", now)
            val entry = PasswordEntry(
                title = item.optString("title"),
                url = item.optString("url"),
                username = item.optString("username"),
                password = item.optString("password"),
                notes = item.optString("notes"),
                createdAt = created,
                updatedAt = item.optLong("updatedAt", created)
            )
            if (entry.password.isNotEmpty() || entry.username.isNotEmpty()) result.add(entry)
        }
        return result
    }

    fun toCsv(entries: List<PasswordEntry>): String {
        val out = StringBuilder("name,url,username,password,note\r\n")
        entries.forEach { entry ->
            out.append(csvField(entry.title.ifBlank { entry.host })).append(',')
            out.append(csvField(entry.url)).append(',')
            out.append(csvField(entry.username)).append(',')
            out.append(csvField(entry.password)).append(',')
            out.append(csvField(entry.notes)).append("\r\n")
        }
        return out.toString()
    }

    private fun csvField(value: String): String {
        val needsQuotes = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuotes) "\"" + value.replace("\"", "\"\"") + "\"" else value
    }

    fun parseCsv(raw: String): List<PasswordEntry> {
        val rows = readCsvRows(raw.removePrefix("\uFEFF"))
        if (rows.isEmpty()) return emptyList()
        val header = rows[0].map { it.trim().lowercase() }
        val passwordColumn = columnOf(header, "password", "login_password", "pass")
        if (passwordColumn < 0) throw UnsupportedPasswordFileException()
        val titleColumn = columnOf(header, "name", "title", "login_name", "account")
        val urlColumn = columnOf(header, "url", "login_uri", "website", "web site", "origin", "hostname")
        val usernameColumn = columnOf(header, "username", "login_username", "user", "login", "email")
        val notesColumn = columnOf(header, "note", "notes", "extra", "comments")
        val typeColumn = columnOf(header, "type")
        val createdColumn = columnOf(header, "timecreated")
        val now = System.currentTimeMillis()

        val result = ArrayList<PasswordEntry>(rows.size)
        for (index in 1 until rows.size) {
            val row = rows[index]
            if (typeColumn >= 0 && cell(row, typeColumn).trim().lowercase().let { it.isNotEmpty() && it != "login" }) continue
            val url = cell(row, urlColumn).trim()
            if (url == "http://sn") continue
            val username = cell(row, usernameColumn).trim()
            val password = cell(row, passwordColumn)
            if (password.isEmpty() && username.isEmpty()) continue
            val created = cell(row, createdColumn).trim().toLongOrNull() ?: now
            val entry = PasswordEntry(
                title = cell(row, titleColumn).trim(),
                url = url,
                username = username,
                password = password,
                notes = cell(row, notesColumn).trim(),
                createdAt = created,
                updatedAt = created
            )
            result.add(entry.copy(title = entry.title.ifBlank { entry.host }))
        }
        return result
    }

    private fun columnOf(header: List<String>, vararg names: String): Int {
        for (name in names) {
            val index = header.indexOf(name)
            if (index >= 0) return index
        }
        return -1
    }

    private fun cell(row: List<String>, column: Int): String =
        if (column < 0 || column >= row.size) "" else row[column]

    private fun readCsvRows(text: String): List<List<String>> {
        val rows = ArrayList<List<String>>()
        var row = ArrayList<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < text.length && text[i + 1] == '"') {
                        field.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                } else {
                    field.append(c)
                }
            } else if (c == '"' && field.isEmpty()) {
                inQuotes = true
            } else if (c == ',') {
                row.add(field.toString())
                field.setLength(0)
            } else if (c == '\n') {
                row.add(field.toString())
                field.setLength(0)
                rows.add(row)
                row = ArrayList()
            } else if (c != '\r') {
                field.append(c)
            }
            i++
        }
        if (field.isNotEmpty() || row.isNotEmpty()) {
            row.add(field.toString())
            rows.add(row)
        }
        return rows.filter { candidate -> candidate.any { it.isNotEmpty() } }
    }
}
