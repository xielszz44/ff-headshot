package com.ff.headshot

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

class HeadshotService : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var engine: AimEngine
    private lateinit var shizuku: ShizukuHelper

    private var lastFire = 0L
    private val fireDebounce = 120L

    override fun onServiceConnected() {
        super.onServiceConnected()

        engine = AimEngine(this)
        engine.refreshCalibration()

        HeadshotState.onOffsetChanged = { off -> engine.offsetPx = off }

        val onTouch: (Float, Float) -> Unit = { x, y ->
            if (HeadshotState.active && inFireZone(x, y)) {
                val now = System.currentTimeMillis()
                if (now - lastFire >= fireDebounce) {
                    lastFire = now
                    engine.fireHeadshot()
                }
            }
        }

        shizuku = ShizukuHelper(scope, onTouch)
        shizuku.start()

        startService(Intent(this, OverlayMenu::class.java))
    }

    private fun inFireZone(x: Float, y: Float): Boolean {
        val m = resources.displayMetrics
        return x > m.widthPixels * 0.55f && y > m.heightPixels * 0.45f
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_TOUCH_INTERACTION_START) {
            if (HeadshotState.active && !shizuku.isAlive) {
                engine.fireHeadshot()
            }
        }
    }

    override fun onInterrupt() { /* no-op */ }

    override fun onDestroy() {
        scope.cancel()
        stopService(Intent(this, OverlayMenu::class.java))
        super.onDestroy()
    }
}
