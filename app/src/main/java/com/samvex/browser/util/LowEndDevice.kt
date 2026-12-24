package com.samvex.browser.util

import android.app.ActivityManager
import android.content.Context

/** Detects phones with little RAM so heavy visual work can be scaled back automatically. */
object LowEndDevice {
    private const val THREE_GIB = 3L * 1024 * 1024 * 1024

    @Volatile
    private var cached: Boolean? = null

    fun isLowEnd(context: Context): Boolean {
        cached?.let { return it }
        val manager = context.applicationContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val result = if (manager == null) false else {
            val info = ActivityManager.MemoryInfo().also { manager.getMemoryInfo(it) }
            manager.isLowRamDevice || manager.memoryClass <= 128 || info.totalMem <= THREE_GIB
        }
        cached = result
        return result
    }
}
