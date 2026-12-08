# Grab Order Analyzer — Android MVP 1.0

Project source Android Studio untuk evaluasi order GrabExpress. Aplikasi bekerja lokal, tidak mengirim data ke server, dan tidak menerima/menolak order otomatis.

## Fitur
- Input pendapatan bersih, jarak pickup, jarak pengantaran, dan estimasi waktu.
- Menghitung pendapatan per km dan per jam.
- Ambang awal Rp2.000/km dan Rp33.000/jam.
- Target bersih Rp350.000/hari dengan asumsi bensin Rp40.000.
- Percobaan membaca notifikasi aplikasi Grab dan teks layar menggunakan Android Notification Listener dan Accessibility Service.
- Ringkasan pendapatan dan jumlah order tersimpan lokal.

## Batasan
- Ini SOURCE PROJECT, bukan APK siap instal.
- Pembacaan otomatis eksperimental. GrabDriver mungkin tidak menampilkan data lengkap pada notifikasi/aksesibilitas.
- Parser mengambil nominal dan jarak dari teks. Urutan jarak belum tentu pickup lalu tujuan. Periksa dan koreksi kolom sebelum keputusan.
- Aksesibilitas adalah izin sensitif yang dapat membaca teks layar. Aktifkan hanya jika memahami dan menyetujui izinnya.
- Filter layar saat ini menggunakan package `com.grabtaxi.driver2`; perlu disesuaikan jika package GrabDriver pada perangkat berbeda.
- Tidak ada auto-click, auto-accept, atau auto-reject.
- Catatan harian MVP perlu di-reset manual saat memulai hari baru.

## Build
Buka folder project di Android Studio dengan JDK 17 dan Android SDK 35. Tunggu Gradle Sync, lalu pilih Build > Build Bundle(s) / APK(s) > Build APK(s). Pasang APK hasil build ke HP Android.

## Aktivasi
Di aplikasi, tekan "Izin notifikasi" dan aktifkan aksesnya. Untuk pembacaan layar, tekan "Izin baca layar", cari Grab Order Analyzer di menu Accessibility, lalu aktifkan setelah membaca peringatan Android.

## Build cloud tanpa komputer (GitHub Actions)
1. Buat repository GitHub baru melalui browser HP.
2. Upload isi folder project (bukan file ZIP-nya) ke repository, termasuk folder `.github/workflows`.
3. Buka tab Actions, pilih workflow "Build Grab Order Analyzer APK", lalu tekan Run workflow.
4. Setelah selesai, buka hasil run dan unduh artifact `Grab-Order-Analyzer-debug`.
5. Ekstrak ZIP artifact, lalu instal `app-debug.apk` di HP. Android mungkin meminta izin instalasi dari browser/file manager.
