# Hasil uji 59 kebutuhan SRS

Setiap kebutuhan fungsional di Bab 3 SRS punya satu skenario uji. Semuanya lulus.

- **Tanggal:** 27 Desember 2026.
- **Tempat uji:** API dan emulator Pixel 6a (Android 16), memakai database uji yang terpisah.
- **Data:** akun dan warung di tabel ini hanya contoh.
- **Setelah tanggal itu:** cari favorit, catatan favorit, cari kategori, serta cari dan hapus pengajuan ditambahkan pada 28 Desember 2026. Tambahan itu diuji lewat tes otomatis dan emulator, bukan dengan mengulang seluruh tabel ini.

| Kelompok | Jumlah | Lulus |
|---|:---:|:---:|
| [Akun dan sesi](#akun-dan-sesi) | 11 | 11 |
| [Tempat makan](#tempat-makan) | 9 | 9 |
| [Kategori dan filter](#kategori-dan-filter) | 10 | 10 |
| [Menu dan harga](#menu-dan-harga) | 14 | 14 |
| [Favorit](#favorit) | 6 | 6 |
| [Pengajuan](#pengajuan) | 9 | 9 |
| **Total** | **59** | **59** |

## Akun dan sesi

| Kode | Langkah uji | Hasil yang diharapkan | Hasil |
|---|---|---|---|
| AUTH-001 | Buka Daftar lalu isi data uji baru. | Nama, email dan kata sandi tersedia. Data valid dapat dikirim. | API: data valid diterima, role user; kata sandi tersimpan sebagai hash bcrypt. Layar: kolom nama, email, kata sandi ada; akun berhasil dibuat. |
| AUTH-002 | Masuk dengan akun uji valid. | Sesi terbentuk dan Home akun terbuka. | API: login memberi dua token. Layar: Home menyapa Aldi. |
| AUTH-003 | Daftar dengan Aldi@ lalu coba email tidak valid di Daftar dan Masuk. | Kolom yang salah ditandai. Permintaan tidak valid juga ditolak API. | API: nama Aldi@ ditolak; email salah ditolak di Daftar; email salah ditolak di Masuk. Layar: pesan di kolom nama dan email; email salah ditandai di Masuk. |
| AUTH-004 | Masuk dengan kata sandi salah. | Ada pesan kesalahan yang jelas dan sesi tidak dibuat. | API: sandi salah ditolak tanpa token. Layar: pesan sandi salah, tetap di Masuk. |
| AUTH-005 | Pilih Masuk sebagai Guest. | Home Mode Tamu terbuka tanpa akun. | API: katalog terbuka tanpa token. Layar: Mode Tamu terbuka. |
| AUTH-006 | Sebagai Guest buka detail warung lalu coba mengakses Profil. | Detail publik terbuka dan data akun tidak tampil. | API: detail terbuka tanpa token; data akun ditolak tanpa token. Layar: detail publik terbuka untuk Guest; Profil tidak menampilkan data akun. |
| AUTH-007 | Dari Guest ketuk Profil lalu coba tombol Masuk, Daftar dan Tutup secara terpisah. | Dialog menyediakan ketiga tindakan dan navigasi sesuai pilihan. | Layar: tiga tombol tersedia; Tutup kembali ke katalog; Daftar membuka formulir daftar; Masuk membuka formulir masuk. |
| AUTH-008 | Bandingkan akses kelola katalog sebagai Admin, User dan tanpa token. | Admin diizinkan, User mendapat 403, tanpa sesi mendapat 401. | API: User mendapat 403 di semua rute Admin; tanpa sesi mendapat 401 di semua rute Admin; data tidak berubah; Admin diizinkan. Layar: Menu Admin terbuka untuk Admin. |
| AUTH-009 | Uji access token kedaluwarsa dan refresh token yang valid lalu refresh tidak valid. | Sesi dapat diperbarui dengan refresh valid. Token tidak valid ditolak. | API: access token kedaluwarsa ditolak; refresh valid memberi token baru yang berlaku; refresh token lama tidak bisa dipakai lagi; refresh token palsu ditolak; refresh token kedaluwarsa ditolak. Layar: token kedaluwarsa diperbarui otomatis tanpa login ulang; refresh token tidak valid: diminta masuk lagi; bisa masuk lagi setelah sesi berakhir. |
| AUTH-010 | Keluar lalu coba membuka data akun dengan sesi lama. | Kembali ke layar awal dan sesi lama tidak dapat mengakses data terlindungi. | API: sesi lama mati setelah keluar. Layar: kembali ke layar awal; tetap keluar setelah aplikasi dibuka ulang. |
| AUTH-011 | Buka Profil setelah masuk. | Nama, email dan role sesuai akun. Tidak ada fitur ubah profil. | API: profil berisi nama, email, role; tidak ada rute ubah profil. Layar: nama, email, role tampil, tanpa ubah profil. |

## Tempat makan

| Kode | Langkah uji | Hasil yang diharapkan | Hasil |
|---|---|---|---|
| PLACE-001 | Buka daftar tempat saat DB uji berisi dua warung. | Daftar cocok dengan kedua warung yang tersimpan. | API: daftar sama dengan database. Layar: dua warung demo tampil. |
| PLACE-002 | Ketuk salah satu warung. | Nama dan alamat sesuai warung terpilih. | API: nama dan alamat sesuai. Layar: nama dan alamat sesuai. |
| PLACE-003 | Cari Kedai Kuah pada data demo. | Demo Kedai Kuah Kampus muncul. | API: Demo Kedai Kuah Kampus ditemukan. Layar: Demo Kedai Kuah Kampus muncul. |
| PLACE-004 | Admin menambah warung uji dengan alamat lengkap. | Warung tersimpan dan terlihat saat daftar dimuat ulang. | API: warung uji tersimpan dan muncul di daftar. Layar: warung baru masuk daftar. |
| PLACE-005 | Admin mengubah alamat warung uji. | Detail menampilkan alamat baru setelah dimuat ulang. | API: alamat baru tampil di detail. Layar: alamat baru di daftar Admin; alamat baru di detail. |
| PLACE-006 | Admin menghapus warung uji tanpa relasi. | Warung hilang dan data lain tidak berubah. | API: warung uji hilang, data lain sama. Layar: warung uji hilang, warung lain tetap. Diuji ulang setelah aturan hapus disamakan dengan SRS C.8: menu dan favorit warung itu ikut terhapus, dan jumlah menunya ditulis di pertanyaan sebelum dihapus. |
| PLACE-007 | Admin mengirim nama atau alamat berisi spasi saja. | Input ditolak dan warung tidak tersimpan. | API: nama dan alamat spasi ditolak, tidak tersimpan. Layar: nama dan alamat spasi ditolak di formulir. |
| PLACE-008 | Simulasikan kegagalan API saat memuat atau menyimpan tempat. | Pesan kegagalan jelas dan aplikasi tetap dapat digunakan. | API: kesalahan dijawab JSON dengan pesan. Layar: gagal menyimpan: ada pesan, tidak ada sukses palsu; isian formulir tidak hilang; gagal memuat daftar: ada pesan dan tombol Coba lagi; aplikasi tetap bisa berpindah halaman; daftar kembali setelah Coba lagi; warung yang gagal disimpan memang tidak ada. |
| PLACE-009 | Salin alamat detail lalu tempel di kolom teks. | Teks sama persis dengan alamat warung. | Layar: tombol berubah menjadi Tersalin; hasil tempel sama persis. |

## Kategori dan filter

| Kode | Langkah uji | Hasil yang diharapkan | Hasil |
|---|---|---|---|
| CAT-001 | Buka filter rasa dengan data demo awal. | Pedas, Manis dan Asin & Gurih tersedia. | API: rasa lengkap. Layar: pilihan rasa lengkap. |
| CAT-002 | Buka filter penyajian dengan data demo awal. | Goreng dan Kuah tersedia. | API: penyajian lengkap. Layar: pilihan penyajian lengkap. |
| CAT-003 | Uji batas Rp15.000, Rp25.000 dan Rp35.000 dengan menu di batas dan di atasnya. | Menu tepat di batas disertakan. Menu lebih mahal tidak tampil. | API: batas 15000; batas 25000; batas 35000. Layar: Bakso tepat Rp25.000 disertakan; Rp15.000: Nasi Ayam Goreng tepat di batas ikut, Bakso tidak. |
| CAT-004 | Pilih Kuah dan Rp25.000. | Kedua pilihan aktif ditandai. | API: Kuah dan Rp25.000 cocok dengan database. Layar: Kuah ditandai aktif di lembar filter; tombol filter menampilkan pilihan aktif. |
| CAT-005 | Pilih beberapa filter lalu tekan Reset Filter. | Pilihan dibersihkan dan daftar awal ditampilkan. | API: tanpa filter semua menu kembali. Layar: kembali ke 5 menu tanpa filter. |
| CAT-006 | Tanpa kata kunci pilih Asin & Gurih, Kuah dan Rp15.000 pada data demo. | Soto Ayam tampil dan Bakso Kuah tidak tampil. | API: hanya Soto Ayam. Layar: Soto Ayam tampil, Bakso Kuah tidak. |
| CAT-007 | Admin menambah kategori rasa uji. | Kategori tersedia saat filter dimuat ulang. | API: kategori baru ada di pilihan filter. Layar: kategori baru di daftar Admin; kategori baru ada di filter pengguna; filter Asam Uji menampilkan Menu Uji. |
| CAT-008 | Admin mengubah nama kategori uji. | Nama baru tampil dan relasi menu tetap konsisten. | API: nama baru tampil, relasi tetap. Layar: nama baru tampil, masih dipakai 1 menu; relasi menu tetap dengan nama baru. |
| CAT-009 | Admin menghapus kategori uji yang terhubung ke menu uji sesuai kebijakan relasi. | Relasi ditangani konsisten, tanpa data yatim atau kehilangan menu diam-diam. | API: menu tetap ada, tidak ada data yatim. Layar: diberi tahu dampaknya sebelum menghapus; kategori hilang; menunya tetap ada. |
| CAT-010 | Pilih Pedas dan Kuah pada data demo awal. | Pesan hasil kosong tampil tanpa menampilkan hasil lama. | API: Pedas dan Kuah kosong. Layar: pesan kosong tanpa hasil lama. |

## Menu dan harga

| Kode | Langkah uji | Hasil yang diharapkan | Hasil |
|---|---|---|---|
| MENU-001 | Buka dua warung demo secara bergantian. | Setiap halaman memuat menu warung yang dipilih saja. | API: menu tiap warung tidak tercampur. Layar: menu tidak tercampur. |
| MENU-002 | Buka daftar menu Demo Kedai Kuah Kampus. | Nama dan harga tampil, termasuk Bakso Kuah Rp25.000. | API: Bakso Kuah Rp25.000. Layar: nama dan harga tampil. |
| MENU-003 | Uji kartu dengan foto makanan valid lalu tanpa foto. | Jika foto disediakan fitur dapat menampilkannya. Kartu tetap berfungsi tanpa foto. | API: menu berfoto dan tanpa foto sama-sama terkirim. Layar: menu tanpa foto tetap tampil lengkap; foto dari upload dan dari tautan tampil di kartu menu. |
| MENU-004 | Coba simpan menu uji tanpa referensi tempat yang valid. | Tidak ada menu tanpa pemilik tersimpan. | API: tempat tidak ada ditolak; database juga menolak lewat foreign key. |
| MENU-005 | Cari Bakso tanpa filter pada data demo. | Bakso Kuah muncul dan mengarah ke tempat yang tepat. | API: Bakso Kuah mengarah ke Demo Kedai Kuah Kampus. Layar: Bakso Kuah muncul; mengarah ke warung yang tepat. |
| MENU-006 | Lihat kategori Soto Ayam pada data demo. | Asin & Gurih dan Kuah cocok dengan relasi kategori. | API: Soto Ayam: Asin & Gurih, Kuah. Layar: label Asin & Gurih, Kuah. |
| MENU-007 | Admin menambah menu uji di warung uji. | Menu tersimpan di warung tujuan. | API: menu tersimpan di warung tujuan. Layar: menu tersimpan di Warung Uji. |
| MENU-008 | Admin mengubah nama, harga dan kategori menu uji. | Ketiga perubahan terlihat setelah data dimuat ulang. | API: nama, harga, kategori berubah. Layar: nama, harga, kategori berubah. |
| MENU-009 | Admin menghapus menu uji. | Menu dan relasi kategorinya hilang tanpa menghapus kategori lain. | API: menu dan relasinya hilang, kategori tetap. Layar: diminta konfirmasi dulu; menu hilang; kategori lain tetap. |
| MENU-010 | Kirim nama kosong lalu harga negatif atau huruf. | Nilai tidak valid ditolak aplikasi dan backend. | API: nama kosong, negatif, huruf, nol, pecahan ditolak. Layar: nama kosong dan harga negatif ditolak; harga berupa huruf ditolak. |
| MENU-011 | Admin menyimpan harga dengan tanggal verifikasi uji yang valid. | Tanggal tersimpan di data menu terkait. | API: tanggal tersimpan di menu; tanggal besok ditolak. Layar: tanggal besok tidak bisa dipilih; tanggal pilihan masuk formulir. |
| MENU-012 | Buka ulang detail warung sebagai Guest. | Tanggal verifikasi per menu sama dengan yang disimpan Admin. | API: Guest melihat tanggal yang sama. Layar: Guest melihat tanggal 20 Des 2026. |
| MENU-013 | Baca bagian informasi harga di detail warung. | Terdapat pengingat bahwa harga bisa berubah dan perlu dicek kembali ke penjual. | Layar: pengingat harga bisa berubah. |
| MENU-014 | Simulasikan kegagalan API saat membaca dan menyimpan menu. | Ada pesan kesalahan dan tidak ada konfirmasi sukses palsu. | Layar: gagal menyimpan: ada pesan, tidak ada sukses palsu; gagal membaca menu di Kategori: ada pesan; Coba lagi berhasil setelah server hidup; harga lama tidak berubah. |

## Favorit

| Kode | Langkah uji | Hasil yang diharapkan | Hasil |
|---|---|---|---|
| FAV-001 | User A menyimpan warung sebagai favorit. | Warung ditandai tersimpan. | API: favorit tersimpan. Layar: ikon hati menjadi tersimpan. |
| FAV-002 | User A menghapus salah satu favorit. | Warung hilang dari favorit namun tetap ada di katalog. | API: hilang dari favorit, tetap di katalog. Layar: hilang dari favorit; tetap ada di katalog. |
| FAV-003 | Buka ulang tab Favorit setelah menyimpan warung. | Daftar mencerminkan favorit User yang sedang masuk. | API: daftar favorit sesuai akun. Layar: daftar berisi dua warung yang disimpan; favorit tetap ada setelah masuk lagi. |
| FAV-004 | User A menyimpan warung lalu keluar dan masuk sebagai User B yang belum punya favorit. | Daftar B kosong dan data A tidak bisa diubah B. | API: B kosong dan tidak bisa menghapus milik A. Layar: daftar Dimas kosong; favorit Rani tidak berubah. |
| FAV-005 | Kirim permintaan tambah dua kali untuk pasangan akun dan warung yang sama. | Hanya satu entri tersimpan. | API: kirim berulang dan bersamaan tetap satu entri. |
| FAV-006 | Guest menekan ikon favorit. | Dialog Masuk atau Daftar muncul dan tidak ada data tersimpan. | API: Guest ditolak, tidak tersimpan. Layar: dialog Masuk atau Daftar muncul; tidak ada favorit tersimpan dari Guest. |

## Pengajuan

| Kode | Langkah uji | Hasil yang diharapkan | Hasil |
|---|---|---|---|
| SUB-001 | User membuka pengajuan rekomendasi melalui Profil. | Formulir rekomendasi dapat digunakan. | API: usulan valid diterima. Layar: formulir usulan terbuka dari Profil. |
| SUB-002 | Coba rekomendasi tanpa nama lalu tanpa alamat. | Kedua kolom wajib dan ada pesan yang menunjukkan kolom kurang. | API: nama dan alamat wajib. Layar: nama dan alamat kosong ditandai; tinggal alamat yang ditandai. |
| SUB-003 | Kirim nilai kosong atau hanya spasi lewat UI dan API. | Pengajuan tidak valid ditolak dan tidak disimpan. | API: spasi saja ditolak, tidak tersimpan. Layar: alamat spasi saja ditolak. |
| SUB-004 | Kirim usulan sebagai User A lalu periksa detail sebagai Admin. | Pengirim sesuai sesi A, identitas tidak dapat dipilih lewat form. | API: pengirim tetap Aldi walau identitas palsu dikirim. Layar: tidak ada kolom untuk memilih pengirim; pengirim sesuai akun Rani. |
| SUB-005 | Kirim saran valid lalu coba pesan kosong. | Pesan valid tersimpan dan saran kosong ditolak. | API: saran valid tersimpan, kosong ditolak. Layar: saran kosong ditolak; saran valid terkirim. |
| SUB-006 | Kirim rekomendasi valid pada koneksi aktif. | Konfirmasi muncul setelah server menyimpan data. | API: konfirmasi datang setelah data ada di database. Layar: konfirmasi muncul setelah terkirim. |
| SUB-007 | Buka daftar dan detail pengajuan sebagai Admin lalu ulangi dengan User. | Admin dapat melihat data. User biasa ditolak. | API: Admin melihat 2 pengajuan, User 403. Layar: User tidak melihat Menu Admin; Admin melihat daftar pengajuan; Admin melihat detail. |
| SUB-008 | Guest mencoba membuka pengajuan. | Ditawari Masuk atau Daftar dan tidak dapat mengirim. | API: Guest ditolak. Layar: Guest ditawari Masuk atau Daftar, formulir tidak terbuka. |
| SUB-009 | Kirim warung baru lalu periksa daftar Admin dan katalog publik. | Admin bisa meninjau usulan. Warung tidak terbit otomatis. | API: usulan tidak masuk katalog. Layar: usulan tidak masuk katalog; usulan tidak ketemu di pencarian; Admin bisa meninjau dan menandai. |

## Yang belum diuji

- **HP fisik (QUAL-006):** pengujian baru dilakukan di emulator Android 16 dan Android 8.0.
- **Percobaan oleh lima pengguna baru (QUAL-001):** belum dilakukan.
