# Popup Proses Pemasangan Wallpaper SukiWalls

Status: Disetujui pengguna pada 6 Desember 2026: "ya langsung saja terapkan".

## Tujuan

Memberi umpan balik pemasangan wallpaper yang terasa seperti proses membuat
gambar: popup vertikal 9:16, wallpaper dengan efek blur dan cahaya bergerak,
teks proses yang jelas, lalu kembali otomatis ke Home setelah berhasil.

## Pendekatan

1. **Popup modal di atas halaman pilih layar — rekomendasi editor.** Pilihan
   Kunci/Beranda tetap tersimpan, wallpaper terpilih menjadi fokus, dan kegagalan
   dapat dicoba lagi tanpa mengulang pemilihan. Paling sesuai dengan permintaan.
2. **Halaman loading penuh.** Memberi ruang lebih luas, tetapi menghilangkan
   konteks halaman pilih layar dan tidak memberi kesan popup yang diminta.

Pendekatan popup modal dan detail visual di bawah telah disetujui pengguna.

## Alur dan Tampilan

- Popup baru muncul setelah pengguna menekan **Pasang wallpaper**; pemilihan
  kartu Kunci/Beranda tetap bekerja seperti sekarang.
- Popup menggunakan kartu bersudut membulat dengan rasio 9:16, di tengah layar
  yang diredupkan. Ukuran mengikuti ruang aman layar, termasuk saat landscape.
  Teks harus tetap terbaca pada font besar; konten dapat digulir bila perlu.
- Wallpaper terpilih menjadi latar di dalam kartu. Saat proses berjalan,
  tampilkan blur lembut, cahaya/shimmer bergerak, dan indikator tak tentu.
  Teks dan indikator berada pada lapisan terpisah agar tetap tajam dan kontras.
- Teks mengikuti kejadian proses yang tersedia, misalnya **Menyiapkan gambar…**
  selama pemuatan sumber, lalu **Memasang ke layar kunci dan beranda…** saat
  pemasangan; sebutkan layar sesuai pilihan pengguna. Jangan menampilkan
  persentase atau mengklaim proses AI/generasi gambar.
- Sukses hanya muncul setelah pemasangan sungguhan berhasil: blur menghilang,
  ikon centang dan **Wallpaper berhasil dipasang** muncul sekitar 900 ms,
  kemudian popup ditutup dan navigasi kembali ke tab Home aplikasi SukiWalls.
  Tidak perlu menekan tombol Selesai. Home yang dimaksud bukan launcher Android.
- Jika proses gagal, popup menampilkan **Wallpaper belum terpasang** dengan
  tombol **Coba lagi** dan **Kembali**. Coba lagi memakai gambar dan target
  yang sama; Kembali menutup popup menuju halaman pilih layar. Tidak otomatis
  kembali ke Home saat error.
- Selama pemasangan berjalan, tombol Back dan ketukan di luar popup tidak
  menutup proses. Ketukan berulang tidak boleh memasang wallpaper dua kali.

## Integrasi dan Batasan

- Gunakan Jetpack Compose dan tema Material 3/Monet yang sudah ada.
- Perluas state proses pada controller yang sekarang memiliki READY, APPLYING,
  SUCCESS, dan ERROR; pisahkan tahap pemuatan gambar dan pemasangan sesuai
  callback nyata. Efek dekoratif tidak menentukan status berhasil.
- Navigasi setelah sukses diberikan melalui callback khusus dari PreviewScreen
  ke SukiMainApp, sekali per hasil sukses. Pertahankan query, filter, dan posisi
  galeri Home yang sudah disimpan.
- Pertahankan pencegahan operasi ganda, penanganan pembatalan coroutine, dan
  aturan pemulihan state: pembuatan ulang layar tidak otomatis mengulang
  pemasangan. Pengguna harus mengonfirmasi lagi jika proses terinterupsi.
- Blur harus memiliki fallback ringan pada Android yang tidak mendukung blur
  Compose. Hormati pengaturan animasi sistem, batasi efek pada area kartu,
  dan umumkan perubahan status yang penting melalui aksesibilitas.
- Gambar asli tetap menjadi satu-satunya isi wallpaper yang dipasang. Jam,
  ikon, blur, shimmer, dan teks loading hanya bagian dari UI SukiWalls.
- Penghapusan file milik pengguna, perubahan README yang sudah ada, screenshot,
  kredit LuminaWalls, serta fitur simpan ke galeri tetap dipertahankan.
- Kerjakan di main sesuai preferensi pengguna. Dokumen ini tidak mengotorisasi
  commit/push perubahan lain atau mengubah wallpaper perangkat untuk pengujian.

## Verifikasi Implementasi

- Unit test: tahapan pemuatan/pemasangan, sukses, error dan retry, target
  Kunci/Beranda/keduanya, operasi ganda, pembatalan, serta pemulihan state.
- Pemeriksaan UI: popup 9:16 dalam ruang aman, teks font besar/landscape,
  hasil berhasil hanya setelah operasi nyata selesai, dan kembali ke Home
  sekali setelah jeda sukses. Gunakan operasi palsu untuk pemeriksaan UI.
- Jalankan unit test, build debug, dan lint yang relevan; jangan memasang
  wallpaper pada perangkat pengguna sebagai bagian dari pengujian otomatis.
