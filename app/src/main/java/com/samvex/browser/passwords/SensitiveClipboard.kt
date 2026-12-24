package com.samvex.browser.passwords

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PersistableBundle
import android.widget.Toast
import com.samvex.browser.util.ignoreErrors

object SensitiveClipboard {
    private const val EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE"
    private const val CLEAR_AFTER_MS = 30_000L

    private val handler = Handler(Looper.getMainLooper())
    private var pendingClear: Runnable? = null

    fun copy(context: Context, label: String, value: String, confirmation: String) {
        val manager = context.applicationContext.getSystemService(ClipboardManager::class.java) ?: return
        val clip = ClipData.newPlainText(label, value)
        clip.description.extras = PersistableBundle().apply { putBoolean(EXTRA_IS_SENSITIVE, true) }
        manager.setPrimaryClip(clip)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            Toast.makeText(context, confirmation, Toast.LENGTH_SHORT).show()
        }
        scheduleClear(manager)
    }

    private fun scheduleClear(manager: ClipboardManager) {
        pendingClear?.let { handler.removeCallbacks(it) }
        val task = Runnable {
            ignoreErrors {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    manager.clearPrimaryClip()
                } else {
                    manager.setPrimaryClip(ClipData.newPlainText("", ""))
                }
            }
            pendingClear = null
        }
        pendingClear = task
        handler.postDelayed(task, CLEAR_AFTER_MS)
    }
}
