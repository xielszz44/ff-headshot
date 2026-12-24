package com.ff.headshot

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView

object HeadshotState {
    @Volatile var active: Boolean = false
    @Volatile var manualOffset: Int? = null
    var onOffsetChanged: ((Int) -> Unit)? = null
}

class OverlayMenu : Service() {

    private lateinit var windowManager: WindowManager
    private var view: LinearLayout? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WindowManager::class.java)
        showOverlay()
    }

    private fun showOverlay() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24
            y = 120
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xB0000000.toInt())
            setPadding(28, 24, 28, 24)
        }

        val status = TextView(this).apply {
            text = "idle"
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 14f
        }

        val toggle = Switch(this).apply {
            text = "ACTIVE"
            setTextColor(0xFFFFFFFF.toInt())
            setOnCheckedChangeListener { _, checked ->
                HeadshotState.active = checked
                status.text = if (checked) "active" else "idle"
            }
        }

        val offLabel = TextView(this).apply {
            text = "offset: -145"
            setTextColor(0xFFCCCCCC.toInt())
            textSize = 12f
        }

        val seek = SeekBar(this).apply {
            max = 150
            progress = 45
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    val off = -(100 + p)
                    offLabel.text = "offset: $off"
                    HeadshotState.manualOffset = off
                    HeadshotState.onOffsetChanged?.invoke(off)
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }

        root.addView(status)
        root.addView(toggle)
        root.addView(offLabel)
        root.addView(seek)

        view = root
        windowManager.addView(root, params)
    }

    override fun onDestroy() {
        view?.let { windowManager.removeView(it) }
        view = null
        super.onDestroy()
    }
}
