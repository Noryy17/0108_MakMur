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
  <a href="#progres">Progres</a> ·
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

| Fitur | Guest | User | Admin |
|---|:---:|:---:|:---:|
| Lihat warung, menu, harga, dan tanggal verifikasi | Ya | Ya | Ya |
| Cari nama warung atau menu | Ya | Ya | Ya |
| Filter harga, rasa, dan penyajian | Ya | Ya | Ya |
| Simpan warung favorit | – | Ya | Ya |
| Usulkan warung, kirim saran atau kritik | – | Ya | Ya |
| Kelola tempat makan, menu, foto, dan kategori | – | – | Ya |
| Tinjau pengajuan pengguna | – | – | Ya |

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
    string opening_hours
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

## Progres

| Tanggal | Yang dikerjakan |
|---|---|
| 3 Desember 2026 | Proyek dibuat, warna dan tema MakMur, layar pembuka |
| 14 Desember 2026 | Navigasi antarlayar, formulir masuk dan daftar, Home awal untuk Guest |
| 15 Desember 2026 | Validasi formulir, lalu daftar, masuk, dan keluar tersambung ke API |
| 21 Desember 2026 | Katalog tempat makan dan menu tampil dari API |
| 24 Desember 2026 | Pencarian, filter, layar Admin, dan sesi login yang bertahan |
| 27 Desember 2026 | Favorit, pengajuan, foto, desain ulang tampilan, pengujian, dan panduan |

Tanggalnya sesuai [riwayat commit](https://github.com/Noryy17/0108_MakMur/commits/master).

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
