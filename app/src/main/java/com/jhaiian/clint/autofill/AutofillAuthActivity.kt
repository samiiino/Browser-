package com.jhaiian.clint.autofill

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.service.autofill.Dataset
import android.service.autofill.FillResponse
import android.view.WindowManager
import android.view.autofill.AutofillId
import android.view.autofill.AutofillManager
import android.view.autofill.AutofillValue
import android.widget.RemoteViews
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.jhaiian.clint.R
import com.jhaiian.clint.backup.AuthGateResult
import com.jhaiian.clint.backup.BackupAuthGate
import com.jhaiian.clint.passwords.PasswordManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Asks for the device lock, then hands the matching logins to the autofill framework. */
class AutofillAuthActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        val host = intent.getStringExtra(EXTRA_HOST).orEmpty()
        val usernameId = intent.getParcelableExtra<AutofillId>(EXTRA_USERNAME_ID)
        val passwordId = intent.getParcelableExtra<AutofillId>(EXTRA_PASSWORD_ID)
        val entryIds = intent.getLongArrayExtra(EXTRA_ENTRY_IDS)?.toSet().orEmpty()
        if (host.isEmpty() || passwordId == null || entryIds.isEmpty()) {
            cancel()
            return
        }
        lifecycleScope.launch {
            val auth = BackupAuthGate.authenticate(
                this@AutofillAuthActivity,
                getString(R.string.passwords_autofill_auth_title),
                getString(R.string.passwords_autofill_auth_subtitle)
            )
            if (auth != AuthGateResult.Success && auth != AuthGateResult.NotAvailable) {
                cancel()
                return@launch
            }
            val entries = withContext(Dispatchers.IO) {
                runCatching {
                    PasswordManager.getAll(applicationContext).filter { it.id in entryIds && hostMatches(it, host) }
                }.getOrDefault(emptyList())
            }
            if (entries.isEmpty()) {
                cancel()
                return@launch
            }
            val response = FillResponse.Builder()
            entries.forEach { entry ->
                val label = entry.username.ifBlank { entry.displayTitle }
                val presentation = RemoteViews(packageName, R.layout.autofill_suggestion).apply {
                    setTextViewText(R.id.autofill_text, label)
                }
                @Suppress("DEPRECATION")
                val dataset = Dataset.Builder(presentation)
                if (usernameId != null && entry.username.isNotEmpty()) {
                    dataset.setValue(usernameId, AutofillValue.forText(entry.username))
                }
                dataset.setValue(passwordId, AutofillValue.forText(entry.password))
                response.addDataset(dataset.build())
            }
            setResult(Activity.RESULT_OK, Intent().putExtra(AutofillManager.EXTRA_AUTHENTICATION_RESULT, response.build()))
            finish()
        }
    }

    private fun cancel() {
        setResult(Activity.RESULT_CANCELED)
        finish()
    }

    companion object {
        const val EXTRA_HOST = "host"
        const val EXTRA_USERNAME_ID = "username_id"
        const val EXTRA_PASSWORD_ID = "password_id"
        const val EXTRA_ENTRY_IDS = "entry_ids"
    }
}
