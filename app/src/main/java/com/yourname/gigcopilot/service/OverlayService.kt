package com.yourname.gigcopilot.service

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import com.yourname.gigcopilot.R
import com.yourname.gigcopilot.util.Constants

class OverlayService : Service() {

    companion object {
        const val ACTION_SHOW = "com.yourname.gigcopilot.SHOW_OVERLAY"
        const val EXTRA_APP = "app"
        const val EXTRA_PAYOUT = "payout"
        const val EXTRA_DISTANCE = "distance"
        const val EXTRA_NET = "net"
    }

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private val handler = Handler(Looper.getMainLooper())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_SHOW) {
            val app = intent.getStringExtra(EXTRA_APP) ?: ""
            val payout = intent.getDoubleExtra(EXTRA_PAYOUT, 0.0)
            val distance = intent.getDoubleExtra(EXTRA_DISTANCE, 0.0)
            val net = intent.getDoubleExtra(EXTRA_NET, 0.0)
            showBadge(app, payout, distance, net)
        }
        return START_NOT_STICKY
    }

    private fun showBadge(app: String, payout: Double, distance: Double, net: Double) {
        removeBadge()

        val inflater = getSystemService(LAYOUT_INFLATER_SERVICE) as LayoutInflater
        overlayView = inflater.inflate(R.layout.overlay_badge, null)

        val tv = overlayView!!.findViewById<TextView>(R.id.badge_text)

        val bgColor = when {
            net >= Constants.GREEN_THRESHOLD -> Color.parseColor("#1B5E20") // dark green
            net >= Constants.YELLOW_THRESHOLD -> Color.parseColor("#F57F17") // amber
            else -> Color.parseColor("#B71C1C") // dark red
        }

        tv.setBackgroundColor(bgColor)
        tv.text = buildString {
            append(app)
            append("\n")
            append("₹%.0f  •  %.1f km".format(payout, distance))
            append("\n")
            append("₹%.1f / km".format(net))
        }

        // Long press to dismiss early
        tv.setOnLongClickListener {
            removeBadge()
            true
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 16
            y = 140
        }

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        try {
            windowManager?.addView(overlayView, params)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Auto hide after 9 seconds
        handler.postDelayed({ removeBadge() }, 9000)
    }

    private fun removeBadge() {
        handler.removeCallbacksAndMessages(null)
        overlayView?.let {
            try {
                windowManager?.removeView(it)
            } catch (_: Exception) {}
            overlayView = null
        }
    }

    override fun onDestroy() {
        removeBadge()
        super.onDestroy()
    }
}
