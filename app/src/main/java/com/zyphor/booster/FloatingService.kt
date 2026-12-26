package com.zyphor.booster

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class FloatingService : Service() {
    private lateinit var windowManager: WindowManager
    private var bubble: TextView? = null
    private var panel: LinearLayout? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (bubble == null) showBubble()
        return START_NOT_STICKY
    }

    private fun overlayType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

    private fun showBubble() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24
            y = 260
        }

        bubble = TextView(this).apply {
            text = "Z"
            textSize = 24f
            setTextColor(Color.CYAN)
            setPadding(19, 12, 19, 12)
            setBackgroundColor(Color.rgb(15, 22, 28))
            gravity = Gravity.CENTER
            setOnClickListener { togglePanel() }
            setOnLongClickListener {
                stopSelf()
                true
            }
        }

        runCatching { windowManager.addView(bubble, params) }
            .onFailure { stopSelf() }
    }

    private fun togglePanel() {
        if (panel != null) {
            removePanel()
            return
        }

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 20, 24, 20)
            setBackgroundColor(Color.rgb(16, 21, 27))
        }

        box.addView(TextView(this).apply {
            text = "ZYPhor Booster"
            textSize = 19f
            setTextColor(Color.CYAN)
        })
        box.addView(TextView(this).apply {
            text = "Painel rápido\n\n• Perfil: consulte o aplicativo\n• Feche apps sem uso\n• Confira a estabilidade da rede"
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(0, 14, 0, 14)
        })
        box.addView(TextView(this).apply {
            text = "FECHAR PAINEL"
            textSize = 13f
            setTextColor(Color.CYAN)
            setPadding(0, 8, 0, 0)
            setOnClickListener { removePanel() }
        })

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.CENTER }

        runCatching {
            windowManager.addView(box, params)
            panel = box
        }
    }

    private fun removePanel() {
        panel?.let { view -> runCatching { windowManager.removeView(view) } }
        panel = null
    }

    override fun onDestroy() {
        removePanel()
        bubble?.let { view -> runCatching { windowManager.removeView(view) } }
        bubble = null
        super.onDestroy()
    }
}
