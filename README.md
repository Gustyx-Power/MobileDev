<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.3.20-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white&labelColor=222" alt="Kotlin 2.3.20">
  <img src="https://img.shields.io/badge/Android-Jetpack%20Compose-3DDC84?style=for-the-badge&logo=android&logoColor=white&labelColor=222" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Material%203-Monet-0B57D0?style=for-the-badge&logo=materialdesign&logoColor=white&labelColor=222" alt="Material 3">
  <a href="https://github.com/Gustyx-Power/MobileDev"><img src="https://img.shields.io/badge/SukiWalls-GitHub-137333?style=for-the-badge&logo=github&logoColor=white&labelColor=222" alt="Repositori SukiWalls"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue?style=for-the-badge&logo=opensourceinitiative&logoColor=white&labelColor=222" alt="License: MIT"></a>
</p>

# SukiWalls

**SukiWalls** adalah aplikasi wallpaper Android berbasis **Kotlin**, **Jetpack Compose**, dan **Material 3**. Jelajahi koleksi wallpaper, coba tampilannya pada simulasi layar kunci dan beranda, lalu simpan gambar asli atau pasang langsung ke layar pilihanmu.

Proyek ini dikembangkan sebagai capstone **GDGoC Widyatama Study Jam Mobile Apps Development**, dengan tema yang bisa disesuaikan, playground jam, dan dukungan katalog offline.

> **based by LuminaWalls** — SukiWalls dikembangkan dari prototipe pembelajaran LuminaWalls yang diberikan oleh **Dimas Dwi Ariyanto (@pavelc4)** dalam Study Jam GDGoC Widyatama.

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
- **Pilihan Layar Terpisah**: Selesai membuka halaman dengan preview Kunci dan Beranda berdampingan. Ketuk langsung masing-masing kartu untuk memilih atau membatalkannya, tanpa checkbox; bingkai dan warna kartu menunjukkan pilihan. Tombol **Pasang wallpaper** aktif setelah minimal satu layar dipilih. Hanya konfirmasi ini yang menjalankan penerapan wallpaper.
- **Simpan ke Galeri**: Simpan gambar sumber ke `Pictures/SukiWalls/` dengan format/resolusi asli, indikator proses pada Simpan, dan toast sementara dengan retry atau aksi Buka. Toast tidak menggeser preview. Jam, warna, ikon, dan bayangan simulasi tidak masuk gambar yang disimpan atau diterapkan.
- **About & Community**: Halaman About memuat identitas SukiWalls, kredit `based by LuminaWalls`, cerita Study Jam GDGoC Widyatama, dan bagian “The people behind it”. Kredit pengajar dan Member Contributor tetap tersedia offline, dilengkapi contributor dari GitHub.
- **Floating Navigation Bar**: Navigasi bawah melayang yang modern dengan animasi seleksi tab.
- **Native Wallpaper Manager**: Ketuk preview Layar Utama (*Home Screen*), Layar Kunci (*Lock Screen*), atau keduanya pada halaman pilihan layar, lalu konfirmasi dengan **Pasang wallpaper**. Popup **9:16** menampilkan wallpaper blur, animasi loading, dan status persiapan/pemasangan. Setelah berhasil, aplikasi otomatis kembali ke **Home**; jika gagal, tersedia **Coba lagi**. Memilih target saja belum memasang gambar.
- **Remote API & Asynchronous Image Loading**: Integrasi REST API Cloudflare Worker dan caching gambar berkecepatan tinggi dengan Coil.
- **Build Rilis dengan R8**: Optimasi APK rilis melalui code shrinking dan resource shrinking.

> Jam, warna jam, bayangan, dan ikon launcher pada preview adalah simulasi SukiWalls. Penyimpanan dan pemasangan hanya memakai gambar wallpaper asli; tampilan jam layar kunci Android tetap diatur oleh sistem.

### Katalog Wallpaper & Mode Offline

SukiWalls mengintegrasikan REST API dari [materi Study Jam Sesi 5](https://doc-mobiledev.pages.dev/sesi-5/): `GET https://lumiwalls.pavelc4.workers.dev/wallpapers`. Katalog API digabung dengan koleksi bawaan tanpa menduplikasi ID. Pencarian dan chip kategori bekerja pada katalog gabungan.

Home memakai `thumbUrl`, preview memakai `imageUrl`, dan penerapan/penyimpanan memakai `downloadUrl`. API dan Coil berbagi OkHttp client dengan timeout koneksi/baca 15 detik serta penanganan DNS dari panitia yang hanya berlaku untuk host LumiWalls. Host gambar lain tetap memakai DNS sistem.

Katalog API terakhir disimpan ke file aplikasi dan digunakan kembali saat offline. Gambar bawaan selalu tersedia; gambar jaringan bergantung pada cache Coil yang masih tersedia. Menyimpan metadata katalog tidak mengunduh seluruh gambar, dan tersimpannya thumbnail tidak menjamin URL preview atau download sudah tersimpan.

Gambar yang gagal menampilkan pesan sesuai konektivitas dan tombol retry per gambar; avatar memakai inisial lokal. Saat koneksi kembali, gambar gagal yang sedang tampil dicoba ulang sekali, sementara gambar yang berhasil tetap ditampilkan. Refresh di Home memperbarui metadata dan mengulang gambar gagal tanpa menghapus pencarian atau kategori aktif. Preview mempertahankan wallpaper pilihan saat gaya jam berubah. Penerapan tetap memuat sumber gambar asli dan hanya menyatakan berhasil setelah Android menerima wallpaper tersebut.

Penyimpanan galeri terpisah dari cache gambar: gambar jaringan diunduh dari sumber asli saat diperlukan, dibatasi 64 MiB per ekspor, dan file sementara dibersihkan. Izin tulis penyimpanan hanya diminta pada Android 8/9; perangkat lebih baru memakai MediaStore tanpa izin baca koleksi galeri. Jika izin ditolak permanen, tersedia **Buka pengaturan** dan petunjuk mengizinkan Penyimpanan; setelah kembali, pengguna menekan **Coba lagi** untuk menyimpan wallpaper yang sebelumnya dipilih. Jika toast error sudah hilang, tekan Simpan pada wallpaper tersebut untuk membuka kembali aksi pemulihannya.

---

## Alur Kerja Aplikasi

Diagram berikut mendokumentasikan alur SukiWalls berdasarkan perilaku aplikasi saat ini. Sumber diagram tersedia di [`doc/diagrams`](doc/diagrams/), sedangkan SVG UML disimpan lokal agar dapat dibaca tanpa layanan gambar eksternal.

### UML Use Case

Use case menunjukkan interaksi Pengguna dengan katalog, preview, penyimpanan, pemasangan wallpaper, Settings, About, serta layanan pendukung API, penyedia gambar, Android, dan GitHub.

<p align="center">
  <img src="doc/assets/diagrams/use-case.svg" alt="UML use case SukiWalls dengan Pengguna, API LumiWalls, layanan Android, penyedia gambar, dan GitHub API" width="900">
</p>

### UML Activity — Alur Utama

Activity diagram utama mencakup pemeriksaan setup, pembacaan cache dan refresh API, Home, pencarian, preview, penyimpanan gambar asli, pemasangan wallpaper, Settings, dan About.

<p align="center">
  <img src="doc/assets/diagrams/activity-main.svg" alt="UML activity alur utama SukiWalls dari setup sampai Home, preview, simpan, dan navigasi" width="900">
</p>

### UML Activity — Pemasangan Wallpaper

Activity detail ini menegaskan bahwa pemilihan target belum menerapkan wallpaper. Hanya konfirmasi yang memulai proses; status berpindah dari **PREPARING** ke **INSTALLING**, gagal dapat diulang, dan sukses harus menerima ID positif dari Android sebelum kembali ke Home.

<p align="center">
  <img src="doc/assets/diagrams/activity-apply-wallpaper.svg" alt="UML activity detail pemilihan target dan proses popup pemasangan wallpaper SukiWalls" width="900">
</p>

### Flowchart Aplikasi

Flowchart ringkas berikut menunjukkan jalur utama aplikasi, termasuk fallback cache saat API gagal, penyimpanan ke galeri, dan retry pemasangan wallpaper.

```mermaid
flowchart TD
    Start([Buka SukiWalls]) --> Prefs[Baca preferensi DataStore]
    Prefs --> CatalogStart[Mulai refresh katalog di latar belakang]
    Prefs --> Setup{Setup selesai?}
    Setup -- Tidak --> Wizard[Welcome → Appearance → Lockscreen → Ready]
    Wizard --> SavePrefs[Simpan status setup, tema, dan gaya jam]
    Setup -- Ya --> Home[Home: Spotlight, pencarian, kategori, koleksi]
    SavePrefs --> Home
    CatalogStart --> Catalog[Gunakan katalog bawaan, baca cache, lalu coba API]
    Catalog --> Api{API berhasil?}
    Api -- Ya --> CatalogUpdate[Perbarui Home dengan katalog remote + bawaan]
    Api -- Tidak --> Offline[Home tetap memakai cache atau katalog bawaan + retry]
    CatalogUpdate --> Home
    Offline --> Home
    Home --> Choice{Pilihan pengguna}
    Choice -- Refresh --> Catalog
    Choice -- Settings --> Settings[Ubah tema atau ulangi setup]
    Settings --> Home
    Choice -- About/Kontributor --> About[Tampilkan kredit lokal dan GitHub bila tersedia]
    About --> Home
    Choice -- Pilih wallpaper --> Preview[Preview 9:16]
    Preview --> PreviewChoice{Aksi preview}
    PreviewChoice -- Kustomisasi --> Preview
    PreviewChoice -- Simpan --> Permission{Android 8/9 perlu izin?}
    Permission -- Ya, ditolak --> SaveError[Retry atau buka pengaturan]
    SaveError --> Preview
    Permission -- Ya, diberikan --> Gallery[Simpan sumber asli ke galeri]
    Permission -- Tidak --> Gallery
    Gallery --> Preview
    PreviewChoice -- Pasang --> Targets[Pilih Kunci/Beranda/keduanya]
    Targets --> Selected{Target dipilih?}
    Selected -- Belum --> Targets
    Selected -- Sudah --> Confirm[Konfirmasi Pasang wallpaper]
    Confirm --> Prepare[Popup 9:16: PREPARING + blur]
    Prepare --> Source{Sumber asli tersedia?}
    Source -- Tidak --> ApplyError[ERROR: pertahankan target]
    Source -- Ya --> Install[INSTALLING → WallpaperManager]
    Install --> System{ID wallpaper positif?}
    System -- Tidak --> ApplyError
    System -- Ya --> Success[SUCCESS → tunggu 900 ms]
    Success --> Home
    ApplyError --> Retry{Coba lagi?}
    Retry -- Ya --> Prepare
    Retry -- Tidak --> Targets
    PreviewChoice -- Kembali --> Home

    classDef decision fill:#fff4cc,stroke:#a07800,color:#222;
    class Setup,Api,Choice,PreviewChoice,Permission,Selected,Source,System,Retry decision;
```

Versi sumber flowchart dapat dibuka di [`doc/diagrams/app-flow.mmd`](doc/diagrams/app-flow.mmd).

## Screenshot

Seluruh gambar berikut tersedia di [`doc/assets`](doc/assets). Tampilan versi sebelumnya ditempatkan pada bagian arsip di bawah.

### Setup Awal

| Welcome | Pilihan Tema | Playground Jam | Ready |
| :---: | :---: | :---: | :---: |
| <img src="doc/assets/setup-welcome.jpg" alt="Halaman Welcome SukiWalls" width="180"> | <img src="doc/assets/setup-theme.jpg" alt="Pilihan tema sistem, terang, dan gelap" width="180"> | <img src="doc/assets/setup-char.jpg" alt="Playground lima gaya jam saat setup" width="180"> | <img src="doc/assets/setup-complete.jpg" alt="Halaman Ready setelah setup selesai" width="180"> |

### Beranda & Pengaturan

| Spotlight | Koleksi Wallpaper | Settings |
| :---: | :---: | :---: |
| <img src="doc/assets/home.jpg" alt="Beranda SukiWalls dengan carousel Spotlight" width="220"> | <img src="doc/assets/home-1.jpg" alt="Galeri koleksi wallpaper dua kolom" width="220"> | <img src="doc/assets/settings.jpg" alt="Pengaturan tema dan opsi mengulang setup" width="220"> |

### Preview Layar Kunci & Beranda

| Simulasi Layar Kunci | Simulasi Beranda | Penjelasan Simulasi |
| :---: | :---: | :---: |
| <img src="doc/assets/screen-preview-lock.jpg" alt="Preview wallpaper 9:16 dengan simulasi layar kunci" width="220"> | <img src="doc/assets/screen-preview-launcher.jpg" alt="Preview wallpaper dengan simulasi ikon launcher" width="220"> | <img src="doc/assets/about-preview.jpg" alt="Penjelasan bahwa jam, warna, bayangan, dan ikon hanya simulasi" width="220"> |

### Toolbar Preview

| Gaya Jam | Warna Jam | Simpan Gambar |
| :---: | :---: | :---: |
| <img src="doc/assets/toolbar-clock.jpg" alt="Pilihan lima gaya jam preview SukiWalls" width="220"> | <img src="doc/assets/toolbar-color.jpg" alt="Pilihan warna jam termasuk warna Monet" width="220"> | <img src="doc/assets/toolbar-saveimg.jpg" alt="Notifikasi gambar berhasil disimpan ke Pictures/SukiWalls" width="220"> |

### Pilih Layar & Pasang Wallpaper

Ketuk kartu **Kunci**, **Beranda**, atau keduanya, lalu tekan **Pasang wallpaper**. Setiap kartu bisa dipilih dan dibatalkan secara terpisah; tombol pemasangan nonaktif jika tidak ada layar yang dipilih.

<p align="center">
  <img src="doc/assets/screen-apply-walls.jpg" alt="Halaman pemilihan layar Kunci dan Beranda dengan kartu yang bisa diketuk" width="260">
</p>

Setelah menekan **Pasang wallpaper**, popup **9:16** menampilkan gambar dengan efek blur, animasi loading, dan teks sesuai tahap persiapan atau pemasangan. Setelah berhasil, blur menghilang dan aplikasi otomatis kembali ke **Home**. Jika gagal, pilih **Coba lagi** atau kembali ke pemilihan layar.

<p align="center">
  <img src="doc/assets/screen-load-after-apply-walls.jpg" alt="Popup proses pemasangan wallpaper 9:16 dengan efek blur, indikator loading, dan status memasang ke layar kunci dan beranda" width="260">
</p>

### About & The People Behind It

| Tentang SukiWalls | Pengajar & Member Contributor |
| :---: | :---: |
| <img src="doc/assets/about.jpg" alt="Halaman About SukiWalls dengan kredit based by LuminaWalls dan cerita GDGoC Widyatama" width="240"> | <img src="doc/assets/about-contribut.jpg" alt="Kredit Dimas Dwi Ariyanto dan Gustyx-Power pada The people behind it" width="240"> |

### Arsip Tampilan Sebelumnya

Dua screenshot ini mendokumentasikan tampilan sebelum preview 9:16 dan halaman pemilihan layar yang digunakan sekarang.

| Preview Sebelumnya | Dialog Pemasangan Sebelumnya |
| :---: | :---: |
| <img src="doc/assets/preview.jpg" alt="Arsip tampilan preview wallpaper sebelum pembaruan" width="220"> | <img src="doc/assets/apply-dialog.jpg" alt="Arsip dialog pemasangan sebelum diganti halaman pemilihan layar" width="220"> |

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

### 1. Clone Repositori SukiWalls

Clone proyek ke komputer lokal. Jika ingin berkontribusi melalui fork, ganti URL dengan repositori fork milikmu.

```bash
git clone https://github.com/Gustyx-Power/MobileDev.git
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

SukiWalls dikembangkan dalam rangka Study Jam GDGoC Widyatama. Untuk peserta yang memakai proyek ini sebagai referensi capstone, ikuti alur pengumpulan panitia:

1. Pastikan seluruh commit terakhir sudah kamu push ke branch `main` repositori fork pribadimu.
2. Kunjungi repositori portal pengumpulan: **[MobileDev](https://github.com/gdgocwidyatama/MobileDev)**.
3. Buka **Pull Request** sesuai instruksi pada [Panduan Pengumpulan Capstone](https://github.com/gdgocwidyatama/MobileDev/blob/main/doc/SUBMISSION_GUIDE.md).
4. Masukkan URL submodule proyekmu dan lengkapi format formulir PR.

---

## Pengujian

Unit test mencakup parser API, pagination, pembatalan request, cache, repository, pencarian, pemulihan state preview, pilihan layar, serta controller penyimpanan dan pemasangan wallpaper.

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:lintDebug
.\gradlew.bat :app:assembleDebug :app:assembleDebugAndroidTest
```

Di macOS/Linux, gunakan `./gradlew` sebagai pengganti `.\gradlew.bat`. Perintah terakhir hanya membangun APK aplikasi dan APK pengujian.

---

## Kredit & Komunitas

**based by LuminaWalls** — prototipe pembelajaran yang menjadi titik awal pengembangan SukiWalls.

### The people behind it

- **[Dimas Dwi Ariyanto (@pavelc4)](https://github.com/pavelc4)** — **Speaker On Study Jam Mobile Apps Development GDGoC Widyatama**, pemberi prototipe tugas LuminaWalls.
- **[Gustyx-Power](https://github.com/Gustyx-Power)** — **Member Contributor**, pengembangan dan personalisasi SukiWalls.
- **Penyelenggara**: [Google Developer Group (GDG) On Campus Widyatama University](https://github.com/gdgocwidyatama)

Terima kasih kepada komunitas GDGoC Widyatama dan para contributor yang ikut mengembangkan proyek ini.

---

## Lisensi

Kode sumber SukiWalls didistribusikan di bawah [MIT License](LICENSE), dengan tetap mempertahankan kredit LuminaWalls dan para kontributornya.
