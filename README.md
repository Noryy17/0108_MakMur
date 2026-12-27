<p align="center">
  <img src="docs/screenshots/00-sampul.jpg" alt="MakMur: Makan enak, tetap hemat. Tiga layar aplikasi: Kategori, Home, dan Detail warung." width="100%">
</p>

<h1 align="center">MakMur</h1>

<p align="center">
  Aplikasi Android untuk mencari tempat makan murah di sekitar kampus,<br>
  lengkap dengan tanggal kapan harganya terakhir dicek.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-8.0%2B-D92B77?style=flat-square" alt="Android 8.0 ke atas">
  <img src="https://img.shields.io/badge/Kotlin-Jetpack_Compose-D92B77?style=flat-square" alt="Kotlin dan Jetpack Compose">
  <img src="https://img.shields.io/badge/Node.js-Express_5-CC4E00?style=flat-square" alt="Node.js dan Express 5">
  <img src="https://img.shields.io/badge/Database-MySQL-CC4E00?style=flat-square" alt="Database MySQL">
</p>

<p align="center">
  <a href="#tampilan">Tampilan</a> ·
  <a href="#fitur">Fitur</a> ·
  <a href="#cara-kerja">Cara kerja</a> ·
  <a href="#progress-mingguan">Progress</a> ·
  <a href="#ketentuan-proyek">Ketentuan</a> ·
  <a href="#pengujian">Pengujian</a> ·
  <a href="#menjalankan-proyek">Menjalankan</a> ·
  <a href="docs/panduan/Panduan-User.pdf">Panduan User</a> ·
  <a href="docs/panduan/Panduan-Admin.pdf">Panduan Admin</a>
</p>

| Repo | Isi |
|---|---|
| **0108_MakMur** (halaman ini) | Aplikasi Android |
| [0108_API_MakMur](https://github.com/Noryy17/0108_API_MakMur) | REST API dan database |

## Kenapa MakMur dibuat

Harga makanan di sekitar kampus sering baru ketahuan setelah sampai di warungnya. Daftar harga di internet juga jarang diperbarui, jadi sulit dipercaya.

MakMur mengumpulkan warung, menu, dan harganya di satu tempat. Setiap harga punya **tanggal verifikasi**, yaitu hari Admin melihat harga itu langsung di warung. Pengguna bisa menilai sendiri apakah harganya masih baru.

## Tampilan

<table>
  <tr>
    <td align="center" valign="top" width="25%"><img src="docs/screenshots/01-home.png" width="200" alt="Home berisi daftar warung, foto menu, dan harga"><br><b>Home</b><br>Warung dan menunya</td>
    <td align="center" valign="top" width="25%"><img src="docs/screenshots/02-kategori.png" width="200" alt="Kategori dengan filter maksimal 15 ribu dan penyajian goreng"><br><b>Kategori</b><br>Filter harga dan rasa</td>
    <td align="center" valign="top" width="25%"><img src="docs/screenshots/03-detail.png" width="200" alt="Detail warung berisi foto bangunan, alamat, tanggal cek, dan daftar menu"><br><b>Detail</b><br>Alamat dan harga</td>
    <td align="center" valign="top" width="25%"><img src="docs/screenshots/04-favorit.png" width="200" alt="Daftar warung favorit"><br><b>Favorit</b><br>Tersimpan di akun</td>
  </tr>
  <tr>
    <td align="center" valign="top" width="25%"><img src="docs/screenshots/05-profil.png" width="200" alt="Profil berisi nama, email, dan menu akun"><br><b>Profil</b><br>Akun dan pengajuan</td>
    <td align="center" valign="top" width="25%"><img src="docs/screenshots/06-usulan.png" width="200" alt="Formulir usulan warung yang sudah diisi"><br><b>Usulkan warung</b><br>Dikirim ke Admin</td>
    <td align="center" valign="top" width="25%"><img src="docs/screenshots/07-admin-menu.png" width="200" alt="Admin mengelola menu sebuah warung"><br><b>Kelola menu</b><br>Khusus Admin</td>
    <td align="center" valign="top" width="25%"><img src="docs/screenshots/08-admin-pengajuan.png" width="200" alt="Daftar pengajuan yang belum dan sudah dicek"><br><b>Pengajuan masuk</b><br>Khusus Admin</td>
  </tr>
</table>

Akun dan pengajuan di gambar adalah contoh. Gambar piring kosong berarti menu itu belum punya foto.

## Fitur

| Fitur | Guest | User | Admin | Status |
|---|:---:|:---:|:---:|:---:|
| Lihat warung, menu, harga, dan tanggal verifikasi | Ya | Ya | Ya | Selesai |
| Cari nama warung atau menu | Ya | Ya | Ya | Selesai |
| Filter harga, rasa, dan penyajian | Ya | Ya | Ya | Selesai |
| Simpan warung favorit | – | Ya | Ya | Selesai |
| Usulkan warung, kirim saran atau kritik | – | Ya | Ya | Selesai |
| Kelola tempat makan, menu, foto, dan kategori | – | – | Ya | Selesai |
| Tinjau pengajuan pengguna | – | – | Ya | Selesai |

## Cara kerja

```mermaid
%%{init: {"theme": "base", "themeVariables": {"primaryColor": "#FFE3F0", "primaryBorderColor": "#D92B77", "primaryTextColor": "#261B22", "lineColor": "#D92B77", "clusterBkg": "#FFF7FB", "clusterBorder": "#F3A6C8", "edgeLabelBackground": "#FFFFFF"}}}%%
flowchart TB
  subgraph HP["Aplikasi Android"]
    direction LR
    UI["Layar<br>Jetpack Compose"] --> VM["ViewModel"] --> R["Repository<br>Retrofit"]
  end
  HP -- "JSON + JWT" --> API["REST API<br>Express 5"]
  API --> DB[("MySQL")]
  API --> F["Folder foto"]
```

Aplikasi memakai pola MVVM. Layar hanya menampilkan keadaan dari ViewModel, sedangkan pengambilan data ada di Repository. Aplikasi tidak pernah menyentuh database secara langsung.

| Bagian | Teknologi |
|---|---|
| Android | Kotlin 2.2, Jetpack Compose, Material 3, Navigation Compose |
| Jaringan dan foto | Retrofit 2.11, OkHttp 4.12, Gson, Coil 2.7 |
| Backend | Node.js, Express 5, mysql2 |
| Keamanan | JWT, bcrypt |
| Database | MySQL atau MariaDB dari XAMPP |

### Keputusan yang membentuk aplikasi

- **Filter berlaku pada menu yang sama.** "Goreng" dan "maksimal Rp15.000" hanya cocok kalau satu menu memenuhi keduanya, bukan dua menu berbeda di warung yang sama.
- **Hak Admin diperiksa di server.** Role dibaca dari database pada setiap permintaan. Tidak ada endpoint untuk mengangkat diri sendiri menjadi Admin.
- **Sesi login berumur pendek.** Access token berlaku 15 menit dan diperbarui otomatis. Refresh token berlaku 7 hari, dan di database hanya hash-nya yang disimpan.
- **Foto diperiksa dari isinya.** Server mengenali JPG dan PNG dari awal isi file, bukan dari namanya. Aplikasi juga mengecilkan foto sebelum mengirim.
- **Usulan tidak otomatis terbit.** Admin harus mengecek warungnya dulu, lalu menambahkannya sendiri.
- **Hapus warung tidak pernah setengah jalan.** Menu dan favoritnya ikut terhapus dalam satu transaksi. Kalau ada yang gagal, semuanya batal terhapus.

<details>
<summary><b>Susunan database</b></summary>

```mermaid
erDiagram
  user ||--o{ favorite : menyimpan
  user ||--o{ submission : mengirim
  place ||--o{ favorite : disimpan
  place ||--o{ menu : punya
  menu ||--o{ menu_category : diberi
  category ||--o{ menu_category : dipakai
  user {
    int user_id PK
    string email UK
    string password_hash
    enum role
  }
  place {
    int place_id PK
    string name
    string address
    string photo_url
  }
  menu {
    int menu_id PK
    int place_id FK
    string name
    int price
    string photo_url
    date verified_at
  }
  category {
    int category_id PK
    string name
    enum type
  }
  menu_category {
    int menu_id PK
    int category_id PK
  }
  favorite {
    int favorite_id PK
    int user_id FK
    int place_id FK
  }
  submission {
    int submission_id PK
    int user_id FK
    enum type
    enum status
  }
```

</details>

<details>
<summary><b>Susunan folder</b></summary>

```text
app/src/main/java/com/makmur/app
├── data         akses API, sesi login, dan repository
├── navigation   rute antarlayar
└── ui           tema, komponen, dan layar beserta ViewModel
docs
├── licenses     lisensi font dan foto
├── panduan      Panduan User dan Panduan Admin (PDF)
└── screenshots  gambar di halaman ini
```

Kode server ada di repo [0108_API_MakMur](https://github.com/Noryy17/0108_API_MakMur).

</details>

## Progress mingguan

Disusun dari riwayat commit. Klik kode di dalam kurung untuk melihat perubahannya.

### Minggu 1, Pertemuan 9 (12–18 November 2026)

**14 November 2026**

- **Rancangan awal**: Draf SRS versi 0.1. Belum ada commit karena masih tahap rancangan.

### Minggu 2, Pertemuan 10 (19–25 November 2026)

**23 November 2026**

- **SRS versi 0.2**: Bab 1 sampai 6 dan Appendix A disatukan.

**24 November 2026**

- **SRS versi 0.3**: Ruang lingkup menjadi enam fitur utama, ditambah tabel pertukaran data JSON dan kriteria pengujian.

### Minggu 3, Pertemuan 11 (26 November – 2 Desember 2026)

- **Persiapan**: Rancangan sudah selesai. Belum ada commit.

### Minggu 4, Pertemuan 12 (3–9 Desember 2026)

**3 Desember 2026**

- **Proyek Android dibuat** ([`79ddfc4`](https://github.com/Noryy17/0108_MakMur/commit/79ddfc4)): Proyek baru dibuat di Android Studio dengan nama paket `com.makmur.app`.
  - Bahasanya Kotlin, dan semua tampilan memakai Jetpack Compose dengan Material 3.
  - `minSdk` diisi 26, jadi aplikasi bisa dipasang mulai dari Android 8.0.
  - Versi library dikumpulkan di `gradle/libs.versions.toml` supaya bisa diatur dari satu tempat.
- **README pertama** ([`e41d589`](https://github.com/Noryy17/0108_MakMur/commit/e41d589)): Tujuan aplikasi dan fitur yang direncanakan ditulis dulu sebelum mulai membuat layar.
  - Teknologinya juga ditentukan di sini: MVVM, Navigation Compose, Retrofit, Express, MySQL, JWT, dan bcrypt.
- **Warna aplikasi** ([`5cd7ad7`](https://github.com/Noryy17/0108_MakMur/commit/5cd7ad7)): Semua warna MakMur diberi nama di `Color.kt`.
  - Warna dibagi menurut kegunaannya: warna utama, latar, teks, garis tepi, dan pesan kesalahan.
  - Waktu itu warna utamanya hijau. Di Minggu 7 diganti menjadi merah muda, oranye, dan kuning.
- **Tema Material 3** ([`24a0f6e`](https://github.com/Noryy17/0108_MakMur/commit/24a0f6e)): Warna tadi dimasukkan ke `lightColorScheme` di `Theme.kt`.
  - Layar mengambil warna dari tema, jadi mengganti warna tidak perlu membuka layar satu per satu.
- **Layar pembuka** ([`186f790`](https://github.com/Noryy17/0108_MakMur/commit/186f790)): `WelcomeScreen` berisi nama aplikasi, slogan, dan tiga pilihan untuk pengguna.
  - Masuk memakai tombol penuh, Daftar memakai tombol bergaris, dan Guest memakai tombol teks. Pilihan utama jadi paling terlihat.
  - Layar ini hanya menerima `onLoginClick`, `onRegisterClick`, dan `onGuestClick`. Tujuan setiap tombol diatur dari luar layar.
- **Layar pertama aplikasi** ([`fb536ff`](https://github.com/Noryy17/0108_MakMur/commit/fb536ff)): `MainActivity` menampilkan `WelcomeScreen` saat aplikasi dibuka.
- **Hasil minggu ini**: Tampilan awal dan tema sudah jadi. Tombolnya belum berpindah layar, dan itu dikerjakan di Minggu 5.

### Minggu 5, Pertemuan 13 (10–16 Desember 2026)

**14 Desember 2026**

- **Navigation Compose** ([`5540a8f`](https://github.com/Noryy17/0108_MakMur/commit/5540a8f)): Library navigasi ditambahkan sebagai dasar perpindahan antarlayar.
- **Formulir masuk dan daftar** ([`f83547d`](https://github.com/Noryy17/0108_MakMur/commit/f83547d)): Satu `AuthFormScreen` dipakai untuk dua keperluan, dibedakan dengan `isRegister`.
  - Kolom Nama hanya muncul saat mendaftar.
  - Kata sandi disamarkan, dan jenis keyboard mengikuti isian email atau kata sandi.
  - Layar bisa digulir dan memberi ruang untuk keyboard, supaya kolom isian tetap terlihat.
  - Nama dan email tetap ada saat layar diputar. Kata sandi tidak ikut disimpan.
- **Home awal untuk Guest** ([`000ba1e`](https://github.com/Noryy17/0108_MakMur/commit/000ba1e)): Layar sementara bertuliskan "Mode Tamu" dengan tombol kembali. Katalognya baru dibuat di Minggu 6.
- **Gambar di README** ([`3838d3c`](https://github.com/Noryy17/0108_MakMur/commit/3838d3c)): Tampilan halaman masuk dan daftar ditambahkan ke README.

**15 Desember 2026**

- **Alur antarlayar** ([`f8f837a`](https://github.com/Noryy17/0108_MakMur/commit/f8f837a)): `MakMurNavHost` dibuat dengan empat rute: `welcome`, `login`, `register`, dan `guest_home`.
  - Tombol di layar pembuka mulai berpindah layar, dan `MainActivity` cukup memanggil `MakMurNavHost`.
- **Pemeriksaan isian** ([`af8b214`](https://github.com/Noryy17/0108_MakMur/commit/af8b214)): Isian diperiksa di aplikasi dulu sebelum dikirim ke server.
  - Nama hanya boleh huruf, dengan spasi, tanda hubung, atau apostrof di antara bagian nama.
  - Email harus sesuai format, dan kata sandi wajib diisi.
  - Pesan kesalahan muncul tepat di bawah kolomnya setelah tombol ditekan.
- **Backend akun** ([`af7549b`](https://github.com/Noryy17/0108_MakMur/commit/af7549b)): Server Express dibuat untuk daftar, masuk, melihat profil, memperbarui sesi, dan keluar.
  - Tabel `user` di MySQL menyimpan nama, email, role, dan hash kata sandi. Satu email hanya untuk satu akun.
  - Kata sandi di-hash dengan bcrypt, jadi kata sandi aslinya tidak pernah disimpan.
  - Access token berlaku 15 menit dan refresh token 7 hari. Refresh token lama hanya bisa ditukar satu kali.
  - Akun baru selalu menjadi User. Pendaftaran yang mengirim role sendiri akan ditolak.
  - Koleksi Postman dengan 17 permintaan dibuat untuk memeriksa semua alur itu.
- **Library jaringan** ([`3df15e4`](https://github.com/Noryy17/0108_MakMur/commit/3df15e4)): Retrofit dan Gson ditambahkan untuk memanggil API, ditambah ViewModel untuk Compose.
- **Izin jaringan** ([`cf4aa0d`](https://github.com/Noryy17/0108_MakMur/commit/cf4aa0d), [`1563696`](https://github.com/Noryy17/0108_MakMur/commit/1563696)): Aplikasi diberi izin internet.
  - HTTP biasa hanya dibuka untuk `10.0.2.2`, yaitu alamat laptop dari emulator, dan hanya di versi debug.
- **Data akun dengan MVVM** ([`9fd3631`](https://github.com/Noryy17/0108_MakMur/commit/9fd3631)): Kode dibagi menjadi tiga bagian supaya layar tidak memanggil server secara langsung.
  - `AuthApi` berisi daftar endpoint.
  - `AuthRepository` memanggil server dan mengubah kesalahan menjadi pesan yang mudah dipahami.
  - `AuthViewModel` menyimpan keadaan layar, seperti sedang memproses, pesan, dan data pengguna.
- **Formulir tersambung ke server** ([`fe7d400`](https://github.com/Noryy17/0108_MakMur/commit/fe7d400)): Isian yang lolos pemeriksaan dikirim ke API.
  - Selama menunggu, kolom dan tombol dikunci, dan tulisan tombolnya menjadi "Memproses…", supaya data tidak terkirim dua kali.
  - Pesan dari server, misalnya email sudah terdaftar, tampil di bawah kolom yang bermasalah.
- **Perpindahan setelah login** ([`6f2e6dd`](https://github.com/Noryy17/0108_MakMur/commit/6f2e6dd)): Setelah berhasil daftar, pengguna dibawa ke halaman masuk dengan email yang sudah terisi.
  - Setelah berhasil masuk, pengguna dibawa ke Home akun, dan tombol kembali tidak membuka halaman masuk lagi.
  - Setelah keluar, pengguna kembali ke layar pembuka.
- **Bukti percobaan** ([`67a2c27`](https://github.com/Noryy17/0108_MakMur/commit/67a2c27), [`d8ae1fe`](https://github.com/Noryy17/0108_MakMur/commit/d8ae1fe)): Tangkapan layar tes validasi, login di emulator, dan Mode Tamu ditambahkan ke README.
- **Hasil minggu ini**: Daftar, masuk, dan keluar sudah berjalan dari aplikasi sampai database. Sesi login belum bertahan saat aplikasi ditutup, dan itu diselesaikan di Minggu 7.

### Minggu 6, Pertemuan 14 (17–23 Desember 2026)

**21 Desember 2026**

- **Katalog di server** ([`9a67d81`](https://github.com/Noryy17/0108_MakMur/commit/9a67d81), [`f939eb9`](https://github.com/Noryy17/0108_MakMur/commit/f939eb9), [`33e85e4`](https://github.com/Noryy17/0108_MakMur/commit/33e85e4)): Tabel katalog, data contoh, dan endpoint `/api/places`.
- **Katalog di aplikasi** ([`aadc390`](https://github.com/Noryy17/0108_MakMur/commit/aadc390), [`1af4717`](https://github.com/Noryy17/0108_MakMur/commit/1af4717), [`0edf228`](https://github.com/Noryy17/0108_MakMur/commit/0edf228)): Daftar tempat makan dan menu dari API, ditambah rute profil dan detail.
- **Koneksi API bersama** ([`187f23b`](https://github.com/Noryy17/0108_MakMur/commit/187f23b), [`b30c977`](https://github.com/Noryy17/0108_MakMur/commit/b30c977), [`afdd67d`](https://github.com/Noryy17/0108_MakMur/commit/afdd67d)): `ApiClient` dipakai bersama oleh `AuthRepository` dan `CatalogRepository`.
- **Pesan dan warna** ([`4e78a7e`](https://github.com/Noryy17/0108_MakMur/commit/4e78a7e), [`aa40fcf`](https://github.com/Noryy17/0108_MakMur/commit/aa40fcf), [`fddc218`](https://github.com/Noryy17/0108_MakMur/commit/fddc218), [`c35bbc8`](https://github.com/Noryy17/0108_MakMur/commit/c35bbc8), [`c2e5497`](https://github.com/Noryy17/0108_MakMur/commit/c2e5497)): Pesan setelah berhasil daftar, warna tambahan, dan warna bilah sistem.

### Minggu 7, Pertemuan 15 (24–30 Desember 2026)

**24 Desember 2026**

- **Pencarian dan filter** ([`a93eb82`](https://github.com/Noryy17/0108_MakMur/commit/a93eb82)): Cari nama warung atau menu, lalu saring rasa, penyajian, dan harga.
- **Admin dan sesi login** ([`2efa02c`](https://github.com/Noryy17/0108_MakMur/commit/2efa02c), [`87faded`](https://github.com/Noryy17/0108_MakMur/commit/87faded)): Kelola tempat makan, kategori, dan menu. Sesi login bertahan walau aplikasi ditutup.

**27 Desember 2026**

- **Favorit** ([`24012cc`](https://github.com/Noryy17/0108_MakMur/commit/24012cc), [`2f25015`](https://github.com/Noryy17/0108_MakMur/commit/2f25015), [`4898f6f`](https://github.com/Noryy17/0108_MakMur/commit/4898f6f), [`6f10e2e`](https://github.com/Noryy17/0108_MakMur/commit/6f10e2e)): Simpan dan hapus warung favorit lewat `FavoritesViewModel`.
- **Warna, font, dan ikon** ([`66cfc29`](https://github.com/Noryy17/0108_MakMur/commit/66cfc29), [`c7a5f43`](https://github.com/Noryy17/0108_MakMur/commit/c7a5f43), [`c85670d`](https://github.com/Noryy17/0108_MakMur/commit/c85670d), [`9fa0e76`](https://github.com/Noryy17/0108_MakMur/commit/9fa0e76), [`830e29a`](https://github.com/Noryy17/0108_MakMur/commit/830e29a), [`81bd627`](https://github.com/Noryy17/0108_MakMur/commit/81bd627)): Tema merah muda dan oranye, Host Grotesk, Plus Jakarta Sans, dan ikon aplikasi baru.
- **Komponen bersama** ([`25559d2`](https://github.com/Noryy17/0108_MakMur/commit/25559d2), [`4a529d2`](https://github.com/Noryy17/0108_MakMur/commit/4a529d2), [`252a334`](https://github.com/Noryy17/0108_MakMur/commit/252a334), [`1bc1ed8`](https://github.com/Noryy17/0108_MakMur/commit/1bc1ed8), [`75f5853`](https://github.com/Noryy17/0108_MakMur/commit/75f5853), [`77534da`](https://github.com/Noryy17/0108_MakMur/commit/77534da), [`1b84f9d`](https://github.com/Noryy17/0108_MakMur/commit/1b84f9d)): Tombol, kolom isian, baris menu, foto piring, dan lembar konfirmasi.
- **Layar baru** ([`0fb5e3e`](https://github.com/Noryy17/0108_MakMur/commit/0fb5e3e), [`c5a9ec0`](https://github.com/Noryy17/0108_MakMur/commit/c5a9ec0), [`91e2499`](https://github.com/Noryy17/0108_MakMur/commit/91e2499), [`a387773`](https://github.com/Noryy17/0108_MakMur/commit/a387773), [`d703e8f`](https://github.com/Noryy17/0108_MakMur/commit/d703e8f), [`585d9e5`](https://github.com/Noryy17/0108_MakMur/commit/585d9e5), [`d50dc8b`](https://github.com/Noryy17/0108_MakMur/commit/d50dc8b), [`16f87f6`](https://github.com/Noryy17/0108_MakMur/commit/16f87f6)): Home, Kategori, Detail, Profil, dan menu bawah dengan desain baru.
- **Pengajuan** ([`3d4b33f`](https://github.com/Noryy17/0108_MakMur/commit/3d4b33f), [`5953da7`](https://github.com/Noryy17/0108_MakMur/commit/5953da7), [`9aa9a43`](https://github.com/Noryy17/0108_MakMur/commit/9aa9a43), [`c243a96`](https://github.com/Noryy17/0108_MakMur/commit/c243a96), [`5595ac8`](https://github.com/Noryy17/0108_MakMur/commit/5595ac8), [`efb45b7`](https://github.com/Noryy17/0108_MakMur/commit/efb45b7), [`fc5ce63`](https://github.com/Noryy17/0108_MakMur/commit/fc5ce63), [`115af6a`](https://github.com/Noryy17/0108_MakMur/commit/115af6a)): User mengirim usulan, saran, atau kritik, lalu Admin meninjaunya.
- **Foto** ([`b09b352`](https://github.com/Noryy17/0108_MakMur/commit/b09b352), [`673c150`](https://github.com/Noryy17/0108_MakMur/commit/673c150), [`4094556`](https://github.com/Noryy17/0108_MakMur/commit/4094556), [`90696f0`](https://github.com/Noryy17/0108_MakMur/commit/90696f0), [`dcc8abd`](https://github.com/Noryy17/0108_MakMur/commit/dcc8abd), [`7943f3b`](https://github.com/Noryy17/0108_MakMur/commit/7943f3b)): Admin memilih foto dari galeri. Foto dikecilkan dulu sebelum dikirim ke server.
- **Hapus tempat makan** ([`703ddd6`](https://github.com/Noryy17/0108_MakMur/commit/703ddd6), [`c05c2f6`](https://github.com/Noryy17/0108_MakMur/commit/c05c2f6)): Menu dan favoritnya ikut terhapus dalam satu transaksi, dan dampaknya ditulis sebelum dihapus.
- **Kecepatan dan Android 8** ([`174c7d8`](https://github.com/Noryy17/0108_MakMur/commit/174c7d8), [`f97a416`](https://github.com/Noryy17/0108_MakMur/commit/f97a416)): Pindah layar dan filter lebih cepat, dan keyboard tidak lagi terbuka sendiri di Android 8.
- **Pengujian** ([`1ddb720`](https://github.com/Noryy17/0108_MakMur/commit/1ddb720), [`ae8b34f`](https://github.com/Noryy17/0108_MakMur/commit/ae8b34f), [`1345145`](https://github.com/Noryy17/0108_MakMur/commit/1345145), [`a516d7d`](https://github.com/Noryy17/0108_MakMur/commit/a516d7d), [`0791c09`](https://github.com/Noryy17/0108_MakMur/commit/0791c09), [`19950ce`](https://github.com/Noryy17/0108_MakMur/commit/19950ce)): Unit test Android, tes API, dan koleksi Postman Admin.
- **Penyesuaian dengan SRS** ([`05f66d1`](https://github.com/Noryy17/0108_MakMur/commit/05f66d1), [`cf7e54f`](https://github.com/Noryy17/0108_MakMur/commit/cf7e54f), [`4b92cdd`](https://github.com/Noryy17/0108_MakMur/commit/4b92cdd), [`bea1239`](https://github.com/Noryy17/0108_MakMur/commit/bea1239), [`0346292`](https://github.com/Noryy17/0108_MakMur/commit/0346292)): Kolom jam buka dihapus karena tidak ada di SRS.
- **Panduan dan README** ([`fcb853c`](https://github.com/Noryy17/0108_MakMur/commit/fcb853c), [`f2d8f5f`](https://github.com/Noryy17/0108_MakMur/commit/f2d8f5f), [`2a055b2`](https://github.com/Noryy17/0108_MakMur/commit/2a055b2), [`fe55380`](https://github.com/Noryy17/0108_MakMur/commit/fe55380)): Panduan User, Panduan Admin, dan bukti pengujian.
- **Repo dipisah** ([`e8323d6`](https://github.com/Noryy17/0108_MakMur/commit/e8323d6), [`f640207`](https://github.com/Noryy17/0108_MakMur/commit/f640207)): Backend dipindah ke repo [0108_API_MakMur](https://github.com/Noryy17/0108_API_MakMur).

### Minggu 8, Pertemuan 16 (31 Desember 2026)

- **Presentasi**: Penjelasan, demo, dan wawancara.

## Ketentuan proyek

| No | Ketentuan | Di MakMur |
|:---:|---|---|
| 1 | Login, register, access token, dan refresh token | `AuthFormScreen.kt`, `AuthViewModel.kt`, dan `TokenRefresher.kt`. Token memakai JWT |
| 2 | Hak akses berdasarkan role | Guest, User, dan Admin. Role diperiksa lagi di server |
| 3 | Navigation Compose | Semua rute ada di `MakMurNavHost.kt` |
| 4 | MVVM | Layar, ViewModel, dan Repository terpisah |
| 5 | Minimal 4 entitas yang saling terhubung | 6 entitas: user, tempat makan, menu, kategori, favorit, dan pengajuan |
| 6 | Create, Read, Update, Delete, Search | Lihat tabel di bawah |
| 7 | REST API dan JSON | Retrofit dan Gson ke API buatan sendiri |
| 8 | Database MySQL, tanpa Room | 7 tabel di MySQL. Room tidak dipakai |
| 9 | Simpan dan baca file lokal | Sesi login disimpan di file pribadi aplikasi, lalu dibaca lagi saat aplikasi dibuka (`SessionStore.kt`). Foto galeri dibaca dan diubah menjadi JPG (`MenuPhoto.kt`) |
| 10 | Tampilan hanya Jetpack Compose | Semua layar memakai Compose, tanpa layout XML |

| Operasi | Yang bisa dilakukan |
|---|---|
| Create | Menambah tempat makan, menu, kategori, favorit, dan pengajuan |
| Read | Melihat daftar dan detail tempat makan, menu, kategori, favorit, dan pengajuan |
| Update | Mengubah tempat makan, menu, kategori, dan status pengajuan |
| Delete | Menghapus tempat makan, menu, kategori, dan favorit |
| Search | Mencari nama tempat makan atau menu, lalu menyaring harga, rasa, dan penyajian |

## Pengujian

Semua 59 kebutuhan fungsional di SRS sudah diuji dan lolos pada 27 Desember 2026.

| Jenis | Jumlah | Yang diperiksa |
|---|---|---|
| Tes otomatis API | 34 tes | Pencarian, filter, favorit, pengajuan, hak Admin, hapus data, dan unggah foto |
| Unit test Android | 11 tes | Validasi formulir Admin dan pengajuan, serta alamat server |
| Koleksi Postman | 56 permintaan | Akun dan sesi (17), katalog sampai Admin (39) |

### Bukti di Android 8.0

Android 8.0 adalah versi paling lama yang didukung MakMur. Keempat gambar ini diambil dari satu emulator yang sama.

<table>
  <tr>
    <td align="center" valign="top" width="25%"><img src="docs/screenshots/09-android8-versi.png" width="200" alt="Halaman info sistem bertuliskan Android version 8.0.0"><br><b>Versi Android</b><br>Tertulis 8.0.0</td>
    <td align="center" valign="top" width="25%"><img src="docs/screenshots/10-android8-home.png" width="200" alt="Home MakMur di Android 8.0"><br><b>Home</b><br>Warung dan foto tampil</td>
    <td align="center" valign="top" width="25%"><img src="docs/screenshots/11-android8-detail.png" width="200" alt="Detail warung di Android 8.0"><br><b>Detail</b><br>Harga dan tanggal cek</td>
    <td align="center" valign="top" width="25%"><img src="docs/screenshots/12-android8-filter.png" width="200" alt="Hasil filter maksimal 15 ribu di Android 8.0"><br><b>Filter</b><br>Maksimal Rp15.000</td>
  </tr>
</table>

Daftar akun, masuk, favorit, kirim saran, pemilih tanggal, dan menambah menu berfoto juga sudah dicoba di Android 8.0.

### Bukti saat ada kendala

<table>
  <tr>
    <td align="center" valign="top" width="25%"><img src="docs/screenshots/13-uji-guest.png" width="200" alt="Guest diminta masuk saat membuka Favorit"><br><b>Guest buka Favorit</b><br>Ditawari masuk</td>
    <td align="center" valign="top" width="25%"><img src="docs/screenshots/14-uji-hasil-kosong.png" width="200" alt="Pesan Belum ketemu saat filter tidak punya hasil"><br><b>Hasil kosong</b><br>Ada saran lanjutan</td>
    <td align="center" valign="top" width="25%"><img src="docs/screenshots/15-uji-server-mati.png" width="200" alt="Pesan tidak bisa terhubung ke server dan tombol Coba lagi"><br><b>Server mati</b><br>Bisa dicoba lagi</td>
    <td align="center" valign="top" width="25%"><img src="docs/screenshots/16-uji-konfirmasi-hapus.png" width="200" alt="Pertanyaan sebelum menghapus warung beserta 3 menunya"><br><b>Hapus warung</b><br>Dampaknya ditulis dulu</td>
  </tr>
</table>

Warung, harga, dan akun di gambar pengujian adalah data contoh.

### Kecepatan

| Yang diukur | Target SRS | Hasil |
|---|---|---|
| Pindah tab | 1 detik | 0,17–0,34 detik |
| Filter | 1 detik | 0,08–0,10 detik |
| Pencarian | 3 detik | 1,08–1,26 detik |
| Membuka detail warung | 3 detik | 0,71–1,12 detik |
| Masuk akun | 3 detik | 2,08–2,24 detik |

Diukur di emulator Pixel 6a (Android 16) dengan server di laptop yang sama. Pada pengukuran sebelumnya, filter pertama setelah lembar filter dibuka pernah mencapai 1,1 detik.

<details>
<summary><b>Menjalankan tesnya sendiri</b></summary>

Unit test Android dijalankan dari folder repo ini. Tes API ada di repo [0108_API_MakMur](https://github.com/Noryy17/0108_API_MakMur#pengujian).

```powershell
.\gradlew.bat testDebugUnitTest
```

</details>

## Menjalankan proyek

Yang perlu dipasang: Android Studio, Node.js 20 atau lebih baru, dan XAMPP. Perintah di bawah memakai PowerShell.

**1. Nyalakan MySQL** lewat XAMPP Control Panel.

**2. Siapkan server.** Unduh repo API, lalu masuk ke foldernya.

```powershell
git clone https://github.com/Noryy17/0108_API_MakMur.git
cd 0108_API_MakMur
```

```powershell
npm.cmd ci
npm.cmd run setup
```

`setup` membuat file `.env` beserta kunci JWT acak. Buka `.env`, lalu sesuaikan `DB_PORT` dan `DB_PASSWORD` dengan MySQL di laptopmu. Contohnya memakai port 3307, sedangkan bawaan XAMPP adalah 3306.

```powershell
npm.cmd run db:init
npm.cmd run db:seed:catalog
npm.cmd start
```

`db:init` membuat tabel tanpa menghapus data yang ada. `db:seed:catalog` mengisi dua warung contoh dan boleh dilewati. Server siap kalau <http://127.0.0.1:3007/api/health> menampilkan `terhubung`.

**3. Jalankan aplikasi.** Unduh repo ini, lalu buka foldernya di Android Studio.

```powershell
git clone https://github.com/Noryy17/0108_MakMur.git
```

Tunggu Gradle selesai, pilih emulator Android 8.0 atau lebih baru, lalu tekan Run. Emulator menghubungi laptop lewat alamat `10.0.2.2`, jadi tidak ada yang perlu diubah.

Untuk HP fisik, aktifkan USB debugging, sambungkan HP ke laptop dengan kabel, lalu jalankan perintah ini sebelum menekan Run. Ulangi kalau kabelnya sempat dicabut.

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" -d reverse tcp:3007 tcp:3007
```

Perintah itu meneruskan port 3007 di HP ke laptop, jadi server tetap tertutup dari jaringan Wi-Fi.

**4. Buat Admin pertama.** Daftarkan akun lewat aplikasi, lalu jalankan perintah ini di folder repo API. Setelah itu keluar dan masuk lagi di aplikasi.

```powershell
npm.cmd run admin:grant -- email@contoh.com
```

Daftar endpoint, struktur `.env`, dan solusi kendala ada di [README API](https://github.com/Noryy17/0108_API_MakMur#readme).

## Batasan saat ini

- Server berjalan di laptop dan hanya bisa dihubungi dari emulator atau HP yang tersambung ke laptop itu. Belum ada server online.
- Pengujian dilakukan di emulator Android 16 dan Android 8.0, belum di HP fisik.
- Belum ada fitur lupa kata sandi.

## Kredit

Dibuat oleh [@Noryy17](https://github.com/Noryy17) sebagai proyek akhir mata kuliah Pengembangan Aplikasi Mobile.

Font [Host Grotesk](docs/licenses/HostGrotesk-OFL.txt) dan [Plus Jakarta Sans](docs/licenses/PlusJakartaSans-OFL.txt) memakai SIL Open Font License. Foto makanan contoh berasal dari [Unsplash](docs/licenses/Foto-Unsplash.txt).
