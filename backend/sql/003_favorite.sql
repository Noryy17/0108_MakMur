-- Satu akun hanya bisa menyimpan satu tempat makan satu kali (REQ-FAV-005).
-- Tanda favorit ikut hilang kalau tempat makannya dihapus Admin (SRS C.8).
CREATE TABLE IF NOT EXISTS favorite (
  favorite_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id INT UNSIGNED NOT NULL,
  place_id INT UNSIGNED NOT NULL,
  UNIQUE KEY uq_favorite_user_place (user_id, place_id),
  CONSTRAINT fk_favorite_user FOREIGN KEY (user_id) REFERENCES `user` (user_id)
    ON DELETE CASCADE,
  CONSTRAINT fk_favorite_place FOREIGN KEY (place_id) REFERENCES place (place_id)
    ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
