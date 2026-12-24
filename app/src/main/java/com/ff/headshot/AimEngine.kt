package com.ff.headshot

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path

class AimEngine(private val service: AccessibilityService) {

    @Volatile var offsetPx: Int = 0

    private val metrics = service.resources.displayMetrics

    fun refreshCalibration() {
        offsetPx = HeadshotState.manualOffset
            ?: Calibration.headOffsetPx(metrics.widthPixels, metrics.heightPixels)
    }

    fun fireHeadshot() {
        val aimX = metrics.widthPixels / 2f
        val aimY = metrics.heightPixels / 2f
        val headY = aimY + offsetPx

        val path = Path().apply { moveTo(aimX, headY) }

        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 50))
            .build()

        service.dispatchGesture(gesture, null, null)
    }
}
