# Preview 9:16 dan pilihan dua layar

Status: disetujui pengguna dengan “ya sudah cocok,langsung saja”; implementasi dan koreksi ketuk kartu selesai diverifikasi pada checkout yang sama. Hasil serta batas pengujian ada di [laporan verifikasi](../verification/2026-12-06-preview-9x16-dual-target.md).

## Tujuan dan batas perubahan

Mengikuti koreksi terbaru pengguna: preview wallpaper berasio 9:16, memiliki jarak dari sisi layar dan notch, memuat nama serta author di dalam gambar, dan memakai toolbar Jam/Warna/Bayangan/Simpan yang lebih kecil. Selesai membuka halaman baru yang memperlihatkan preview layar kunci dan beranda secara bersamaan. Kedua kartu dipilih dengan mengetuk preview secara langsung, tanpa checkbox atau ikon centang. Feedback simpan memakai toast custom.

Permintaan ini menggantikan keputusan sebelumnya untuk memenuhi hampir seluruh lebar/tinggi layar dan memakai sheet tiga pilihan tujuan. Swipe tetap mengganti wallpaper. Tombol kembali, informasi simulasi, Selesai, dan pemilih Kunci/Beranda tetap berada di dalam preview utama.

## Pendekatan yang diusulkan

Gunakan komponen Compose dan controller yang sudah ada. Preview utama menjadi kartu 9:16 di dalam area aman sistem; alur penerapan mengganti sheet dengan halaman khusus di dalam alur PreviewScreen, sehingga callback navigasi publik tetap kompatibel.

Mempertahankan gambar yang membentang mengikuti ruang bertentangan dengan rasio dan jarak yang diminta. Mempertahankan sheet tiga pilihan tidak menampilkan kedua hasil sebagai layar pilihan tersendiri. Menambah alur navigasi global tidak diperlukan untuk perubahan lokal ini.

## Preview utama

- Kartu membulat berasio lebar:tinggi 9:16, terpusat dengan margin awal 16dp dan seluruh kartu berada di area aman status bar, cutout, dan navigation bar. Ukuran menyesuaikan ruang tanpa meregangkan rasio.
- Kembali, Info, dan Selesai berada di bagian atas gambar. Nama wallpaper serta author berada di bagian bawah gambar, di atas pemilih Kunci/Beranda, dengan latar/gradasi yang menjaga keterbacaan.
- Swipe horizontal, posisi koleksi, dan akses sebelumnya/berikutnya tetap tersedia. Metadata mengikuti wallpaper yang sudah selesai dipilih pager.
- Toolbar bawah tetap berisi empat aksi: Jam, Warna, Bayangan, Simpan. Kurangi padding, ukuran ikon, dan tinggi visual; area sentuh tetap minimal 48dp. Sasaran tinggi pada ukuran teks normal sekitar 56–64dp.
- Pada landscape gunakan adaptasi dua kolom yang sudah ada; pada teks besar atau ruang pendek sediakan scrolling agar rasio dan kontrol terbaca tetap terjaga.

Sketsa (proporsi teks hanya ilustrasi):

```text
       area aman / jarak atas
    ┌──────────────────────┐
    │ ‹     Info   Selesai │
    │                      │
    │    wallpaper 9:16    │
    │     simulasi jam     │
    │                      │
    │ Nama wallpaper       │
    │ oleh Author          │
    │   Kunci | Beranda    │
    └──────────────────────┘
           ‹  2/10  ›
      Jam Warna Bayangan Simpan
```

## Halaman penerapan

- Selesai menangkap wallpaper yang aktif lalu membuka halaman baru berisi dua kartu 9:16 berdampingan: Layar kunci dan Beranda. Kedua kartu memakai wallpaper yang sama, dengan simulasi sesuai modenya.
- Masing-masing kartu adalah area klik independen; mengetuk gambar atau label memilih/membatalkan layar itu. Tidak ada checkbox atau ikon centang. Bingkai lebih tebal dan warna latar menandai kartu terpilih; aksesibilitas mengumumkan status dipilih. Pembukaan pertama tetap memilih kedua layar. Pilihan lokal dipertahankan saat rekreasi.
- Kunci saja memetakan ke LOCK, Beranda saja ke HOME, dan keduanya ke BOTH. Jika tidak ada pilihan, tombol Terapkan nonaktif dengan petunjuk untuk mengetuk minimal satu preview.
- Tombol Terapkan adalah satu-satunya pemicu operasi sistem. Kembali membatalkan halaman pilihan dan kembali ke wallpaper/draft yang sama. Selama proses, cegah tap berulang dan keluar; pertahankan feedback gagal/coba lagi serta pemulihan tanpa menjalankan ulang operasi otomatis.
- Penjelasan bahwa jam, warna, bayangan, dan ikon adalah simulasi tetap tersedia. Penerapan hanya menggunakan gambar wallpaper.

```text
  ‹ Pilih layar
  ┌────────────┐  ┌────────────┐
  │  preview   │  │  preview   │
  │   kunci    │  │  beranda   │
  └────────────┘  └────────────┘
     Kunci           Beranda
  ketuk kartu untuk memilih / membatalkan

           [ Terapkan ]
```

## Feedback simpan

- Hilangkan kartu feedback permanen di bawah preview. Gunakan toast custom sementara di dalam aplikasi, di atas toolbar dan di dalam area aman.
- Proses tetap terlihat lewat keadaan ikon/tombol Simpan; toast sukses baru muncul setelah file benar-benar dipublikasikan. Toast tidak menggeser atau mengecilkan preview.
- Kegagalan tetap memberi toast yang jelas dan jalan mencoba lagi; izin permanen tetap menyediakan akses pengaturan. Retry selalu merujuk wallpaper yang gagal disimpan, bukan wallpaper yang kemudian digeser.
- Pertahankan ekspor byte gambar asli, izin yang diperlukan, pencegahan simpan ganda, dan jaminan tidak mengulang ekspor ketika layar direkreasi. Tidak ada permintaan untuk membuka galeri otomatis.

## Yang dipertahankan dan verifikasi

Tetap gunakan dependencies, katalog/API, pencarian/kategori, lima jam, warna, bayangan, draft/restoration, dan credits About yang ada. Tidak ada blur, crop, migrasi arsitektur, atau perubahan Setup/Spotlight. Semua perubahan tetap tanpa commit, push, PR, atau merge pada feat/ui-motion-offline.

Sesudah desain disetujui, perbarui rencana dan regresi: rasio 9:16 serta jarak dari inset sistem, metadata di dalam gambar, toolbar ringkas yang tetap dapat diakses, toast tanpa perubahan layout, dua preview hadir bersama, seluruh kombinasi pilihan termasuk kosong, capture wallpaper, dan tidak ada replay. Pertahankan cakupan retry/clock pada viewport pendek dari review sebelumnya. Jalankan JVM, build aplikasi/test, lint, serta pemeriksaan layout light/dark, landscape, dan teks 200%. Verifikasi dengan callback simulasi; jangan menyimpan gambar, menerapkan wallpaper, atau menulis ulang DataStore pada perangkat.

Koreksi lanjutan pengguna: “daripada ada tombol centangnya lebih baik preview beranda dan kunci layarnya itu on-click jadi tidak ada tombol centangnya”. Perubahan lokal ini melanjutkan izin implementasi langsung. Gunakan kartu yang sudah ada sebagai tombol pilihan dengan state terpilih dan bingkai/latar; baris checkbox terpisah bertentangan dengan koreksi ini. Pertahankan akses retry gambar sebagai aksi tersendiri, bukan bagian dekorasi yang disembunyikan.

Bukti akhir revisi ini memakai `cards-verified-build.log` dan `cards-verified-device.log`: build berhasil, 90 unit test dan 12 kasus perangkat lulus. Log review-fix lama `immersive-review-green-build-lint-2.log` tidak digunakan sebagai pengganti hasil akhir ini. Audit akhir memastikan preferensi, wallpaper, dan pengaturan perangkat tetap sesuai baseline.
