package id.graborder.analyzer

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class GrabNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (!sbn.packageName.lowercase().contains("grab")) return
        val e = sbn.notification.extras
        val text = listOf(
            e.getCharSequence("android.title")?.toString().orEmpty(),
            e.getCharSequence("android.text")?.toString().orEmpty(),
            e.getCharSequence("android.bigText")?.toString().orEmpty()
        ).filter { it.isNotBlank() }.joinToString("\n")
        if (text.isNotBlank()) OrderCapture.save(this, "NOTIFIKASI", text)
    }
}
