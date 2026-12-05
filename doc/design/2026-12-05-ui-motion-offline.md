# Setup, Spotlight, About, dan gambar offline

Status: disetujui pengguna melalui pilihan “Setujui dan lanjut” pada 5 Desember 2026.

Revisi langsung pengguna pada 6 Desember 2026: gabungkan kredit prototipe ke satu kartu besar “The people behind it” di atas Member Contributor; koreksi Dimas Dwi Ariyanto sebagai speaker Study Jam Mobile Apps Development GDGoC Widyatama dengan akun `pavelc4`; satukan identitas GDGoC ke kartu cerita; tambahkan teks `based by LuminaWalls`; dan ubah Spotlight menjadi bergeser otomatis setiap 3 detik. Instruksi ini memperbarui persetujuan sebelumnya dan diterapkan dalam alur eksekusi yang sama.

## Tujuan

Membuat SukiWalls terasa lebih hidup melalui setup yang interaktif, carousel Spotlight, dan About yang lebih variatif. Ketika gambar dari API belum tersedia secara offline, pengguna perlu memahami penyebabnya dan memiliki tindakan untuk memulihkan gambar.

Permintaan pengguna mencakup animasi saat memilih mode setup, satu langkah setup tambahan, efek carousel serta animasi komponen Spotlight, redesign About, dan `https://github.com/Gustyx-Power` dengan peran persis **Member Contributor**. Usulan blur sebelumnya dibatalkan.

Pilihan detail di bawah berasal dari rekomendasi implementer yang telah disetujui pengguna bersama dokumen ini.

## Kondisi sekarang

- Setup mempunyai tiga langkah: welcome, appearance, dan ready. Perpindahan halaman sudah memakai slide/fade; perubahan tema mengganti palet aplikasi langsung. Picker hanya menganimasikan warna dan sudut kartu.
- Home menampilkan satu `FeaturedWallpaper`, dipilih dengan memprioritaskan gambar bawaan. Search dan kategori menentukan koleksi yang terlihat; Spotlight hanya tampil saat keduanya tidak aktif.
- About terdiri dari satu blok GDGoC dan daftar contributor dengan bentuk yang hampir sama. Data awal instructor dan core team tetap tersedia bila pengambilan data GitHub gagal.
- `NetworkImage` memakai Coil dengan loader bersama. Cabang `error` dan model kosong hanya menggambar bidang polos. Pemicu refresh gambar saat ini hanya dipasang di Home.
- Cache katalog menyimpan metadata. Gambar hanya tersedia offline bila ada di drawable bawaan atau cache Coil yang masih tersedia. Thumbnail, gambar preview, dan gambar download bisa memiliki URL berbeda.
- Preview memakai lima gaya jam yang sudah ada. Wallpaper diterapkan hanya setelah gambar tujuan berhasil dimuat; jalur ini harus tetap aman ketika gambar tidak tersedia.

## Pendekatan yang dipertimbangkan

1. **Playground interaktif — direkomendasikan.** Tambahkan percobaan gaya jam pada mini layar kunci; tingkatkan gerakan setup, Spotlight, dan About dengan komponen Compose yang sudah dipakai. Pengguna mendapat interaksi langsung dan pilihan awal yang berguna. Konsekuensinya ada satu preferensi tambahan dan penyambungan ke default preview.
2. **Pemilihan mood awal.** Langkah tambahan memilih kategori wallpaper dan membuka Home dengan kategori tersebut. Berguna untuk penemuan koleksi, tetapi mengubah perilaku filter awal dan kategori bisa berubah mengikuti API.
3. **Panduan offline.** Langkah tambahan memperkenalkan gambar bawaan dan cache melalui ilustrasi. Lebih sederhana, tetapi kurang interaktif dan tidak menghasilkan personalisasi baru.

Pengguna menyerahkan isi langkah tambahan melalui permintaan “tambah 1 setup apa gitu”. Implementer mengusulkan pendekatan pertama. Persetujuan dokumen ini mengesahkan pilihan tersebut beserta rincian di bawah.

## Setup empat langkah

Urutan: **Welcome → Appearance → Try your lockscreen → Ready**.

```text
SukiWalls                                      03 / 04
TRY A LITTLE PERSONALITY
Your clock. Your character.

             [mini layar kunci]
             [gambar bawaan]
             [jam beranimasi]

    Klasik · Rombo · Majalah · Geometri · Minimalis
    Pilihan ini menjadi gaya awal di preview.

Back                               Looking good →
```

- Appearance mempunyai transisi warna yang singkat dan tersambung ketika System/Light/Dark dipilih. Mini galeri, ikon mode, indikator pilihan, dan posisi artwork bereaksi terhadap pilihan dengan fade dan spring ringan. Hindari crossfade seluruh layar yang menggandakan tombol atau menghilangkan fokus.
- Halaman baru menggunakan wallpaper bawaan agar seluruh setup tetap berfungsi tanpa jaringan. Pengguna bisa mencoba kelima gaya jam yang sudah tersedia; jam berpindah melalui transisi singkat tanpa mengganti gambar secara mendadak.
- Pilihan gaya tersimpan di DataStore dan menjadi gaya awal saat membuka preview berikutnya. Perubahan gaya di dalam preview tetap berlaku untuk sesi preview tersebut. Setup dapat dijalankan ulang melalui Settings yang sudah tersedia.
- Untuk pengguna lama yang belum pernah memilih gaya setup, pertahankan pemilihan awal preview yang berlaku sekarang. Tidak perlu memaksa onboarding ulang.
- Nyatakan bahwa ini adalah gaya **preview SukiWalls**. Android hanya menerima gambar wallpaper melalui fitur Apply; pilihan gaya ini tidak menjanjikan perubahan jam layar kunci Android.
- Header, indikator empat langkah, tombol, dan logika Back menggunakan satu definisi urutan langkah. Langkah dan pilihan sementara bertahan saat rotasi. Tombol cepat tidak boleh melompati atau menyelesaikan langkah secara ganda.
- Welcome dan Ready mendapat gerakan masuk yang singkat pada artwork dan badge. Gerakan dipicu saat masuk halaman atau input, tanpa animasi dekoratif terus-menerus.

## Spotlight sebagai carousel

```text
IN THE SPOTLIGHT                         02 / 05

 [sebagian] [    wallpaper aktif     ] [sebagian]
            Judul wallpaper
            Preview & play →

                  • ━ • • •
```

- Gunakan pager horizontal dengan snapping, sisi kartu tetangga sedikit terlihat, dan indikator halaman. Spotlight maju otomatis setelah 3 detik, berulang dari kartu terakhir ke pertama. Swipe dan panah tetap tersedia; sentuhan menghentikan timer sementara dan memulainya lagi setelah dilepas. Timer hanya berjalan saat Home terlihat dan aplikasi aktif. Sediakan tombol pause/play yang berlabel agar pengguna dapat membaca kartu dengan tenang. Katalog kosong/tunggal tidak menjalankan timer.
- Pilih maksimal lima wallpaper yang unik dan beragam secara deterministik dari katalog gabungan, dengan gambar bawaan di posisi awal agar ada pilihan andal tanpa jaringan. Pilihan sama tidak berubah acak ketika terjadi recomposition.
- Variasi mengutamakan kategori berbeda sebelum mengisi sisa slot dari urutan katalog. Katalog kosong menyembunyikan carousel; satu item tampil sebagai satu kartu tanpa kontrol pager yang tidak berguna.
- Kartu aktif mempunyai skala penuh; kartu di samping sedikit mengecil. Gambar memiliki parallax kecil; judul dan tombol masuk melalui fade/slide yang singkat setelah halaman menetap. Jangan memutar atau mengaburkan teks.
- Simpan posisi halaman saat kembali dari preview atau rekreasi layar. Jika refresh mengubah isi carousel, pertahankan ID wallpaper aktif bila masih ada; jika tidak, gunakan halaman terdekat yang valid.
- Mengetuk kartu membuka wallpaper yang sedang ditampilkan. Search, kategori, koleksi gabungan, dan wallpaper pilihan pada preview tetap berfungsi. Spotlight tetap hanya tampil pada Home tanpa search/filter aktif.

## About yang lebih variatif

```text
[ SukiWalls / expressive emblem                 ]
[ based by LuminaWalls                          ]
[ Made with curiosity. Built together.          ]

[ From Study Jam to your everyday               ]
[ GDGoC Widyatama / core team / cerita proyek    ]

THE PEOPLE BEHIND IT
[ Dimas Dwi Ariyanto · @pavelc4                  ]
[ Speaker on Study Jam Mobile Apps Development  ]
[ GDGoC Widyatama / kredit prototipe LuminaWalls ]
[ contributor upstream lain dalam kartu sama    ]

MEMBER CONTRIBUTOR
[ G / avatar    Gustyx-Power                    ]
[               Member Contributor             ]
[               github.com/Gustyx-Power      ↗  ]

[ Explore the project on GitHub              ↗  ]
```

- Bangun hero dengan emblem, tipografi besar, warna Material, serta teks persis `based by LuminaWalls` di bawah nama aplikasi. Gabungkan logo, tautan komunitas, serta kredit core team GDGoC Widyatama ke kartu “From Study Jam to your everyday”.
- Tampilkan `Gustyx-Power` sebagai kartu member yang menonjol dengan peran **Member Contributor**, menuju `https://github.com/Gustyx-Power` ketika diketuk. Gunakan username itu sebagai nama tampil tanpa menebak identitas pribadinya.
- Data member ini tersedia lokal sehingga namanya selalu muncul saat offline atau GitHub gagal. Avatar jaringan memakai inisial `G` bila belum tersedia; jangan menampilkan panel error besar di avatar.
- Tampilkan satu kartu besar “The people behind it” di atas kartu member, dengan bentuk dan hierarki sekeluarga dengan kartu member. Dimas Dwi Ariyanto (`https://github.com/pavelc4`) mendapat peran persis `Speaker On Study Jam Mobile Apps Development GDGoC Widyatama`, handle `@pavelc4`, dan penghargaan atas prototipe tugas LuminaWalls yang dikembangkan. Contributor upstream lain tampil sebagai baris dalam kartu yang sama, tanpa kartu terpisah. Core team berada dalam kartu cerita; member hanya dalam kartu member. Hilangkan duplikasi dengan identitas URL GitHub yang dinormalisasi, dengan informasi lokal/role khusus lebih diutamakan daripada metadata generik dari API.
- Pertahankan sumber contributor upstream `gdgocwidyatama/MobileDev`. Tombol project dapat menuju fork `https://github.com/Gustyx-Power/MobileDev`, dengan kredit komunitas upstream tetap jelas.
- Gunakan animasi masuk singkat dan feedback tekan yang konsisten. Nama, role, dan tautan tidak bergantung pada keberhasilan memuat avatar.
- Konten memakai tinggi alami dan teks membungkus pada layar sempit atau ukuran huruf besar. Semua konten dapat digulir sampai melewati navigation bar.

## Gambar saat offline atau gagal

Temuan dari kode: kegagalan gambar tidak dijelaskan karena cabang `NetworkImage.error` kosong. Ini terpisah dari penanganan refresh katalog, yang sudah mempunyai pesan dan tombol retry.

| Kondisi | Tampilan dan perilaku |
| --- | --- |
| Gambar bawaan atau cache masih tersedia | Tampilkan gambar asli, termasuk saat tidak ada jaringan. |
| Memuat gambar | Placeholder dengan indikator tenang, ukuran kartu tetap stabil. |
| Belum tersedia di cache dan koneksi tidak tersedia | Ikon koneksi, pesan ringkas “Gambar belum tersedia offline”, dan tombol “Coba lagi”. |
| Koneksi tersedia tetapi permintaan gagal | Pesan “Gambar belum bisa dimuat” dan “Coba lagi”; jangan menyebut semua kegagalan sebagai offline. |
| Tidak ada sumber gambar | Placeholder “Gambar tidak tersedia”; jangan membuat retry tanpa sumber valid. |
| Avatar contributor gagal | Inisial lokal dalam lingkaran berwarna. |

- Pakai penanganan bersama pada `NetworkImage` dengan variasi ringkas untuk thumbnail/Spotlight, variasi lebih lapang untuk preview, dan slot fallback avatar. Pesan dan tombol tetap terbaca di atas atau di dekat scrim kartu.
- Kartu tetap mempertahankan judul dan author. Placeholder bukan wallpaper pengganti dan tidak pernah dikirim ke WallpaperManager.
- Tombol retry gambar hanya mengulang permintaan gambar terkait. Aksinya tidak sekaligus membuka preview melalui click milik kartu induk. Saat tombol tidak ditekan, kartu tetap dapat membuka preview dan menjelaskan kondisi gambar di sana.
- Tetap gunakan cache key berdasarkan URL. Retry tidak menambahkan parameter acak pada URL atau menghapus cache gambar yang sudah berhasil.
- Tambahkan pengamatan konektivitas Android dengan permission normal `ACCESS_NETWORK_STATE` dan callback yang didaftarkan/dilepas mengikuti lifecycle. Tidak ada dialog permission runtime.
- Peralihan koneksi tidak tersedia → tersedia mencoba kembali gambar gagal yang sedang tampil satu kali. Jangan mengulang request gambar sukses, melakukan loop retry, atau memuat seluruh katalog gambar di belakang layar. Permintaan baru tetap mencoba cache walaupun perangkat offline.
- Refresh koleksi yang sudah ada tetap bisa memperbarui metadata dan mengulangi gambar gagal; jangkauan retry harus konsisten ketika masuk ke preview, bukan hanya di Home. Data katalog tidak perlu diubah untuk memperbaiki satu gambar.
- Pemuatan thumbnail tidak menentukan ketersediaan gambar full resolution. Jika preview sudah tampil dari cache tetapi URL download belum tersimpan, Apply boleh mencoba memuat URL tujuan yang asli dan memberi pesan kegagalan yang jelas jika belum tersedia. Keberhasilan hanya diumumkan setelah gambar asli berhasil diterapkan.
- Pesan katalog yang tersimpan perlu menjelaskan bahwa gambar yang belum dimuat membutuhkan koneksi; jangan menjanjikan semua gambar tersimpan offline.

## Batasan dan keputusan teknis

- Pertahankan satu module Android, Compose/Material yang ada, callback navigasi, DataStore, Coil 2.7.0, OkHttp 4.12.0, dan repository katalog yang sudah selesai.
- Gunakan pager serta API animasi Compose yang tersedia. Tidak membutuhkan library carousel atau blur tambahan.
- Pertahankan minSdk 26, targetSdk, palet dinamis, semua wallpaper bawaan, integrasi API, pilihan layar penerapan, dan perilaku cache katalog.
- Gerakan mengikuti pengaturan skala animasi sistem. Saat animasi dinonaktifkan, konten mencapai kondisi akhir dengan benar dan semua kontrol tetap bekerja. Hindari efek yang terus berjalan saat halaman tidak terlihat.
- Kontrol tetap mempunyai label aksesibilitas, target sentuh minimal 48 dp, kontras teks yang cukup, dan tata letak yang aman untuk ukuran font besar. Berikan label posisi carousel yang berguna untuk pembaca layar.
- Tidak menambahkan download seluruh katalog, manajer unduhan offline, perubahan framework arsitektur, atau perubahan layanan API.
- Tidak menerapkan wallpaper pada perangkat pengguna sebagai bagian dari pengujian tanpa permintaan khusus.

## Keputusan yang diserahkan ke implementasi

Nama file dan pembagian composable, durasi spring/fade yang tepat, jarak dan radius, pemilihan ikon Material, teks pendukung singkat, serta detail adapter konektivitas dapat ditentukan implementer. Semua harus mengikuti tema expressive dan komponen yang sudah ada.

## Kriteria penerimaan dan verifikasi

1. Setup berisi empat langkah; perubahan System/Light/Dark terlihat halus; pemilihan gaya baru muncul saat membuka preview; Back, rotasi, dan relaunch tidak menghilangkan preferensi.
2. Carousel dapat digeser, indikator mengikuti halaman, item kosong/tunggal aman, dan ketukan membuka wallpaper yang benar. Refresh katalog tidak menggeser pilihan ke item lain tanpa alasan.
3. About mempunyai variasi komposisi, mempertahankan kredit lama, dan menampilkan `Gustyx-Power — Member Contributor` secara offline tanpa duplikasi hasil GitHub. Tautan membuka URL yang sesuai.
4. Uji gambar bawaan, gambar yang sudah tersimpan, thumbnail yang belum tersimpan, preview yang belum tersimpan, URL gagal saat online, avatar gagal, serta pemulihan koneksi. Tidak ada panel polos tanpa penjelasan atau retry tanpa akhir.
5. Retry gambar tidak membuka kartu induk; keberhasilan gambar yang sudah tersedia tidak terganggu oleh retry gambar lain. Query, kategori, posisi koleksi, dan pilihan wallpaper tetap benar.
6. Jalankan unit test untuk perilaku yang berubah, build debug/release dan lint. Tambahkan test yang bernilai untuk pemilihan item carousel, default gaya, penggabungan contributor, serta kebijakan retry; jangan membuat snapshot test yang sekadar mengunci dekorasi.
7. Periksa tampilan pada perangkat/emulator yang tersedia untuk mode terang/gelap, font besar, animasi sistem dinonaktifkan, setup, Home, About, dan kondisi jaringan di atas. Pulihkan konektivitas serta skala animasi setelah pengujian.

## Status persetujuan

Reviewer independen telah memeriksa kelengkapan rancangan dan tidak menemukan pertanyaan penting yang belum terjawab. Pengguna kemudian memilih “Setujui dan lanjut”, termasuk implementasi dan verifikasinya. Eksekusi dilakukan langsung di sesi ini; tidak diperlukan persetujuan ulang untuk urutan teknis implementasi.
