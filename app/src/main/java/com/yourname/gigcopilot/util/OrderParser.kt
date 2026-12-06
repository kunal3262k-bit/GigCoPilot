package com.yourname.gigcopilot.util

import android.view.accessibility.AccessibilityNodeInfo
import com.yourname.gigcopilot.util.Constants.COST_PER_KM

data class ParsedOrder(
    val app: String,
    val payout: Double,
    val distanceKm: Double,
    val netPerKm: Double,
    val rawSnippet: String? = null
)

object OrderParser {

    fun tryParse(root: AccessibilityNodeInfo?, packageName: String): ParsedOrder? {
        if (root == null) return null

        val allText = collectText(root).trim()
        if (allText.length < 10) return null

        // Basic extraction (refine with real view IDs later)
        val payout = extractPayout(allText) ?: return null
        val distance = extractDistance(allText) ?: return null

        // Sanity filters
        if (payout < 25.0 || payout > 800.0) return null
        if (distance < 0.5 || distance > 30.0) return null

        val app = when {
            packageName.contains("swiggy", ignoreCase = true) -> "Swiggy"
            packageName.contains("loadshare", ignoreCase = true) -> "LoadShare"
            packageName.contains("rapido", ignoreCase = true) -> "Rapido"
            else -> "Unknown"
        }

        val net = (payout - (distance * COST_PER_KM)) / distance

        return ParsedOrder(
            app = app,
            payout = payout,
            distanceKm = distance,
            netPerKm = net,
            rawSnippet = allText.take(400)
        )
    }

    private fun extractPayout(text: String): Double? {
        // Common patterns
        val patterns = listOf(
            Regex("""₹\s*(\d{2,4}(?:\.\d{1,2})?)"""),
            Regex("""Rs\.?\s*(\d{2,4}(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE),
            Regex("""(\d{2,4}(?:\.\d{1,2})?)\s*₹""")
        )
        for (p in patterns) {
            p.find(text)?.groupValues?.getOrNull(1)?.toDoubleOrNull()?.let { return it }
        }
        return null
    }

    private fun extractDistance(text: String): Double? {
        val patterns = listOf(
            Regex("""(\d+(?:\.\d+)?)\s*km""", RegexOption.IGNORE_CASE),
            Regex("""(\d+(?:\.\d+)?)\s*kilometers""", RegexOption.IGNORE_CASE)
        )
        for (p in patterns) {
            p.find(text)?.groupValues?.getOrNull(1)?.toDoubleOrNull()?.let { return it }
        }
        return null
    }

    private fun collectText(node: AccessibilityNodeInfo?): String {
        if (node == null) return ""
        val sb = StringBuilder()
        node.text?.let { if (it.isNotBlank()) sb.append(it).append(' ') }
        node.contentDescription?.let { if (it.isNotBlank()) sb.append(it).append(' ') }
        for (i in 0 until node.childCount) {
            sb.append(collectText(node.getChild(i)))
        }
        return sb.toString()
    }

    // Future: use this once you have real view IDs from dumps
    fun findByViewId(root: AccessibilityNodeInfo, viewId: String): String? {
        val nodes = root.findAccessibilityNodeInfosByViewId(viewId)
        return nodes.firstOrNull()?.text?.toString()?.trim()
    }
}
