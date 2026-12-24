package com.samvex.browser.passwords

import android.content.Context
import androidx.preference.PreferenceManager

/** Whether opening the vault and autofilling a login needs the phone's biometric or PIN. On by default. */
object PasswordsAuthSetting {
    const val PREF_REQUIRE_AUTH = "passwords_require_auth"

    fun isRequired(context: Context): Boolean =
        PreferenceManager.getDefaultSharedPreferences(context.applicationContext).getBoolean(PREF_REQUIRE_AUTH, true)

    fun setRequired(context: Context, required: Boolean) {
        PreferenceManager.getDefaultSharedPreferences(context.applicationContext)
            .edit().putBoolean(PREF_REQUIRE_AUTH, required).apply()
    }
}

/** Whether Samvex offers to save logins after sign-in. */
object PasswordsSavePolicy {
    const val PREF_SAVE_ASK = "passwords_save_ask"

    fun asks(context: Context): Boolean =
        PreferenceManager.getDefaultSharedPreferences(context.applicationContext).getBoolean(PREF_SAVE_ASK, true)

    fun setAsks(context: Context, ask: Boolean) {
        PreferenceManager.getDefaultSharedPreferences(context.applicationContext)
            .edit().putBoolean(PREF_SAVE_ASK, ask).apply()
    }
}
