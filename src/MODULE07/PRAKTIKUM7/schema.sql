CREATE DATABASE IF NOT EXISTS praktikum7_tokobuku
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE praktikum7_tokobuku;

CREATE TABLE IF NOT EXISTS pelanggan (
    pelanggan_id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    telepon VARCHAR(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS buku (
    buku_id INT AUTO_INCREMENT PRIMARY KEY,
    judul VARCHAR(150) NOT NULL,
    penulis VARCHAR(100) NOT NULL,
    harga DOUBLE NOT NULL CHECK (harga > 0),
    stok INT NOT NULL CHECK (stok >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS penjualan (
    penjualan_id INT AUTO_INCREMENT PRIMARY KEY,
    jumlah INT NOT NULL CHECK (jumlah > 0),
    total_harga DOUBLE NOT NULL CHECK (total_harga > 0),
    tanggal DATE NOT NULL,
    pelanggan_id INT NOT NULL,
    buku_id INT NOT NULL,
    CONSTRAINT fk_penjualan_pelanggan
        FOREIGN KEY (pelanggan_id) REFERENCES pelanggan(pelanggan_id),
    CONSTRAINT fk_penjualan_buku
        FOREIGN KEY (buku_id) REFERENCES buku(buku_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Data contoh awal dengan ID yang konsisten
INSERT INTO pelanggan (pelanggan_id, nama, email, telepon) VALUES
    (1, 'Budi Santoso', 'budi.santoso@email.com', '081234567890'),
    (2, 'Siti Aminah', 'siti.aminah@email.com', '082345678901'),
    (3, 'Rizky Pratama', 'rizky.pratama@email.com', '085212345678');

INSERT INTO buku (buku_id, judul, penulis, harga, stok) VALUES
    (1, 'Pemrograman Java Dasar', 'Andi Wijaya', 85000, 15),
    (2, 'Basis Data MySQL', 'Rina Kartika', 95000, 10),
    (3, 'Pengembangan Aplikasi JavaFX', 'Dimas Saputra', 120000, 8);

INSERT INTO penjualan (penjualan_id, jumlah, total_harga, tanggal, pelanggan_id, buku_id) VALUES
    (1, 2, 170000, '2026-12-10', 1, 1),
    (2, 1, 120000, '2026-12-15', 2, 3);
