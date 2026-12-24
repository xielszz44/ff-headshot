package com.ff.headshot

import kotlin.math.abs

object Calibration {
    private const val OFFSET_RATIO = 0.134f

    private val TABLE = mapOf(
        720 to 120,
        1080 to 145,
        1440 to 175
    )

    private fun gameHeight(w: Int, h: Int): Int = minOf(w, h)

    fun headOffsetPx(widthPx: Int, heightPx: Int): Int {
        val h = gameHeight(widthPx, heightPx)
        val nearest = TABLE.keys.minByOrNull { abs(it - h) }
        return if (nearest != null && abs(nearest - h) <= 80) {
            -TABLE.getValue(nearest)
        } else {
            -(h * OFFSET_RATIO).toInt()
        }
    }
}
