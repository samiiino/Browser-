package com.samvex.browser.downloads

import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** What the live download toast should show right now. */
sealed interface DownloadToastState {
    data class Active(val count: Int, val name: String?) : DownloadToastState
    data class Complete(val name: String, val remaining: Int) : DownloadToastState
    data class Failed(val name: String, val remaining: Int) : DownloadToastState
}

/**
 * Live toast for downloads the user just started. It follows the download list: it says how many
 * files are downloading, briefly reports each finished (or failed) one, then goes away when
 * nothing is left.
 */
object SamvexDownloadToast {
    private const val RESULT_MS = 2800L
    private const val GRACE_MS = 4000L
    private const val AUTO_HIDE_MS = 6000L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow<DownloadToastState?>(null)
    val state: StateFlow<DownloadToastState?> = _state.asStateFlow()

    private var tracker: Job? = null
    private var resultJob: Job? = null
    private var graceJob: Job? = null
    private var lastList: List<DownloadItem> = emptyList()
    private val seen = HashMap<Int, DownloadStatus>()
    private var result: DownloadToastState? = null
    private var resultUntil = 0L
    private var graceUntil = 0L
    private var graceName: String? = null
    private var suppressed: DownloadToastState? = null
    private var lastActive: DownloadToastState.Active? = null
    private var autoHideJob: Job? = null

    /** Hide the toast now. It comes back when something changes (a download finishes, or the count changes). */
    fun dismiss() {
        suppressed = _state.value ?: suppressed
        autoHideJob?.cancel()
        _state.value = null
    }

    /** Call when the user starts a download. [filename] may be null for batches. */
    fun start(filename: String?) {
        graceUntil = SystemClock.elapsedRealtime() + GRACE_MS
        graceName = filename
        if (tracker?.isActive != true) {
            seen.clear()
            result = null
            SamvexDownloadManager.downloadsFlow.value.forEach { seen[it.id] = it.status }
            lastList = SamvexDownloadManager.downloadsFlow.value
            tracker = scope.launch {
                SamvexDownloadManager.downloadsFlow.collect { onList(it) }
            }
        }
        publish()
    }

    private fun onList(list: List<DownloadItem>) {
        for (item in list) {
            val previous = seen[item.id]
            val wasActive = previous == null || previous in DownloadStatus.RUNNING_OR_QUEUED
            if (previous != item.status && wasActive) {
                when (item.status) {
                    DownloadStatus.COMPLETE -> setResult(DownloadToastState.Complete(item.filename, 0))
                    DownloadStatus.FAILED -> setResult(DownloadToastState.Failed(item.filename, 0))
                    else -> Unit
                }
            }
            seen[item.id] = item.status
        }
        lastList = list
        publish()
    }

    private fun setResult(r: DownloadToastState) {
        result = r
        suppressed = null
        graceUntil = 0L
        graceJob?.cancel()
        resultUntil = SystemClock.elapsedRealtime() + RESULT_MS
        resultJob?.cancel()
        resultJob = scope.launch {
            delay(RESULT_MS + 100)
            publish()
        }
    }

    private fun publish() {
        val now = SystemClock.elapsedRealtime()
        val activeItems = lastList.filter { it.status in DownloadStatus.RUNNING_OR_QUEUED }
        val active = activeItems.size
        val r = result
        val next: DownloadToastState? = when {
            r is DownloadToastState.Complete && now < resultUntil -> r.copy(remaining = active)
            r is DownloadToastState.Failed && now < resultUntil -> r.copy(remaining = active)
            active > 0 -> DownloadToastState.Active(active, activeItems.singleOrNull()?.filename)
            now < graceUntil -> DownloadToastState.Active(1, graceName)
            else -> null
        }
        if (next is DownloadToastState.Active && next != lastActive) {
            lastActive = next
            autoHideJob?.cancel()
            autoHideJob = scope.launch {
                delay(AUTO_HIDE_MS)
                dismiss()
            }
        }
        _state.value = if (next != null && next == suppressed) null else next
        if (next == null) {
            tracker?.cancel()
            tracker = null
            resultJob?.cancel()
            graceJob?.cancel()
            seen.clear()
            result = null
            suppressed = null
            lastActive = null
            autoHideJob?.cancel()
        } else if (next is DownloadToastState.Active && active == 0) {
            graceJob?.cancel()
            graceJob = scope.launch {
                delay((graceUntil - now).coerceAtLeast(0L) + 100)
                publish()
            }
        }
    }
}
