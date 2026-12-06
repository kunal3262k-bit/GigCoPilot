package com.yourname.gigcopilot.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.yourname.gigcopilot.data.AppDatabase
import com.yourname.gigcopilot.data.OrderLog
import com.yourname.gigcopilot.util.LocationHelper
import com.yourname.gigcopilot.util.OrderParser
import com.yourname.gigcopilot.util.ParsedOrder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class OrderAccessibilityService : AccessibilityService() {

    private val TAG = "GigCopilot"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // Toggle for reverse-engineering
    private var debugDumpEnabled = true
    private var lastDumpTime = 0L
    private var lastOrderKey = ""

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        val packageName = event.packageName?.toString() ?: return
        if (!isTargetPackage(packageName)) return

        val root = rootInActiveWindow ?: return

        // Throttle heavy work
        val now = System.currentTimeMillis()
        if (debugDumpEnabled && now - lastDumpTime > 2500) {
            lastDumpTime = now
            dumpRelevantNodes(root, 0)
        }

        val parsed = OrderParser.tryParse(root, packageName) ?: return

        val key = "${parsed.app}|${parsed.payout}|${"%.1f".format(parsed.distanceKm)}"
        if (key == lastOrderKey) return
        lastOrderKey = key

        Log.i(TAG, "New order → $parsed")

        // Show overlay
        val intent = Intent(this, OverlayService::class.java).apply {
            action = OverlayService.ACTION_SHOW
            putExtra(OverlayService.EXTRA_APP, parsed.app)
            putExtra(OverlayService.EXTRA_PAYOUT, parsed.payout)
            putExtra(OverlayService.EXTRA_DISTANCE, parsed.distanceKm)
            putExtra(OverlayService.EXTRA_NET, parsed.netPerKm)
        }
        startService(intent)

        // Log silently
        logOrder(parsed)
    }

    private fun isTargetPackage(pkg: String): Boolean {
        return pkg.contains("swiggy", true) ||
                pkg.contains("loadshare", true) ||
                pkg.contains("rapido", true)
    }

    private fun dumpRelevantNodes(node: AccessibilityNodeInfo?, depth: Int) {
        if (node == null || depth > 12) return
        val text = node.text?.toString()?.trim().orEmpty()
        val desc = node.contentDescription?.toString()?.trim().orEmpty()
        val id = node.viewIdResourceName?.substringAfterLast("/") ?: ""

        if (text.isNotEmpty() || desc.isNotEmpty() || id.isNotEmpty()) {
            val indent = "  ".repeat(depth)
            Log.d(TAG, "$indent[$id] text='$text' desc='$desc'")
        }
        for (i in 0 until node.childCount) {
            dumpRelevantNodes(node.getChild(i), depth + 1)
        }
    }

    private fun logOrder(order: ParsedOrder) {
        scope.launch {
            val location = LocationHelper.getCurrentLocation(this@OrderAccessibilityService)
            AppDatabase.get(this@OrderAccessibilityService).orderLogDao().insert(
                OrderLog(
                    timestamp = System.currentTimeMillis(),
                    appName = order.app,
                    payout = order.payout,
                    distanceKm = order.distanceKm,
                    netPerKm = order.netPerKm,
                    latitude = location?.latitude,
                    longitude = location?.longitude,
                    rawSnippet = order.rawSnippet
                )
            )
        }
    }

    override fun onInterrupt() {
        Log.w(TAG, "Accessibility service interrupted")
    }

    override fun onServiceConnected() {
        Log.i(TAG, "Accessibility service connected – ready")
        // You can turn debug off after you have good patterns
        // debugDumpEnabled = false
    }
}
