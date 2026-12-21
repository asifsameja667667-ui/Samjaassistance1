package com.sameja.assistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val title = TextView(this).apply {
            text = "Sameja AI Assistant\n\nابتدائی ورژن — مائیک کی اجازت دیں، پھر اسسٹنٹ چلائیں۔"
            textSize = 20f
            setPadding(32, 48, 32, 32)
        }
        val start = Button(this).apply { text = "اسسٹنٹ شروع کریں" }
        val stop = Button(this).apply { text = "سننا بند کریں" }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(title); addView(start); addView(stop)
        }
        setContentView(layout)

        val permissions = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= 33) permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, permissions.toTypedArray(), 10)
        }
        start.setOnClickListener {
            ContextCompat.startForegroundService(this, Intent(this, VoiceService::class.java))
        }
        stop.setOnClickListener { stopService(Intent(this, VoiceService::class.java)) }
    }
}
