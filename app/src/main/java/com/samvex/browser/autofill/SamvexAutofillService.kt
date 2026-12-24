package com.samvex.browser.autofill

import android.app.PendingIntent
import android.app.assist.AssistStructure
import android.content.Intent
import android.os.Build
import android.os.CancellationSignal
import android.service.autofill.AutofillService
import android.service.autofill.FillCallback
import android.service.autofill.FillRequest
import android.service.autofill.FillResponse
import android.service.autofill.SaveCallback
import android.service.autofill.SaveRequest
import android.text.InputType
import android.view.View
import android.view.autofill.AutofillId
import android.widget.RemoteViews
import com.samvex.browser.R
import com.samvex.browser.passwords.PasswordEntry
import com.samvex.browser.passwords.PasswordManager

internal class ParsedForm(
    val host: String,
    val usernameId: AutofillId?,
    val passwordId: AutofillId
)

internal fun hostMatches(entry: PasswordEntry, pageHost: String): Boolean {
    val saved = entry.host.lowercase()
    return saved.isNotEmpty() && (pageHost == saved || pageHost.endsWith(".$saved"))
}

/**
 * Lets Android's autofill framework fill the logins saved in Samvex's password manager.
 * Only web forms shown inside Samvex itself are served, and every fill needs the device lock.
 */
class SamvexAutofillService : AutofillService() {

    override fun onFillRequest(request: FillRequest, cancellationSignal: CancellationSignal, callback: FillCallback) {
        val structure = request.fillContexts.lastOrNull()?.structure
        val form = structure?.let { parse(it) }
        if (form == null) {
            callback.onSuccess(null)
            return
        }
        val matches = runCatching {
            PasswordManager.getAll(applicationContext).filter { hostMatches(it, form.host) }
        }.getOrDefault(emptyList())
        if (matches.isEmpty()) {
            callback.onSuccess(null)
            return
        }
        if (!com.samvex.browser.passwords.PasswordsAuthSetting.isRequired(this)) {
            callback.onSuccess(buildDatasetResponse(this, matches, form.usernameId, form.passwordId))
            return
        }
        val authIntent = Intent(this, AutofillAuthActivity::class.java).apply {
            putExtra(AutofillAuthActivity.EXTRA_HOST, form.host)
            putExtra(AutofillAuthActivity.EXTRA_USERNAME_ID, form.usernameId)
            putExtra(AutofillAuthActivity.EXTRA_PASSWORD_ID, form.passwordId)
            putExtra(AutofillAuthActivity.EXTRA_ENTRY_IDS, matches.map { it.id }.toLongArray())
        }
        val sender = PendingIntent.getActivity(
            this,
            (System.nanoTime() and 0x7fffffff).toInt(),
            authIntent,
            PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_MUTABLE
        ).intentSender
        val presentation = RemoteViews(packageName, R.layout.autofill_suggestion).apply {
            setTextViewText(R.id.autofill_text, getString(R.string.autofill_service_unlock, form.host))
        }
        val ids = listOfNotNull(form.usernameId, form.passwordId).toTypedArray()
        callback.onSuccess(FillResponse.Builder().setAuthentication(ids, sender, presentation).build())
    }

    override fun onSaveRequest(request: SaveRequest, callback: SaveCallback) {
        callback.onSuccess()
    }

    private fun parse(structure: AssistStructure): ParsedForm? {
        // Only serve forms from this app's own web views; the web domain reported by other apps can't be trusted.
        if (structure.activityComponent?.packageName != packageName) return null
        var domain = ""
        var scheme = ""
        val fields = ArrayList<AssistStructure.ViewNode>()
        var passwordIndex = -1

        fun visit(node: AssistStructure.ViewNode) {
            if (domain.isEmpty()) node.webDomain?.takeIf { it.isNotBlank() }?.let {
                domain = it
                if (Build.VERSION.SDK_INT >= 28) scheme = node.webScheme.orEmpty()
            }
            if (node.autofillId != null && node.autofillType == View.AUTOFILL_TYPE_TEXT && isInput(node)) {
                fields.add(node)
                if (passwordIndex < 0 && isPassword(node)) passwordIndex = fields.size - 1
            }
            for (i in 0 until node.childCount) visit(node.getChildAt(i))
        }
        for (i in 0 until structure.windowNodeCount) visit(structure.getWindowNodeAt(i).rootViewNode)

        if (passwordIndex < 0 || domain.isEmpty()) return null
        if (scheme.isNotEmpty() && !scheme.equals("https", ignoreCase = true)) return null
        val passwordId = fields[passwordIndex].autofillId ?: return null
        val username = (passwordIndex - 1 downTo 0).map { fields[it] }.firstOrNull { !isPassword(it) }
        return ParsedForm(domain.lowercase().removePrefix("www."), username?.autofillId, passwordId)
    }

    private fun isInput(node: AssistStructure.ViewNode): Boolean {
        val tag = node.htmlInfo?.tag
        return tag.equals("input", ignoreCase = true) || node.className?.contains("EditText") == true
    }

    private fun isPassword(node: AssistStructure.ViewNode): Boolean {
        if (node.autofillHints?.contains(View.AUTOFILL_HINT_PASSWORD) == true) return true
        val variation = node.inputType and InputType.TYPE_MASK_VARIATION
        if (node.inputType and InputType.TYPE_MASK_CLASS == InputType.TYPE_CLASS_TEXT &&
            (variation == InputType.TYPE_TEXT_VARIATION_PASSWORD || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)
        ) return true
        return node.htmlInfo?.attributes?.any { it.first.equals("type", true) && it.second.equals("password", true) } == true
    }
}

internal fun buildDatasetResponse(
    context: android.content.Context,
    entries: List<PasswordEntry>,
    usernameId: AutofillId?,
    passwordId: AutofillId
): FillResponse {
    val response = FillResponse.Builder()
    entries.forEach { entry ->
        val presentation = RemoteViews(context.packageName, R.layout.autofill_suggestion).apply {
            setTextViewText(R.id.autofill_text, entry.username.ifBlank { entry.displayTitle })
        }
        @Suppress("DEPRECATION")
        val dataset = android.service.autofill.Dataset.Builder(presentation)
        if (usernameId != null && entry.username.isNotEmpty()) {
            dataset.setValue(usernameId, android.view.autofill.AutofillValue.forText(entry.username))
        }
        dataset.setValue(passwordId, android.view.autofill.AutofillValue.forText(entry.password))
        response.addDataset(dataset.build())
    }
    return response.build()
}
