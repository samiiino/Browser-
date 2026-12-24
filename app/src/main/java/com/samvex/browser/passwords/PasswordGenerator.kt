package com.samvex.browser.passwords

import androidx.annotation.StringRes
import com.samvex.browser.R
import java.security.SecureRandom
import kotlin.math.ln

enum class PasswordStrength(val level: Int, @StringRes val labelRes: Int) {
    EMPTY(0, R.string.passwords_strength_empty),
    VERY_WEAK(1, R.string.passwords_strength_very_weak),
    WEAK(2, R.string.passwords_strength_weak),
    FAIR(3, R.string.passwords_strength_fair),
    STRONG(4, R.string.passwords_strength_strong),
    VERY_STRONG(5, R.string.passwords_strength_very_strong)
}

data class GeneratorOptions(
    val length: Int = 20,
    val lowercase: Boolean = true,
    val uppercase: Boolean = true,
    val digits: Boolean = true,
    val symbols: Boolean = true
)

object PasswordGenerator {
    private const val LOWERCASE = "abcdefghijkmnopqrstuvwxyz"
    private const val UPPERCASE = "ABCDEFGHJKLMNPQRSTUVWXYZ"
    private const val DIGITS = "23456789"
    private const val SYMBOLS = "!@#%^&*()-_=+[]{}:,.?"

    private val COMMON = setOf(
        "password", "password1", "123456", "12345678", "123456789", "qwerty", "qwerty123",
        "111111", "abc123", "letmein", "iloveyou", "admin", "welcome", "monkey", "dragon"
    )

    private val random = SecureRandom()

    fun generate(options: GeneratorOptions): String {
        val pools = ArrayList<String>()
        if (options.lowercase) pools.add(LOWERCASE)
        if (options.uppercase) pools.add(UPPERCASE)
        if (options.digits) pools.add(DIGITS)
        if (options.symbols) pools.add(SYMBOLS)
        if (pools.isEmpty()) {
            pools.add(LOWERCASE)
            pools.add(DIGITS)
        }
        val length = options.length.coerceIn(maxOf(8, pools.size), 64)
        val all = pools.joinToString("")
        val chars = ArrayList<Char>(length)
        pools.forEach { chars.add(it[random.nextInt(it.length)]) }
        while (chars.size < length) chars.add(all[random.nextInt(all.length)])
        for (i in chars.indices.reversed()) {
            val j = random.nextInt(i + 1)
            val swap = chars[i]
            chars[i] = chars[j]
            chars[j] = swap
        }
        return chars.joinToString("")
    }

    fun strengthOf(password: String): PasswordStrength {
        if (password.isEmpty()) return PasswordStrength.EMPTY
        if (password.lowercase() in COMMON) return PasswordStrength.VERY_WEAK
        var pool = 0
        if (password.any { it in 'a'..'z' }) pool += 26
        if (password.any { it in 'A'..'Z' }) pool += 26
        if (password.any { it in '0'..'9' }) pool += 10
        if (password.any { !it.isLetterOrDigit() }) pool += 32
        if (pool == 0) pool = 26
        val unique = password.toSet().size
        val effectiveLength = minOf(password.length, unique * 2)
        val bits = effectiveLength * (ln(pool.toDouble()) / ln(2.0))
        return when {
            bits < 28 -> PasswordStrength.VERY_WEAK
            bits < 40 -> PasswordStrength.WEAK
            bits < 60 -> PasswordStrength.FAIR
            bits < 80 -> PasswordStrength.STRONG
            else -> PasswordStrength.VERY_STRONG
        }
    }
}
