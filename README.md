<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.0+-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white&labelColor=222" alt="Kotlin">
  <img src="https://img.shields.io/badge/Android-Jetpack%20Compose-3DDC84?style=for-the-badge&logo=android&logoColor=white&labelColor=222" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Material%203-Monet-0B57D0?style=for-the-badge&logo=materialdesign&logoColor=white&labelColor=222" alt="Material 3">
  <a href="https://github.com/gdgocwidyatama/MobileDev"><img src="https://img.shields.io/badge/Submission-Portal-137333?style=for-the-badge&logo=github&logoColor=white&labelColor=222" alt="Submission Portal"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue?style=for-the-badge&logo=opensourceinitiative&logoColor=white&labelColor=222" alt="License: MIT"></a>
</p>

# LuminaWalls - Starter Template Peserta

**LuminaWalls** adalah proyek aplikasi wallpaper Android modern berbasis **Jetpack Compose** dan **Material 3 Design**, yang dirancang khusus sebagai materi pembelajaran hands-on **Google Developer Group (GDG) On Campus Widyatama University**.

Template ini menyediakan kerangka awal (*starter template*) dengan prinsip *true blank canvas*: peserta dipandu merakit aplikasi dari nol, memahami arsitektur deklaratif, memasang dependensi secara inkremental, hingga merilis file APK produksi.

> [!NOTE]
> **Starter Template Study Jam**: Repositori ini berisi cabang kerja (*branch*) modular dari Sesi 1 sampai Sesi 5. Kamu dapat menggunakan repositori ini untuk mengikuti jalannya workshop atau sebagai batu loncatan membangun proyek Capstone portofolio kamu.

---

## Fitur Utama Aplikasi

- **Modern Jetpack Compose UI**: Dibangun 100% menggunakan Compose deklaratif tanpa XML View konvensional.
- **Edge-to-Edge Experience**: Memanfaatkan `enableEdgeToEdge()` untuk tampilan penuh yang menyatu mulus dengan status bar dan navigation bar sistem.
- **Material 3 & Monet Theming**: Mendukung Dynamic Color Android 12+, tipografi semantik, serta mode Gelap, Terang, dan Otomatis Sistem.
- **Onboarding Setup Wizard**: Empat langkah Welcome → Appearance → Try your lockscreen → Ready, transisi tema, dan playground lima gaya jam dengan wallpaper bawaan. Setup dapat diulang dari Settings.
- **Spotlight Carousel**: Maksimal lima wallpaper unik dari kategori yang beragam, otomatis maju setiap 3 detik, swipe/panah, tombol jeda, parallax ringan, indikator posisi, dan pilihan yang dipertahankan saat kembali dari preview. Timer berhenti saat disentuh, keluar dari layar, atau aplikasi berada di latar belakang.
- **2-Column Stacking Card Gallery**: Galeri wallpaper dinamis dengan efek Scrim Gradient, chip kategori, dan kartu konten adaptif.
- **Preferences Persistence**: Tema, status onboarding, dan gaya awal jam preview disimpan menggunakan **Jetpack DataStore Preferences**. Gaya jam ini hanya mengubah preview SukiWalls; jam layar kunci Android tetap mengikuti sistem.
- **Preview 9:16**: Kartu wallpaper berasio 9:16 memiliki margin dari tepi layar dan area notch, serta bisa digeser untuk berganti gambar. Tombol kembali, Info, Selesai, nama wallpaper, author, dan kapsul Kunci/Beranda berada di dalam preview; navigasi serta toolbar ringkas Jam/Warna/Bayangan/Simpan ada di bawahnya. Lima gaya jam, warna, dan bayangan pratinjau mengikuti tema aplikasi dan Dynamic Color. Kontrol tetap dapat digulir pada layar pendek atau teks besar.
- **Pilihan Layar Terpisah**: Selesai membuka halaman dengan preview Kunci dan Beranda berdampingan. Ketuk langsung masing-masing kartu untuk memilih atau membatalkannya, tanpa checkbox; bingkai dan warna kartu menunjukkan pilihan. Tombol Terapkan aktif setelah minimal satu layar dipilih. Hanya konfirmasi ini yang menjalankan penerapan wallpaper.
- **Simpan ke Galeri**: Simpan gambar sumber ke `Pictures/SukiWalls/` dengan format/resolusi asli, indikator proses pada Simpan, dan toast sementara dengan retry atau aksi Buka. Toast tidak menggeser preview. Jam, warna, ikon, dan bayangan simulasi tidak masuk gambar yang disimpan atau diterapkan.
- **About & Community**: Branding SukiWalls dengan `based by LuminaWalls`, cerita Study Jam bersama GDGoC Widyatama, satu kartu besar “The people behind it” untuk [Dimas Dwi Ariyanto (@pavelc4)](https://github.com/pavelc4) sebagai **Speaker On Study Jam Mobile Apps Development GDGoC Widyatama** dan pemberi prototipe tugas LuminaWalls, serta contributor dinamis. Kartu [Gustyx-Power](https://github.com/Gustyx-Power) sebagai **Member Contributor** berada di bawahnya; kredit lokal tetap tersedia offline.
- **Floating Navigation Bar**: Navigasi bawah melayang yang modern dengan animasi seleksi tab.
- **Native Wallpaper Manager**: Ketuk preview Layar Utama (*Home Screen*), Layar Kunci (*Lock Screen*), atau keduanya pada halaman pilihan layar, lalu konfirmasi dengan **Pasang wallpaper**. Halaman menampilkan proses, keberhasilan, dan retry saat gagal; memilih target saja belum memasang gambar.
- **Remote API & Asynchronous Image Loading**: Integrasi REST API Cloudflare Worker dan caching gambar berkecepatan tinggi dengan Coil.
- **Production-Ready R8 Build**: Konfigurasi optimasi kompilasi APK rilis dengan ProGuard/R8 code shrinking dan resource shrinking.

### REST API panitia — Sesi 5

SukiWalls menggunakan API wajib dari [materi Sesi 5](https://doc-mobiledev.pages.dev/sesi-5/): `GET https://lumiwalls.pavelc4.workers.dev/wallpapers`. Respons dibaca dari objek `items`, dengan dukungan `nextCursor` jika katalog dipaginasi. Wallpaper panitia tampil lebih dulu, lalu seluruh 32 entri koleksi awal; ID yang sama hanya muncul sekali. Pencarian dan chip kategori bekerja pada katalog gabungan.

Home memakai `thumbUrl`, preview memakai `imageUrl`, dan penerapan/penyimpanan memakai `downloadUrl`. API dan Coil berbagi OkHttp client dengan timeout koneksi/baca 15 detik serta penanganan DNS dari panitia yang hanya berlaku untuk host LumiWalls. Host gambar lain tetap memakai DNS sistem.

Katalog API terakhir disimpan ke file aplikasi dan digunakan kembali saat offline. Gambar bawaan selalu tersedia; gambar jaringan bergantung pada cache Coil yang masih tersedia. Menyimpan metadata katalog tidak mengunduh seluruh gambar, dan tersimpannya thumbnail tidak menjamin URL preview atau download sudah tersimpan.

Gambar yang gagal menampilkan pesan sesuai konektivitas dan tombol retry per gambar; avatar memakai inisial lokal. Saat koneksi kembali, gambar gagal yang sedang tampil dicoba ulang sekali, sementara gambar yang berhasil tetap ditampilkan. Refresh di Home memperbarui metadata dan mengulang gambar gagal tanpa menghapus pencarian atau kategori aktif. Preview mempertahankan wallpaper pilihan saat gaya jam berubah. Penerapan tetap memuat sumber gambar asli dan hanya menyatakan berhasil setelah Android menerima wallpaper tersebut.

Tes parser, pagination, pembatalan request, cache, repository, pencarian, pemilihan preview, dan penanganan hasil penerapan wallpaper dapat dijalankan dengan `./gradlew :app:testDebugUnitTest` (Windows: `.\gradlew.bat :app:testDebugUnitTest`). Rincian implementasi dan verifikasi ada di [rencana integrasi](doc/plans/2026-12-05-gdgoc-rest-api.md).

Perilaku retry, pilihan Spotlight, default gaya jam, dan penggabungan contributor juga memiliki unit test. Desain terbaru ada di [desain setup, Spotlight, About, dan gambar offline](doc/design/2026-12-05-ui-motion-offline.md); hasil build dan pemeriksaan perangkat dicatat di [laporan verifikasi](doc/verification/2026-12-05-ui-motion-offline.md).

Revisi terbaru mengikuti [desain preview 9:16 dan dua layar](doc/design/2026-12-06-preview-9x16-dual-target.md), menggantikan ukuran immersive dan sheet pada [desain One UI dan galeri](doc/design/2026-12-06-oneui-preview-gallery.md). Alur konfirmasi tetap mempertahankan jaminan [Studio Material](doc/design/2026-12-06-material-preview-studio.md). Penyimpanan galeri terpisah dari cache gambar: gambar jaringan diunduh dari sumber asli saat diperlukan, dibatasi 64 MiB per ekspor, dan file sementara dibersihkan. Izin tulis penyimpanan hanya diminta pada Android 8/9; perangkat lebih baru memakai MediaStore tanpa izin baca koleksi galeri. Jika izin ditolak permanen, tersedia **Buka pengaturan** dan petunjuk mengizinkan Penyimpanan; setelah kembali, pengguna menekan **Coba lagi** untuk menyimpan wallpaper yang sebelumnya dipilih. Jika toast error sudah hilang, tekan Simpan pada wallpaper tersebut untuk membuka kembali aksi pemulihannya.

Hasil pengujian ketukan kartu, aksesibilitas, toast, dan audit perangkat dicatat dalam [laporan verifikasi preview terbaru](doc/verification/2026-12-06-preview-9x16-dual-target.md).

---

## Pratinjau Layar Aplikasi

Screenshot di bawah berasal dari versi sebelumnya; alur setup terbaru memiliki playground jam pada langkah 3 dan halaman Ready pada langkah 4. Bukti tampilan terbaru tersedia dalam laporan verifikasi.

| Setup Wizard (Langkah 1) | Pilih Tema Monet (Langkah 2) | Setup Selesai (Langkah 4) |
| :---: | :---: | :---: |
| ![Setup Welcome](doc/asset/setup-welcome.jpg) | ![Setup Theme](doc/asset/setup-theme.jpg) | ![Setup Complete](doc/asset/setup-complete.jpg) |

| Galeri Utama (Home) | Pratinjau Wallpaper | Pasang Wallpaper (Dialog) |
| :---: | :---: | :---: |
| ![Home Gallery](doc/asset/home.jpg) | ![Wallpaper Preview](doc/asset/preview.jpg) | ![Apply Wallpaper Dialog](doc/asset/apply-dialog.jpg) |

| Pengaturan Aplikasi (Settings) | Tim GDGoC & Kontributor (About) |
| :---: | :---: |
| ![Settings Screen](doc/asset/settings.jpg) | ![About Screen](doc/asset/about.jpg) |

---

## Persyaratan Lingkungan Pengembangan

Sebelum mulai, pastikan perangkat laptop kamu telah terpasang perlengkapan berikut:

- **Android Studio**: Versi yang mendukung Android Gradle Plugin `9.5.3`.
- **JDK**: Java Development Kit 17 atau 21.
- **Android SDK**:
  - `compileSdk`: 37.1 (API 37, minor API level 1)
  - `targetSdk`: 36
  - `minSdk`: 26 (Android 8.0 Oreo ke atas)
- **Device Uji**: Smartphone Android fisik (sangat disarankan) atau Android Emulator dengan API level 26+.

---

## Cara Memulai (Quick Start)

### 1. Fork & Clone Repositori

Fork repositori ini ke akun GitHub pribadimu, lalu clone ke komputer lokal:

```bash
git clone https://github.com/<username-kamu>/MobileDev.git
cd MobileDev
```

### 2. Buka di Android Studio

1. Buka **Android Studio**.
2. Pilih menu **Open** dan arahkan ke folder proyek `MobileDev`.
3. Tunggu proses **Gradle Sync** selesai secara otomatis.

### 3. Hubungkan HP Fisik & Jalankan Aplikasi

1. Aktifkan **Developer Options** dan **USB Debugging** pada smartphone Android kamu.
2. Sambungkan smartphone ke laptop via kabel data atau Wireless Debugging.
3. Pastikan perangkat terdeteksi di toolbar atas Android Studio.
4. Klik tombol hijau **Run 'app'** (`Shift + F10`).

### 4. Build Debug APK dari Windows

Buka terminal di folder proyek, lalu jalankan:

```powershell
.\build-debug.bat
```

Script menjalankan Gradle `:app:assembleDebug` melalui `build-debug.ps1`. Build ini tidak membutuhkan HP, emulator, maupun ADB. JDK dan Android SDK tetap harus terpasang seperti pada persyaratan di atas. APK hasil build berada di `app\build\outputs\apk\debug\app-debug.apk`.

Opsi lain yang tersedia:

```powershell
.\build-debug.bat -Clean                 # Bersihkan hasil lama sebelum build
.\build-debug.bat -Install               # Build, install ke perangkat ADB, lalu buka aplikasi
.\build-debug.bat -Device SERIAL         # Pilih perangkat jika ada lebih dari satu
.\build-debug.bat -MuMu                  # Hubungkan MuMuPlayer, build, lalu install
.\build-debug.bat -Install -SkipLaunch   # Install tanpa membuka aplikasi
.\build-debug.bat -Help                  # Lihat semua opsi
```

`-Install` bisa memakai perangkat USB, emulator, atau HP yang sudah terhubung lewat Wi-Fi. Script mencari ADB dari SDK di `local.properties`, `ANDROID_HOME`, `ANDROID_SDK_ROOT`, lokasi SDK standar Windows, atau `PATH`. Opsi `-MuMu` juga mendukung lokasi ADB MuMu pada script sebelumnya. Jika beberapa perangkat tersedia, tentukan target dengan `-Device`.

### 5. Wireless Debugging Tanpa Kabel (Android 11+)

HP **Android 11 ke atas** mendukung pairing ADB melalui Wi-Fi tanpa pernah terhubung lewat USB. Pastikan HP dan laptop terhubung ke **jaringan Wi-Fi yang sama** dan **Android SDK Platform-tools** sudah diperbarui lewat SDK Manager di Android Studio.

1. Aktifkan **Developer options / Opsi pengembang** di HP, biasanya dengan mengetuk **Build number / Nomor bentukan** tujuh kali pada informasi perangkat.
2. Buka **Developer options > Wireless debugging / Debugging nirkabel**, aktifkan, lalu izinkan untuk jaringan tersebut.
3. Catat **IP address & port** pada halaman utama Wireless debugging. Ini adalah **alamat koneksi**, misalnya `192.168.1.10:40123`.
4. Pilih **Pair device with pairing code / Pasangkan perangkat dengan kode penyambungan**. Biarkan dialog terbuka dan catat alamat pairing serta kode enam digit. **Port pairing berbeda dari port koneksi**, misalnya `192.168.1.10:37123`.
5. Jalankan perintah berikut, ganti kedua alamat sesuai yang ditampilkan HP:

   ```powershell
   .\build-debug.bat -Pair 192.168.1.10:37123 -Connect 192.168.1.10:40123
   ```

6. Ketik kode pairing dari HP saat prompt ADB memintanya. Setelah pairing dan koneksi berhasil, script membuat APK, menginstall, lalu membuka aplikasi di HP.

Untuk build dan install berikutnya, cukup gunakan alamat koneksi saat ini:

```powershell
.\build-debug.bat -Connect 192.168.1.10:40123
```

Pairing biasanya cukup sekali selama laptop masih tercantum di **Paired devices**. IP atau port koneksi bisa berubah ketika Wireless debugging dinyalakan ulang atau jaringan berganti, jadi cek kembali halaman utama jika gagal tersambung. Jika jaringan kampus/kantor memblokir komunikasi antarperangkat, coba jaringan Wi-Fi lain yang mengizinkannya.

Sesudah terhubung, HP juga tersedia sebagai target **Run/Debug** di Android Studio untuk breakpoint dan Logcat. Alternatif pairing melalui Android Studio: pilih **Pair Devices Using Wi-Fi** pada daftar perangkat, lalu gunakan QR code atau pairing code.

Pada **Android 10 ke bawah**, cara ADB Wi-Fi standar membutuhkan koneksi USB untuk aktivasi awal. Jika tidak memiliki kabel, kamu tetap bisa membuat APK dengan `build-debug.bat`, mengirimkannya ke HP, lalu memasangnya secara manual; cara ini tidak menyediakan sesi debugging ADB.

Referensi: [panduan resmi Android tentang koneksi ADB melalui Wi-Fi](https://developer.android.com/tools/adb#connect-to-a-device-over-wi-fi).

---

## Pengumpulan Capstone Project (Submission)

Setelah menyelesaikan seluruh sesi dan mempersonalisasi aplikasimu:

1. Pastikan seluruh commit terakhir sudah kamu push ke branch `main` repositori fork pribadimu.
2. Kunjungi repositori portal pengumpulan: **[MobileDev](https://github.com/gdgocwidyatama/MobileDev)**.
3. Buka **Pull Request** sesuai instruksi pada [Panduan Pengumpulan Capstone](https://github.com/gdgocwidyatama/MobileDev/blob/main/doc/SUBMISSION_GUIDE.md).
4. Masukkan URL submodule proyekmu dan lengkapi format formulir PR.

---

## Kredit & Pengajar

- **Instruktur & Pengembang**: [Dimas Dwi Ariyanto](https://github.com/pavelc4) - *Tech Team Mobile Development*
- **Penyelenggara**: [Google Developer Group (GDG) On Campus Widyatama University](https://github.com/gdgocwidyatama)

---

## Lisensi

Proyek starter template ini didistribusikan di bawah lisensi terbuka [MIT License](LICENSE). Kamu bebas memodifikasi dan mengembangkan kode ini untuk keperluan Pribadi Atau Komersial.
