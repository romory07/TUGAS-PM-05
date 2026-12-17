# WargaHub P05 — Praktikum Pemrograman Mobile

- Nama: Miftahurroziqin
- NIM: 240104040143
- Kelas: TI24A

Aplikasi Android Kotlin untuk menambah, membaca, mengubah, dan menghapus laporan fiktif. Data awal kosong dan tidak dikirim ke server. Checkbox menentukan urutan ID terbaru (terbesar) atau terlama (terkecil); mengedit laporan tidak mengubah ID-nya.

## Alat dan cara menjalankan

- Android Studio yang mendukung AGP 8.13.1, SDK Platform 36 dan JDK 21 untuk daemon Gradle pada konfigurasi proyek ini.
- Gradle Wrapper 8.13, Kotlin 2.2.21, KSP 2.3.12, Room 3.0.3, ViewBinding, dan RecyclerView. Minimum perangkat API 26.
- Buka folder proyek di Android Studio, pilih Gradle JDK 21, lakukan Gradle Sync, pilih emulator/perangkat, lalu Run konfigurasi `app`.
- Build dan unit test dari PowerShell: `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest`. APK: `app/build/outputs/apk/debug/app-debug.apk`.
- Tes perangkat: `.\gradlew.bat :app:connectedDebugAndroidTest` pada emulator/perangkat uji. Gunakan data latihan: tes form edit menambah lalu menghapus satu record fiktif sementara.
- Skema Room versi 1 dihasilkan KSP/Room di `app/schemas/id.antasari.p05.wargahub.data.WargaHubDatabase/1.json`. Lokasi basis data internal aplikasi: `wargahub-p05.db`.

## Alur data

`MainActivity` menampilkan daftar dan membuka `FormActivity` menggunakan ID, bukan posisi item. Bagian atas daftar dan baris laporan dapat digulir bersama, sehingga kontrol tidak menghabiskan ruang daftar pada layar pendek. Kedua Activity menggunakan ViewBinding dan mengumpulkan `StateFlow` saat lifecycle `STARTED`. `AppViewModelFactory` menyuntikkan Repository dan preferensi dari `WargaHubApp`; ViewModel tidak menyimpan Activity atau View.

`FormActivity → FormViewModel → LaporanRepository → LaporanDao → Room/SQLite`. Repository menormalkan judul/deskripsi, memeriksa kategori dan panjang input, serta menolak update/delete jika baris tidak ditemukan. Judul menerima 5–160 karakter, deskripsi 20–4.000 karakter; batas atas menjaga ukuran draf saat rotasi. DAO melakukan query/Simpan/Ubah/Hapus; Room memetakan `LaporanEntity` ke tabel `laporan`. Daftar mengikuti perubahan DAO lewat Kotlin `Flow`. Saat data kosong dan saat baca gagal, UI menampilkan status berbeda.

`MainViewModel → PengaturanPreferences → SharedPreferences` menangani satu boolean `urut_terbaru` (default `true`). Penulisan `commit()` berjalan di `Dispatchers.IO` dan pesan berhasil hanya ditampilkan bila `commit()` mengembalikan `true`.

## Refleksi

1. SharedPreferences cocok untuk satu boolean. Room cocok untuk banyak record yang butuh kunci unik, query, serta operasi CRUD.
2. `apply()` menjadwalkan penulisan ke disk tanpa hasil keberhasilan; `commit()` menunggu dan melaporkan hasil. `Dispatchers.IO` menjaga penulisan tersebut tidak memblokir UI.
3. Entity mendefinisikan satu baris; DAO mendefinisikan akses; database menyediakan DAO; Repository menegakkan aturan data; ViewModel mengelola proses dan status yang ditampilkan Activity.
4. Posisi RecyclerView bisa berubah karena urutan atau penghapusan. Primary key mengidentifikasi baris database secara stabil dan digunakan untuk mengedit/menghapus.
5. Bukti update yang benar adalah isi berubah, ID sama, dan jumlah record tidak bertambah. Lihat skenario T08 dan T12 pada hasil uji.
6. Rotasi merekreasi Activity dan menguji pemulihan isian form yang belum disimpan. Force stop menghentikan proses dan menguji pembacaan ulang data/preferensi yang sudah ditulis ke disk.
7. Clear storage menghapus database dan preferensi, sedangkan uninstall biasanya menghapus data aplikasi. Pulih dari backup berbeda dari kedua uji itu; backup dimatikan untuk praktikum ini.
8. Jika Entity berubah, naikkan versi Room, buat migrasi eksplisit, simpan skema versi lama/baru, dan uji bahwa ID serta isi lama tetap terbaca; jangan gunakan destructive migration sebagai jalan pintas.

## Pengumpulan

Lihat [hasil uji aktual](docs/hasil-uji.md) dan folder `screenshots/`. Lengkapi nama/NIM/kelas, uji teman beserta perbaikan yang diuji ulang, dan skenario tertunda sebelum dikumpulkan. Sertakan source, Gradle Wrapper (termasuk JAR), skema Room, README, hasil uji, dan screenshot. Jangan sertakan `local.properties`, cache/build, atau keystore pribadi. Gunakan folder pengumpulan `P05_NIM_Nama` sesuai modul.
