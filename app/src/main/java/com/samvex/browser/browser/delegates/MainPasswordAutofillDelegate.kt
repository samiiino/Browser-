package com.samvex.browser.browser.delegates

import android.net.Uri
import android.webkit.WebView
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.samvex.browser.R
import com.samvex.browser.backup.AuthGateResult
import com.samvex.browser.backup.BackupAuthGate
import com.samvex.browser.browser.MainActivity
import com.samvex.browser.browser.webview.SamvexAutofill
import com.samvex.browser.passwords.PasswordEntry
import com.samvex.browser.passwords.PasswordManager
import com.samvex.browser.ui.showSamvexSnackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

private const val PASSWORD_FIELD_PROBE =
    "(function(){var f=document.querySelectorAll('input[type=password]');for(var i=0;i<f.length;i++){if(f[i].offsetParent!==null)return true;}return false;})()"

private const val FILL_SCRIPT = """
(function(u,p){
  function set(el,v){
    var d=Object.getOwnPropertyDescriptor(HTMLInputElement.prototype,'value');
    d.set.call(el,v);
    el.dispatchEvent(new Event('input',{bubbles:true}));
    el.dispatchEvent(new Event('change',{bubbles:true}));
  }
  var all=Array.prototype.slice.call(document.querySelectorAll('input')).filter(function(e){return e.offsetParent!==null;});
  var pw=all.filter(function(e){return (e.type||'').toLowerCase()==='password';});
  if(!pw.length)return false;
  var field=pw[0],user=null,idx=all.indexOf(field);
  for(var i=idx-1;i>=0;i--){
    var t=(all[i].type||'text').toLowerCase();
    if(t==='text'||t==='email'||t==='tel'||t===''){user=all[i];break;}
  }
  if(user&&u)set(user,u);
  set(field,p);
  return true;
})
"""

private fun pageHostOf(url: String?): String =
    runCatching { Uri.parse(url).host }.getOrNull().orEmpty().lowercase().removePrefix("www.")

private fun entryMatchesHost(entry: PasswordEntry, pageHost: String): Boolean {
    val saved = entry.host.lowercase()
    return saved.isNotEmpty() && (pageHost == saved || pageHost.endsWith(".$saved"))
}

internal fun MainActivity.offerPasswordAutofill(webView: WebView, url: String, attempt: Int = 0) {
    val tab = tabManager.activeTab ?: return
    if (tab.isIncognito || !url.startsWith("https://", ignoreCase = true)) return
    if (!prefs.getBoolean(SamvexAutofill.PREF_AUTOFILL_ENABLED, SamvexAutofill.DEFAULT_AUTOFILL_ENABLED)) return
    val activeService = runCatching {
        android.provider.Settings.Secure.getString(contentResolver, "autofill_service")
    }.getOrNull()
    if (activeService?.startsWith("$packageName/") == true) return
    val pageHost = pageHostOf(url)
    if (pageHost.isEmpty()) return
    webView.evaluateJavascript(PASSWORD_FIELD_PROBE) { result ->
        if (result != "true") {
            if (attempt < 2) webView.postDelayed({
                if (tabManager.activeTab?.webView === webView && webView.url == url) offerPasswordAutofill(webView, url, attempt + 1)
            }, 1200L)
            return@evaluateJavascript
        }
        lifecycleScope.launch {
            val matches = withContext(Dispatchers.IO) {
                runCatching { PasswordManager.getAll(applicationContext).filter { entryMatchesHost(it, pageHost) } }
                    .getOrDefault(emptyList())
            }
            if (matches.isEmpty() || tabManager.activeTab?.webView !== webView) return@launch
            showSamvexSnackbar(
                message = getString(R.string.passwords_autofill_prompt, pageHost),
                actionLabel = getString(R.string.passwords_autofill_action),
                timeoutMs = 10_000L
            ) { chooseAndFill(webView, pageHost, matches) }
        }
    }
}

private fun MainActivity.chooseAndFill(webView: WebView, pageHost: String, matches: List<PasswordEntry>) {
    if (matches.size == 1) {
        authenticateAndFill(webView, pageHost, matches.first())
        return
    }
    val labels = matches.map { it.username.ifBlank { it.displayTitle } }.toTypedArray()
    AlertDialog.Builder(this)
        .setTitle(R.string.passwords_autofill_pick)
        .setItems(labels) { _, which -> authenticateAndFill(webView, pageHost, matches[which]) }
        .setNegativeButton(android.R.string.cancel, null)
        .show()
}

private fun MainActivity.authenticateAndFill(webView: WebView, pageHost: String, entry: PasswordEntry) {
    lifecycleScope.launch {
        if (com.samvex.browser.passwords.PasswordsAuthSetting.isRequired(this@authenticateAndFill)) {
            val result = BackupAuthGate.authenticate(
                this@authenticateAndFill,
                getString(R.string.passwords_autofill_auth_title),
                getString(R.string.passwords_autofill_auth_subtitle)
            )
            if (result != AuthGateResult.Success && result != AuthGateResult.NotAvailable) return@launch
        }
        // The page may have navigated while the prompt was open; never fill a different site.
        if (tabManager.activeTab?.webView !== webView || pageHostOf(webView.url) != pageHost) return@launch
        val script = "$FILL_SCRIPT(${JSONObject.quote(entry.username)},${JSONObject.quote(entry.password)})"
        webView.evaluateJavascript(script, null)
    }
}
