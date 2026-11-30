package com.mustafa.telsiz

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.Icon
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class BubbleService : Service() {
    companion object {
        @Volatile
        var running = false
        private const val CH = "bubble"
        private const val ACTION_STOP = "com.mustafa.telsiz.STOP"
    }

    private lateinit var wm: WindowManager
    private lateinit var bp: WindowManager.LayoutParams
    private var bubble: View? = null
    private var panel: View? = null
    private var lastHide = 0L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        running = true
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        goForeground()
        addBubble()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onDestroy() {
        running = false
        hidePanel()
        bubble?.let { try { wm.removeView(it) } catch (e: Exception) { } }
        bubble = null
        super.onDestroy()
    }

    @Suppress("DEPRECATION")
    private fun overlayType(): Int =
        if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_PHONE

    @Suppress("DEPRECATION")
    private fun goForeground() {
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(NotificationChannel(CH, "Yüzen telsiz", NotificationManager.IMPORTANCE_LOW))
        }
        val stopPi = PendingIntent.getService(
            this, 0, Intent(this, BubbleService::class.java).setAction(ACTION_STOP), PendingIntent.FLAG_IMMUTABLE
        )
        val openPi = PendingIntent.getActivity(
            this, 1, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, CH) else Notification.Builder(this)
        val n = builder
            .setSmallIcon(R.drawable.ic_stat)
            .setContentTitle("Yüzen telsiz açık")
            .setContentText("Kapatmak için \"Kapat\"a dokun")
            .setContentIntent(openPi)
            .addAction(Notification.Action.Builder(Icon.createWithResource(this, R.drawable.ic_stat), "Kapat", stopPi).build())
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1, n)
        }
    }

    private fun addBubble() {
        val size = dp(56)
        val v = TextView(this).apply {
            text = "📻"
            textSize = 26f
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(UI.ACCENT)
            }
            elevation = dp(6).toFloat()
        }
        bp = WindowManager.LayoutParams(
            size, size, overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = dp(220)
        }

        var sx = 0f
        var sy = 0f
        var ix = 0
        var iy = 0
        var moved = false
        v.setOnTouchListener { view, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    sx = e.rawX; sy = e.rawY; ix = bp.x; iy = bp.y; moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = e.rawX - sx
                    val dy = e.rawY - sy
                    if (abs(dx) > dp(8) || abs(dy) > dp(8)) moved = true
                    if (moved) {
                        bp.x = ix + dx.toInt()
                        bp.y = iy + dy.toInt()
                        wm.updateViewLayout(view, bp)
                        if (panel != null) hidePanel()
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (moved) snap(view, size) else togglePanel()
                    true
                }
                else -> false
            }
        }
        wm.addView(v, bp)
        bubble = v
    }

    private fun snap(view: View, size: Int) {
        val w = resources.displayMetrics.widthPixels
        bp.x = if (bp.x + size / 2 < w / 2) 0 else w - size
        bp.y = max(0, bp.y)
        wm.updateViewLayout(view, bp)
    }

    private fun togglePanel() {
        if (panel != null) {
            hidePanel()
        } else if (SystemClock.uptimeMillis() - lastHide > 350) {
            showPanel()
        }
    }

    private fun showPanel() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = UI.round(UI.PANEL, dp(16))
            setPadding(dp(10), dp(8), dp(10), dp(10))
            elevation = dp(8).toFloat()
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(TextView(this).apply {
            text = "Dokun: WhatsApp'a gönder\n▶: önce dinle"
            textSize = 12f
            setTextColor(UI.MUTED)
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(TextView(this).apply {
            text = "✕"
            textSize = 20f
            gravity = Gravity.CENTER
            setTextColor(UI.INK)
            setOnClickListener { hidePanel() }
        }, LinearLayout.LayoutParams(dp(44), dp(44)))
        root.addView(header)

        val inner = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        for (i in 0 until Sounds.size) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = UI.round(UI.KEY, dp(10))
            }
            row.addView(TextView(this).apply {
                text = Sounds.name(this@BubbleService, i)
                textSize = 15f
                setTextColor(UI.INK)
                setPadding(dp(12), dp(11), dp(6), dp(11))
                setOnClickListener { send(i) }
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(TextView(this).apply {
                text = "▶"
                textSize = 16f
                gravity = Gravity.CENTER
                setTextColor(UI.ACCENT)
                setOnClickListener { Player.toggle(this@BubbleService, i) }
            }, LinearLayout.LayoutParams(dp(44), dp(44)))
            inner.addView(row, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(6) })
        }
        val scroll = ScrollView(this)
        scroll.addView(inner)
        root.addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))

        val dm = resources.displayMetrics
        val w = min(dp(280), dm.widthPixels - dp(16))
        val h = min(dp(420), (dm.heightPixels * 0.6).toInt())
        val p = WindowManager.LayoutParams(
            w, h, overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            val wantX = if (bp.x < dm.widthPixels / 2) bp.x + dp(62) else bp.x - w - dp(6)
            x = max(0, min(wantX, dm.widthPixels - w))
            y = max(0, min(bp.y, dm.heightPixels - h - dp(48)))
        }
        root.setOnTouchListener { _, e ->
            if (e.action == MotionEvent.ACTION_OUTSIDE) { hidePanel(); true } else false
        }
        wm.addView(root, p)
        panel = root
    }

    private fun hidePanel() {
        panel?.let { try { wm.removeView(it) } catch (e: Exception) { } }
        panel = null
        lastHide = SystemClock.uptimeMillis()
    }

    private fun send(i: Int) {
        hidePanel()
        try {
            Share.toWhatsApp(this, i, true)
        } catch (e: Exception) {
            Toast.makeText(this, "Gönderilemedi: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
