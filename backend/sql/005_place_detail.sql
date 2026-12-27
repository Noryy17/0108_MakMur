-- Foto rumah makan dan jam buka untuk halaman detail. Keduanya boleh kosong.
-- Jam buka berupa teks karena jadwal warung bisa berbeda tiap hari, misalnya "Senin-Sabtu, 07.00-15.00".
-- IF NOT EXISTS pada kolom didukung MariaDB bawaan XAMPP, jadi file ini aman dijalankan ulang.
ALTER TABLE place
  ADD COLUMN IF NOT EXISTS photo_url VARCHAR(500) NULL,
  ADD COLUMN IF NOT EXISTS opening_hours VARCHAR(100) NULL;
