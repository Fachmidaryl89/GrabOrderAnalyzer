package id.graborder.analyzer

import android.content.Context

object OrderCapture {
    private const val PREFS = "grab_order_analyzer"
    fun save(context: Context, source: String, raw: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("latest_source", source).putString("latest_raw", raw)
            .putLong("latest_time", System.currentTimeMillis()).apply()
    }
    fun raw(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("latest_raw", "").orEmpty()
    fun source(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("latest_source", "Belum ada").orEmpty()
}
