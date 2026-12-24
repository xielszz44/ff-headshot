package com.ff.headshot

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "FF Headshot — Setup"
            textSize = 22f
            gravity = Gravity.CENTER
        }

        val overlayBtn = Button(this).apply {
            text = "1. Izinkan Overlay"
            setOnClickListener {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            }
        }

        val accessBtn = Button(this).apply {
            text = "2. Aktifkan Accessibility"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val shizukuBtn = Button(this).apply {
            text = "3. Izin Shizuku"
            setOnClickListener {
                if (Shizuku.pingBinder() &&
                    Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED
                ) {
                    Shizuku.requestPermission(0)
                }
            }
        }

        root.addView(title)
        root.addView(overlayBtn)
        root.addView(accessBtn)
        root.addView(shizukuBtn)

        setContentView(root)
    }
}
