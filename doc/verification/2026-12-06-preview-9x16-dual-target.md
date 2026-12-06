# Verifikasi preview 9:16 dan dua layar

Revisi ini mengikuti [desain yang disetujui](../design/2026-12-06-preview-9x16-dual-target.md) dan [rencana implementasi](../plans/2026-12-06-preview-9x16-dual-target.md). Implementasi dan verifikasi dilakukan pada checkout `feat/ui-motion-offline`, berbasis `2aa5f3556639a3f4d8237ecb54a12f57439c294e`, dengan mempertahankan perubahan sebelumnya tanpa commit, push, PR, atau merge. Permintaan lanjutan pengguna mengizinkan penyerahan melalui tepat 20 commit dan push ke branch yang sama; PR dan merge tetap di luar cakupan.

## Cakupan

- Kartu utama lebar:tinggi 9:16, margin awal 16dp, dan inset aman sistem. Nama wallpaper serta author berada di dalam kartu, di atas pemilih Kunci/Beranda. Navigasi koleksi dan toolbar ringkas berada di bawahnya.
- Selesai membuka halaman terpisah dengan dua preview yang dapat diketuk secara independen, tanpa checkbox. Bingkai/latar dan status aksesibilitas menandai pilihan. LOCK/HOME/BOTH berasal dari pilihan eksplisit; pilihan kosong menonaktifkan konfirmasi dan disimpan sebagai `NONE` saat rekreasi.
- Feedback simpan berupa overlay sementara dengan timeout yang mengikuti kebutuhan aksesibilitas; kemunculan dan hilangnya feedback tidak mengubah ukuran kartu. Simpan menunjukkan proses dan dapat membuka kembali pemulihan error yang sudah tertutup.
- Swipe, lima jam, warna, bayangan, capture gambar/tujuan, pemulihan kegagalan, dan batas operasi sistem tetap mengikuti controller yang ada. Jam, warna, bayangan, serta ikon launcher adalah simulasi; ekspor/penerapan memakai gambar wallpaper saja.

## Metode aman pada perangkat

Runner yang digunakan adalah `PreviewAccessibilityInstrumentation` dengan `-e layoutOnly true`. Kasus layout memakai gambar lokal atau URL gagal terkontrol serta callback simulasi untuk Simpan/Terapkan. Runner penuh yang membuat baris MediaStore tidak dijalankan ulang pada revisi ini. Pemeriksaan produksi hanya boleh membuka preview, mengganti draft lokal, mengetuk kartu tujuan, dan kembali; tidak boleh menekan konfirmasi Terapkan atau Simpan.

Preferensi valid dicatat sebelum verifikasi dari `files/datastore/suki_user_prefs.preferences_pb`: 61 byte, SHA-256 `fe16bb3827e2e0b73be379faea447081493716e78a7f1403380f1bde43870676`. Identitas wallpaper dan pengaturan perangkat juga dicatat. Audit akhir membandingkan preferensi sebagai byte tanpa menulis atau memulihkannya; hanya pengaturan perangkat yang diubah untuk pemeriksaan layout yang dipulihkan.

## Bukti RED dan perbaikan

Artefak lengkap berada di `.superpowers/sdd/2026-12-06-preview-9x16-dual-target/` dan dipertahankan lokal bersama ledger.

- `targets-red-2.log`: 10 tes controller, 3 kegagalan yang menunjukkan pilihan kosong belum bisa dipulihkan. `targets-green-layout-red-build.log`: 10 tes controller lulus setelah sentinel `NONE` dan guard konfirmasi ditambahkan.
- `layout-red-device.log`: 10 kasus layout, 7 kegagalan sebelum revisi rasio, metadata, toolbar, tujuan, dan feedback.
- `layout-device-1.log`: 10 kasus, 3 kegagalan. Rasio/inset/metadata serta toolbar ringkas sudah lolos; investigasi menemukan urutan gambar overlay toast salah, pembacaan centang terlalu awal, dan asumsi tes landscape lama yang belum menggulir kartu 9:16.
- `layout-device-3.log`: 10 kasus lulus setelah perbaikan overlay dan koreksi pengukuran toast.
- Koreksi interaksi terakhir: `cards-red-build.log` sukses; `cards-red-device.log` menjalankan 12 kasus dengan 3 kegagalan. Investigasi selanjutnya menunjukkan dua kegagalan kartu berasal dari asumsi kelas/status Android yang keliru, sehingga keduanya bukan bukti perilaku RED yang sah. Retry yang tersembunyi merupakan regresi nyata; penghapusan checkbox juga diperiksa lewat screenshot dan ketiadaan node CheckBox terpisah.
- `cards-green-device.log` mengungkap locator retry yang ikut mencocokkan kartu induk. Locator kini mencocokkan label aksi retry secara tepat. Pilihan kartu dibaca melalui checkable/checked sesuai ekspor Compose pada perangkat ini; class Button dan selected bukan syarat yang benar di accessibility tree Android tersebut.
- `cards-final-device.log`: 11/12 lulus. Kasus 200% sempat membaca node kasus sebelumnya dengan judul sama. Fixture kini memiliki identitas/judul unik per skala teks dan menunggu kartu yang memuat judul itu. Tidak ada perubahan produk tambahan untuk koreksi locator dan sinkronisasi ini.

## Hasil akhir

- `cards-verified-build.log`: `:app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug --no-daemon` berhasil dengan batas JVM yang tercatat pada rencana. XML hasil tes mencatat **90 tes dalam 16 suite**, 0 kegagalan/error/skip. Lint: **122 warning dan 1 hint**, 0 error/fatal; lint belum bebas peringatan.
- Pemeriksaan sebelum penyerahan Git menjalankan kembali perintah build/test/lint yang sama (`commit20-build.log`): `BUILD SUCCESSFUL`, dengan task yang inputnya tidak berubah dinyatakan `UP-TO-DATE`. Hasil XML tetap 90 tes tanpa kegagalan/error/skip dan lint tetap 122 warning/1 hint tanpa error/fatal. `git diff --check` juga lulus.
- `cards-verified-device.log`: **12 kasus, 0 kegagalan** pada mode layout-only. Cakupan meliputi rasio/inset/metadata, toolbar, teks 200%, landscape pendek, seluruh kombinasi kartu, ketukan area gambar, konfirmasi simulasi memakai gambar/tujuan tertangkap, retry independen, toast, serta pemulihan izin. Konfirmasi pemasangan dan ekspor sebenarnya tidak diuji pada revisi ini.
- `cards-verified-production.log`: BOTH → LOCK → NONE; NONE bertahan setelah teks menjadi 200%; HOME bertahan setelah perubahan tema ke light; kembali ke draft berhasil. Konfirmasi yang berada di bawah viewport dijangkau dengan scroll tanpa ditekan. Pemeriksaan produksi sebelumnya juga mencakup pilihan jam, warna/bayangan, swipe wallpaper, dan judul tertangkap.
- `cards-verified-landscape-audit.log`: HOME bertahan pada landscape light 200%, ketukan Kunci dapat dibatalkan tanpa mengubah Beranda, dan konfirmasi dapat dijangkau. Skrip berhenti karena tombol Back berada di luar viewport; kembali lewat tombol Back sistem kemudian berhasil. Log ini bukan audit akhir yang lulus.
- `cards-verified-protected-audit.log` dan `device-after.json`: **preferensi, identitas wallpaper, dan seluruh pengaturan sesuai baseline; tidak ada crash aplikasi baru**. Audit pertama menemukan rotasi masih terkunci landscape; pemeriksaan WindowManager menunjukkan `lock 1`. Rotasi dipulihkan lewat `cmd window user-rotation lock 0`, kemudian seluruh audit lulus. DataStore tidak ditulis atau dipulihkan.
- Satu review independen telah dilakukan sebelum koreksi interaksi terakhir: tidak ada temuan Critical/Important. Temuan Minor tentang retry tersembunyi tercakup oleh koreksi pengguna dan tes retry yang kini lulus. Tidak ada review kedua atau Minor tertunda.

Screenshot yang diperiksa berada di direktori bukti: `cards-final-production-both-dark.png`, `cards-final-production-lock-dark.png`, `cards-final-production-home-restored-light-200.png`, `cards-verified-inset-dual-home-selected-2.0.png`, `cards-verified-inset-dual-accessible-retry.png`, `cards-final-landscape-light-200-choices.png`, dan `cards-final-portrait-dark-restored.png`. Kartu pilihan tidak memiliki checkbox atau ikon centang; bingkai/latar menandai pilihan, dan aksi Coba lagi tetap dapat diakses sendiri.

`cards-verified-toast-geometry.txt` mencatat bounds sebelum/sesudah expiry yang sama, `Rect(44, 160 - 1036, 1924)`, serta `pixels_unchanged=true` pada sampel gambar. Saat toast terlihat, batas aksesibilitas bagian bawah terpotong ke 1794px karena tertutup overlay; posisi atas/samping dan piksel gambar tetap sama. Ini memverifikasi kestabilan layout tanpa menganggap batas aksesibilitas yang teroklusi sebagai ukuran fisik kartu.

Credits About tetap ada: `based by LuminaWalls`, cerita GDGoC Widyatama, `The people behind it`, Dimas Dwi Ariyanto, `@pavelc4`, peran `Speaker On Study Jam Mobile Apps Development GDGoC Widyatama`, serta `https://github.com/Gustyx-Power` sebagai `Member Contributor`. Tidak ada dependensi baru, migrasi arsitektur, blur/crop, atau perubahan Setup/Spotlight dalam revisi layout ini.

## Keputusan pelaksanaan

- Pertahankan checkout dan bukti lokal; lewati skrip commit, migrasi worktree, dan cleanup. Ini memenuhi batas pengguna, dengan konsekuensi bukti masih berupa berkas lokal sampai dipindahkan secara eksplisit.
- Terapkan panduan Material 3/stateless pada komponen yang ada, tanpa migrasi Root/ViewModel/NavHost. Biayanya adalah penggunaan ulang tetap terbatas pada alur lokal ini.
- Pada landscape pendek/teks 200%, periksa keterjangkauan retry, metadata, dan pemilih layar setelah scrolling. Desain mengizinkannya; kasus portrait tetap menuntut elemen tersebut berada bersama di dalam kartu. Konsekuensinya tes landscape menjamin akses berurutan, bukan semua kontrol tampil sekaligus.
- Tunggu identitas fixture serta perubahan checkable/checked kartu pada accessibility tree sebelum menguji keadaan berikutnya. `waitForIdleSync` saja tidak menjamin frame Compose sudah diterbitkan; batas tunggu menambah paling lama 5 detik hanya jika keadaan yang ditunggu tidak muncul.
- Periksa piksel gambar yang tidak tertutup saat toast tampil, lalu bounds penuh setelah toast hilang. Biayanya adalah bukti selama overlay memakai sampel gambar statis; kesamaan bounds penuh tetap diperiksa sebelum/sesudahnya.
- Gunakan kembali satu review yang sudah selesai; koreksi lanjutan dibuktikan dengan regresi, bukan review duplikat. Batasnya: tidak ada review independen kedua atas delta kartu terakhir.
