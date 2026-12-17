# Hasil uji WargaHub P05

Tanggal: 10 Desember 2026 (UTC+08). Aplikasi: debug versi 1.0 (kode 1), Android Emulator `sdk_gphone64_x86_64`, Android 17/API 37, 1080×2400, 420 dpi. Kondisi awal: potret, skala font 1,0, mode pesawat mati.

Pengujian perangkat menggunakan build kode yang sama dengan ID aplikasi sementara `id.antasari.p05.wargahub.qa` agar APK/data `id.antasari.p05.wargahub` yang sudah ada di emulator tidak ditimpa. APK normal tetap memakai `id.antasari.p05.wargahub`. Data pada pengujian di bawah adalah data fiktif yang dimasukkan melalui UI, bukan dataset yang ditanam di aplikasi.

## Build dan pengujian otomatis

- `:app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest :app:lintDebug` sukses; satu unit test bawaan lulus. Lint tidak menemukan error, tetapi ada peringatan, termasuk target SDK dan versi pustaka yang dipertahankan sesuai PDF.
- Instrumen emulator: 8 tes lulus, termasuk tiga regresi tentang ruang daftar pada viewport pendek, batas teks yang bertahan setelah rekreasi form, dan penolakan teks berlebih di Repository. Ekspor KSP menghasilkan skema Room versi 1 untuk tabel `laporan`.
- Pengujian UI lanjutan memakai ADB/UiAutomator. Pada uji force stop, proses dipastikan berhenti sebelum diluncurkan ulang; penyimpanan tidak dibersihkan di antara operasi.

## Matriks hasil aktual

Nama bukti merujuk ke folder `screenshots/`.

| ID | Aksi dan harapan | Aktual | Status / Bukti |
| --- | --- | --- | --- |
| T01 | Buka tanpa record; ada pesan kosong dan tombol tambah. | Pesan kosong, tombol tambah, dan checkbox tercentang terlihat. | Lulus — `01-daftar-kosong.png` |
| T02 | Isi `Abc`; judul di bawah lima karakter ditolak. | Pesan “Judul minimal 5 karakter.” muncul; validasi tidak menambah baris. | Lulus — `04-error-validasi.png` dan tes instrumen |
| T03 | Simpan judul/deskripsi valid dengan kategori default. | Pesan kategori muncul dan tidak ada baris baru. | Lulus — UI dan tes instrumen |
| T04 | Simpan deskripsi `Pendek` dengan judul/kategori valid. | Error deskripsi muncul; judul tetap ada dan database tidak berubah. | Lulus — tes instrumen |
| T05 | Tambah `UJI-P05-001`; ID baru terlihat. | `UJI-P05-001 lampu padam` tercatat sebagai ID 1. | Lulus — UI, `02-dua-record.png` |
| T06 | Tambah `UJI-P05-002`; dua ID unik, terbaru dulu. | ID 2 di atas ID 1; total dua baris. | Lulus — `02-dua-record.png` |
| T07 | Tambah judul/deskripsi dengan spasi tepi. | Form edit ID 1 menampilkan judul dan deskripsi tanpa spasi awal/akhir. | Lulus — pemeriksaan nilai UI |
| T08 | Ubah judul ID 1 tanpa menambah baris. | Judul berubah menjadi `UJI-P05-001 lampu padam revisi`; ID 1 dan total dua tetap. | Lulus — UI |
| T09 | Batalkan dialog hapus ID 2. | Dialog tertutup; form edit ID 2 dan kedua baris tetap ada. | Lulus — UI |
| T10 | Konfirmasi hapus ID 2. | ID 2 hilang; daftar hanya berisi ID 1. | Lulus — UI |
| T11 | Force stop setelah menyimpan, lalu buka lagi. | Kedua laporan masih terlihat dengan isi dan ID yang sama. | Lulus — `05-setelah-force-stop.png` |
| T12 | Force stop setelah ubah ID 1. | Judul revisi tetap tampil dengan ID 1; kedua baris masih ada. | Lulus — UI dan `10-form-edit-setelah-buka-ulang.png` |
| T13 | Force stop setelah hapus ID 2. | ID 2 tidak kembali, daftar hanya berisi ID 1. | Lulus — UI dan hasil SELECT |
| T14 | Matikan centang, tunggu commit, force stop dan buka ulang. | Sebelum/sesudah buka ulang checkbox tidak tercentang; urutan ID 1 lalu ID 2 tetap. | Lulus — `06-preferensi-urutan.png`, `05-setelah-force-stop.png` |
| T15 | Rekreasi form tambah dan edit berisi draf. | Judul, deskripsi, serta pilihan kategori bertahan; nilai awal ID edit tidak menimpa draf. | Lulus — kedua tes `ActivityScenario.recreate()` |
| T16 | Uji keyboard, landscape, dan font besar. | Pada landscape dan skala 1,5, draf terbaca dengan keyboard tampil. Setelah keyboard ditutup, form bisa digulir hingga Simpan dan Kembali; draf tetap saat kembali ke potret. | Lulus — `08-landscape-keyboard-font.png`, `09-landscape-aksi-simpan.png` |
| T17 | Lakukan CRUD tanpa jaringan dalam mode pesawat. | Mode pesawat aktif, Wi-Fi mati, dan tidak ada default network. ID 3 berhasil dibuat, diubah tanpa mengganti ID, lalu dihapus; ID 1 tetap. | Lulus — UI dan status konektivitas |
| T18 | Tekan simpan/hapus berulang dengan cepat. | Tiga ketukan pada simpan menambah hanya satu baris (ID 2). Ketukan berulang pada konfirmasi hapus menghapus hanya ID 2, dan ID 1 tetap. | Lulus — UI |
| T19 | Telusuri daftar dan form dengan TalkBack. | UI Automator memperlihatkan deskripsi baris (judul, ID, kategori, aksi), tetapi navigasi dan pembacaan TalkBack belum dijalankan. | Belum diuji langsung |
| T20 | Cocokkan SELECT/COUNT dengan daftar. | Salinan SQLite dari paket QA setelah force stop: `SELECT` menghasilkan ID 1 dengan judul revisi dan `COUNT(*) = 1`, cocok dengan UI; tidak memakai Android Studio Database Inspector. | Lulus via SQLite; Inspector belum diuji |
| T21 | Buka form dengan ID `-99L`; simpan/hapus tidak tersedia. | Muncul “Laporan tidak ditemukan.”; tes mengonfirmasi Simpan nonaktif, Hapus tidak tampil, dan Kembali aktif. ID uji hanya dikirim oleh instrumen; listener produksi tetap membuka ID `0L`. | Lulus — `07-id-tidak-ditemukan.png` |

## Temuan, perbaikan, dan uji teman

Pada Android 17, Espresso 3.6.1 acuan modul gagal membuat event injector (`InputManager.getInstance`). Verifikasi diganti dengan `ActivityScenario`/pemeriksaan View dan ADB untuk interaksi UI; versi dependensi modul tidak diubah.

Review lanjutan menemukan bagian atas daftar bisa menghabiskan viewport pendek dan ukuran draf sebelumnya tidak dibatasi secara konsisten. Bagian atas sekarang ikut bergulir dengan daftar, dan batas 160/4.000 diterapkan di form dan Repository. Tiga tes regresi gagal pada build lama dan lulus pada build revisi; total instrumen 8/8. Pada build revisi, daftar kosong, tambah dua laporan, edit dengan ID tetap, batal/hapus, dan pemulihan urutan/data setelah force stop juga diuji ulang dan lulus. Bukti landscape keyboard (`08`, `09`) berasal dari uji sebelum revisi, ketika perilaku keyboard dan scroll form sudah lulus.

Uji oleh teman: [belum dilakukan]. Catat langkah tambah/ubah, satu hambatan penggunaan, perbaikan yang dibuat, dan hasil uji ulang di sini setelah sesi dilakukan.
