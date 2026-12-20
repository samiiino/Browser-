package com.jhaiian.clint.passwords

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
