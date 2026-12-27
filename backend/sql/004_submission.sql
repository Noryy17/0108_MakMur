-- Usulan warung serta saran dan kritik dari User (SRS C.6).
-- place_id dikosongkan kalau tempat makannya dihapus, jadi isi pengajuannya tidak ikut hilang (SRS C.8).
CREATE TABLE IF NOT EXISTS submission (
  submission_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id INT UNSIGNED NOT NULL,
  place_id INT UNSIGNED NULL,
  type ENUM('rekomendasi', 'saran_kritik') NOT NULL,
  place_name VARCHAR(100) NULL,
  place_address VARCHAR(200) NULL,
  message TEXT NULL,
  status ENUM('pending', 'reviewed') NOT NULL DEFAULT 'pending',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_submission_user FOREIGN KEY (user_id) REFERENCES `user` (user_id)
    ON DELETE CASCADE,
  CONSTRAINT fk_submission_place FOREIGN KEY (place_id) REFERENCES place (place_id)
    ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
