package id.graborder.analyzer

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class GrabAccessibilityReader : AccessibilityService() {
    private var lastSaved = ""
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString()?.lowercase().orEmpty()
        if (!pkg.contains("com.grabtaxi.driver2")) return
        val root = rootInActiveWindow ?: return
        val parts = mutableListOf<String>()
        collectText(root, parts)
        val text = parts.distinct().joinToString("\n").take(5000)
        if (text.length > 10 && text != lastSaved) {
            lastSaved = text
            OrderCapture.save(this, "LAYAR GRABDRIVER", text)
        }
    }
    private fun collectText(node: AccessibilityNodeInfo, out: MutableList<String>) {
        node.text?.toString()?.takeIf { it.isNotBlank() }?.let(out::add)
        node.contentDescription?.toString()?.takeIf { it.isNotBlank() }?.let(out::add)
        for (i in 0 until node.childCount) node.getChild(i)?.let { child ->
            collectText(child, out)
            child.recycle()
        }
    }
    override fun onInterrupt() {}
}
