package com.samvex.browser.browser.delegates

import android.net.Uri
import android.webkit.JavascriptInterface
import android.webkit.WebView
import androidx.lifecycle.lifecycleScope
import com.samvex.browser.R
import com.samvex.browser.browser.MainActivity
import com.samvex.browser.browser.webview.SamvexAutofill
import com.samvex.browser.passwords.PasswordEntry
import com.samvex.browser.passwords.PasswordManager
import com.samvex.browser.ui.showSamvexSnackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val CAPTURE_SCRIPT = """
(function(){
  if(window.__samvexPwCapture)return;
  window.__samvexPwCapture=true;
  var lastKey='',lastAt=0;
  var SUBMITLIKE=/sign|log ?in|register|create|continue|next|submit|save|update|change|join|confirm|verify/i;
  function shown(e){return !!(e.offsetParent||(e.getClientRects&&e.getClientRects().length));}
  function collect(root){
    root=root||document;
    var pws=Array.prototype.slice.call(root.querySelectorAll('input[type=password]')).filter(function(e){return e.value&&shown(e);});
    if(!pws.length)return;
    var pw=pws[pws.length-1];
    var inputs=Array.prototype.slice.call(root.querySelectorAll('input')).filter(shown);
    var user='';
    for(var i=inputs.indexOf(pw)-1;i>=0;i--){
      var t=(inputs[i].type||'text').toLowerCase();
      if((t==='text'||t==='email'||t==='tel'||t==='')&&inputs[i].value){user=inputs[i].value;break;}
    }
    var key=user+'\u0000'+pw.value,now=Date.now();
    if(key===lastKey&&now-lastAt<3000)return;
    lastKey=key;lastAt=now;
    try{window.SamvexPasswordBridge.onCredentials(user,pw.value);}catch(e){}
  }
  document.addEventListener('submit',function(e){collect(e.target);},true);
  document.addEventListener('keydown',function(e){
    if(e.key==='Enter'&&e.target&&e.target.type==='password')collect(e.target.form||document);
  },true);
  document.addEventListener('click',function(e){
    var b=e.target&&e.target.closest?e.target.closest('button,input[type=submit],input[type=button],[role=button]'):null;
    if(!b)return;
    var label=(b.innerText||b.value||b.getAttribute('aria-label')||'');
    if(b.type==='submit'||SUBMITLIKE.test(label))collect(b.form||document);
  },true);
})();
"""

internal fun MainActivity.injectPasswordCapture(webView: WebView, url: String) {
    if (tabManager.activeTab?.isIncognito != false) return
    if (!url.startsWith("https://", ignoreCase = true)) return
    if (!prefs.getBoolean(SamvexAutofill.PREF_AUTOFILL_ENABLED, SamvexAutofill.DEFAULT_AUTOFILL_ENABLED)) return
    webView.evaluateJavascript(CAPTURE_SCRIPT, null)
}

/**
 * Receives a sign-in or sign-up the page just submitted. The page supplies only the values; the site
 * the login is saved for always comes from the address the tab is actually showing.
 */
internal class PasswordCaptureBridge(private val activity: MainActivity, private val webView: WebView) {
    @JavascriptInterface
    fun onCredentials(username: String?, password: String?) {
        val user = username.orEmpty().take(512)
        val pass = password.orEmpty().take(1024)
        if (pass.isEmpty()) return
        activity.runOnUiThread { activity.handleCapturedCredentials(webView, user, pass) }
    }
}

private fun MainActivity.handleCapturedCredentials(webView: WebView, username: String, password: String) {
    val tab = tabManager.activeTab ?: return
    if (tab.isIncognito || tab.webView !== webView) return
    if (!com.samvex.browser.passwords.PasswordsSavePolicy.asks(this)) return
    val url = webView.url.orEmpty()
    if (!url.startsWith("https://", ignoreCase = true)) return
    val host = runCatching { Uri.parse(url).host }.getOrNull().orEmpty().lowercase().removePrefix("www.")
    if (host.isEmpty()) return
    lifecycleScope.launch {
        val existing = withContext(Dispatchers.IO) {
            runCatching { PasswordManager.getAll(applicationContext).filter { it.host.lowercase() == host } }.getOrDefault(emptyList())
        }
        val sameUser = existing.firstOrNull { it.username.equals(username, ignoreCase = true) }
        when {
            sameUser != null && sameUser.password == password -> Unit
            sameUser != null -> showSamvexSnackbar(
                message = getString(R.string.passwords_update_prompt, host),
                actionLabel = getString(R.string.passwords_update_action),
                timeoutMs = 12_000L
            ) { storeCredentials(sameUser.copy(password = password), isUpdate = true) }
            else -> showSamvexSnackbar(
                message = getString(R.string.passwords_save_prompt, host),
                actionLabel = getString(R.string.passwords_save_action),
                timeoutMs = 12_000L
            ) { storeCredentials(PasswordEntry(title = host, url = "https://$host", username = username, password = password), isUpdate = false) }
        }
    }
}

private fun MainActivity.storeCredentials(entry: PasswordEntry, isUpdate: Boolean) {
    lifecycleScope.launch {
        withContext(Dispatchers.IO) {
            runCatching {
                if (isUpdate) PasswordManager.update(applicationContext, entry) else PasswordManager.add(applicationContext, entry)
            }
        }
        showSamvexSnackbar(getString(if (isUpdate) R.string.passwords_updated else R.string.passwords_saved), timeoutMs = 3_000L)
    }
}
