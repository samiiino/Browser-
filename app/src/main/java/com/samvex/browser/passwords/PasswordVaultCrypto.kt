package com.samvex.browser.passwords

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Field-level encryption for the vault.
 *
 * A random AES-256 data key encrypts every field in-process, which is fast even on low-end phones.
 * That data key is itself wrapped by a non-exportable Android Keystore key, so the database and the
 * stored key are useless without this device. The Keystore is touched once per process, not once per
 * field. Values written by older versions (encrypted directly by the Keystore key) are still readable.
 */
internal object PasswordVaultCrypto {
    private const val KEYSTORE = "AndroidKeyStore"
    private const val ALIAS = "samvex_password_vault_key"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_SIZE = 12
    private const val TAG_BITS = 128
    private const val PREFS = "samvex_vault_keys"
    private const val PREF_WRAPPED_DEK = "wrapped_dek"
    const val V2_PREFIX = "2:"

    private val random = SecureRandom()

    @Volatile private var appContext: Context? = null
    @Volatile private var keystoreKey: SecretKey? = null
    @Volatile private var dataKey: SecretKey? = null

    fun init(context: Context) {
        if (appContext == null) appContext = context.applicationContext
    }

    fun isLegacy(sealed: String): Boolean = sealed.isNotEmpty() && !sealed.startsWith(V2_PREFIX)

    private fun keystoreKey(): SecretKey {
        keystoreKey?.let { return it }
        synchronized(this) {
            keystoreKey?.let { return it }
            val store = KeyStore.getInstance(KEYSTORE).apply { load(null) }
            val key = (store.getKey(ALIAS, null) as? SecretKey) ?: createKeystoreKey()
            keystoreKey = key
            return key
        }
    }

    private fun createKeystoreKey(): SecretKey {
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    private fun dataKey(): SecretKey {
        dataKey?.let { return it }
        synchronized(this) {
            dataKey?.let { return it }
            val prefs = checkNotNull(appContext) { "PasswordVaultCrypto not initialised" }
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val wrapped = prefs.getString(PREF_WRAPPED_DEK, null)
            val key = if (wrapped != null) {
                SecretKeySpec(keystoreDecrypt(Base64.decode(wrapped, Base64.NO_WRAP)), "AES")
            } else {
                val raw = ByteArray(32).also { random.nextBytes(it) }
                val stored = Base64.encodeToString(keystoreEncrypt(raw), Base64.NO_WRAP)
                prefs.edit().putString(PREF_WRAPPED_DEK, stored).commit()
                SecretKeySpec(raw, "AES")
            }
            dataKey = key
            return key
        }
    }

    private fun keystoreEncrypt(plain: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, keystoreKey())
        return cipher.iv + cipher.doFinal(plain)
    }

    private fun keystoreDecrypt(raw: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, keystoreKey(), GCMParameterSpec(TAG_BITS, raw, 0, IV_SIZE))
        return cipher.doFinal(raw, IV_SIZE, raw.size - IV_SIZE)
    }

    fun encrypt(plain: String): String {
        if (plain.isEmpty()) return ""
        val iv = ByteArray(IV_SIZE).also { random.nextBytes(it) }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, dataKey(), GCMParameterSpec(TAG_BITS, iv))
        val encrypted = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        return V2_PREFIX + Base64.encodeToString(iv + encrypted, Base64.NO_WRAP)
    }

    fun decrypt(encoded: String): String {
        if (encoded.isEmpty()) return ""
        if (!encoded.startsWith(V2_PREFIX)) return String(keystoreDecrypt(Base64.decode(encoded, Base64.NO_WRAP)), Charsets.UTF_8)
        val raw = Base64.decode(encoded.substring(V2_PREFIX.length), Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, dataKey(), GCMParameterSpec(TAG_BITS, raw, 0, IV_SIZE))
        return String(cipher.doFinal(raw, IV_SIZE, raw.size - IV_SIZE), Charsets.UTF_8)
    }
}
