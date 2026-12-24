package com.ff.headshot

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

class ShizukuHelper(
    private val scope: CoroutineScope,
    private val onTouchDown: (Float, Float) -> Unit
) {
    private var job: Job? = null
    private var touchDevice: String? = null
    private var curX = 0f
    private var curY = 0f

    val isAlive: Boolean
        get() = runCatching { Shizuku.pingBinder() }.getOrDefault(false)

    fun start() {
        if (!isAlive) return
        job?.cancel()
        job = scope.launch(Dispatchers.IO) {
            touchDevice = findTouchDevice()
            if (touchDevice != null) listenEvents()
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }

    private fun findTouchDevice(): String? {
        val proc = runCatching {
            Shizuku.newProcess(arrayOf("sh", "-c", "getevent -lp"), null, null)
        }.getOrNull() ?: return null

        val reader = BufferedReader(InputStreamReader(proc.inputStream))
        var curDev: String? = null
        var curHasTouch = false
        var result: String? = null

        reader.forEachLine { line ->
            when {
                line.startsWith("add device") -> {
                    if (curHasTouch && curDev != null && result == null) result = curDev
                    curDev = line.substringAfter(":").trim()
                    curHasTouch = false
                }
                line.contains("BTN_TOUCH") -> curHasTouch = true
            }
        }
        if (result == null && curHasTouch) result = curDev
        proc.destroy()
        return result
    }

    private fun listenEvents() {
        val dev = touchDevice ?: return
        val proc = runCatching {
            Shizuku.newProcess(arrayOf("sh", "-c", "getevent -lt $dev"), null, null)
        }.getOrNull() ?: return

        val reader = BufferedReader(InputStreamReader(proc.inputStream))
        while (scope.isActive) {
            val line = reader.readLine() ?: break
            parseLine(line)
        }
        proc.destroy()
    }

    private fun parseLine(line: String) {
        when {
            line.contains("ABS_MT_POSITION_X") -> curX = hexTail(line)
            line.contains("ABS_MT_POSITION_Y") -> curY = hexTail(line)
            line.contains("BTN_TOUCH") && line.contains("DOWN") -> onTouchDown(curX, curY)
        }
    }

    private fun hexTail(line: String): Float {
        val raw = line.substringAfterLast(" ").trim()
            .removePrefix("0x").removePrefix("0000")
        return runCatching { raw.toLong(16).toFloat() }.getOrDefault(0f)
    }
}
