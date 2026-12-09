package id.graborder.analyzer

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.widget.*
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity : Activity() {
    private lateinit var fare: EditText
    private lateinit var pickup: EditText
    private lateinit var delivery: EditText
    private lateinit var minutes: EditText
    private lateinit var result: TextView
    private lateinit var captureInfo: TextView
    private lateinit var dailyInfo: TextView
    private var dailyGross = 0
    private var dailyOrders = 0
    private val prefs by lazy { getSharedPreferences("daily", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dailyGross = prefs.getInt("gross", 0)
        dailyOrders = prefs.getInt("orders", 0)
        buildUi()
        loadCapturedOrder()
        updateDaily()
    }
   
override fun onResume() {
    super.onResume()

    loadDailyData()

    if (::captureInfo.isInitialized) {
        loadCapturedOrder()
        updateDaily()
    }
}

private fun loadDailyData() {
    dailyGross = prefs.getInt("gross", 0)
    dailyOrders = prefs.getInt("orders", 0)
}

    private fun buildUi() {
        val scroll = ScrollView(this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 28)
            setBackgroundColor(0xFF101814.toInt())
        }
        scroll.addView(layout)
        addText(layout, "GRAB ORDER ANALYZER", 23f, 0xFFFFFFFF.toInt()).gravity = Gravity.CENTER
        addText(layout, "Asisten keputusan order GrabExpress • MVP 1.0", 13f, 0xFFB8C8BE.toInt())
        addText(layout, "TARGET: Rp350.000 bersih/hari • Bensin asumsi Rp40.000", 15f, 0xFFB8E6C7.toInt())
        captureInfo = addText(layout, "Belum ada data order tertangkap.", 13f, 0xFFFFD180.toInt())
        val buttons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        buttons.addView(Button(this).apply { text = "Izin notifikasi"; setOnClickListener { startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")) } }, LinearLayout.LayoutParams(0, -2, 1f))
        buttons.addView(Button(this).apply { text = "Izin baca layar"; setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } }, LinearLayout.LayoutParams(0, -2, 1f))
        layout.addView(buttons)
        addText(layout, "PERIKSA ORDER — koreksi hasil pembacaan jika perlu", 14f, 0xFFB8E6C7.toInt())
        fare = field(layout, "Pendapatan bersih (Rp)", "25000", false)
        pickup = field(layout, "Jarak ke pickup (km)", "1", true)
        delivery = field(layout, "Jarak pengantaran (km)", "7", true)
        minutes = field(layout, "Estimasi total waktu (menit)", "35", true)
        layout.addView(Button(this).apply { text = "ANALISIS KELAYAKAN ORDER"; setOnClickListener { analyzeOrder() } })
        result = addText(layout, "Hasil analisis akan tampil di sini.", 18f, 0xFFFFFFFF.toInt())
        layout.addView(Button(this).apply { text = "CATAT ORDER SELESAI"; setOnClickListener { saveOrder() } })
        layout.addView(Button(this).apply {
            text = "RESET CATATAN HARIAN"
            setOnClickListener { dailyGross = 0; dailyOrders = 0; prefs.edit().putInt("gross", 0).putInt("orders", 0).apply(); updateDaily() }
        })
        dailyInfo = addText(layout, "", 15f, 0xFFFFFFFF.toInt())
        addText(layout, "Penting: pembacaan otomatis masih eksperimental. Format notifikasi/layar bisa berubah atau tidak memuat semua data. Urutan angka kilometer belum tentu pickup lalu tujuan. Verifikasi semua kolom. Aplikasi tidak menerima/menolak order.", 12f, 0xFFB8C8BE.toInt())
        setContentView(scroll)
    }
    private fun addText(parent: LinearLayout, text: String, size: Float, color: Int): TextView {
        val v = TextView(this).apply { this.text = text; textSize = size; setTextColor(color); setPadding(0, 12, 0, 12) }
        parent.addView(v); return v
    }
    private fun field(parent: LinearLayout, hintText: String, value: String, decimal: Boolean): EditText {
        val e = EditText(this).apply {
            hint = hintText; setText(value); textSize = 16f
            inputType = if (decimal) InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL else InputType.TYPE_CLASS_NUMBER
            setTextColor(0xFFFFFFFF.toInt()); setHintTextColor(0xFFB8C8BE.toInt())
        }
        parent.addView(e); return e
    }
    private fun loadCapturedOrder() {
        val raw = OrderCapture.raw(this)
        if (raw.isBlank()) { captureInfo.text = "Belum ada data order tertangkap. Aktifkan izin notifikasi atau baca layar."; return }
        val parsed = OrderTextParser.parse(raw)
        captureInfo.text = "Sumber: ${OrderCapture.source(this)} • Data tertangkap; periksa kolom."
        parsed.fare?.let { fare.setText(it.toString()) }
        if (parsed.distancesKm.isNotEmpty()) pickup.setText(parsed.distancesKm[0].toString())
        if (parsed.distancesKm.size > 1) delivery.setText(parsed.distancesKm[1].toString())
        parsed.minutes?.let {
    minutes.setText(it.toString())
        }
    }
    private fun analyzeOrder() {
        val f = fare.text.toString().toIntOrNull() ?: 0
        val p = pickup.text.toString().toDoubleOrNull() ?: 0.0
        val d = delivery.text.toString().toDoubleOrNull() ?: 0.0
        val m = minutes.text.toString().toDoubleOrNull() ?: 0.0
        val km = p + d
        if (f <= 0 || km <= 0 || m <= 0) { result.text = "DATA BELUM LENGKAP. Periksa argo, jarak, dan waktu."; return }
        val perKm = f / km
        val perHour = f * 60.0 / m
        val verdict = when {
            perKm >= 2000 && perHour >= 33000 -> "LAYAK DIPERTIMBANGKAN"
            perKm >= 2000 || perHour >= 33000 -> "PERTIMBANGKAN — satu target belum terpenuhi"
            else -> "HINDARI — di bawah kedua standar"
        }
        result.text = "$verdict\nPendapatan/km: Rp${perKm.roundToInt()}\nPendapatan/jam: Rp${perHour.roundToInt()}\nTotal jarak: ${"%.1f".format(Locale.US, km)} km"
    }
    private fun saveOrder() {
        val f = fare.text.toString().toIntOrNull() ?: 0
        if (f <= 0) { result.text = "Masukkan pendapatan bersih yang valid."; return }
        dailyGross += f; dailyOrders += 1
        prefs.edit().putInt("gross", dailyGross).putInt("orders", dailyOrders).apply()
        updateDaily()
        result.text = "Order dicatat. Catat hanya order yang benar-benar selesai."
    }
    private fun updateDaily() {
        if (!::dailyInfo.isInitialized) return
        val fmt = NumberFormat.getIntegerInstance(Locale("in", "ID"))
        dailyInfo.text = "RINGKASAN HARI INI\nPendapatan tercatat: Rp${fmt.format(dailyGross)}\nBensin asumsi: Rp40.000\nSisa setelah bensin: Rp${fmt.format(dailyGross - 40000)}\nJumlah order: $dailyOrders\nTarget bersih: Rp350.000"
    }
}
