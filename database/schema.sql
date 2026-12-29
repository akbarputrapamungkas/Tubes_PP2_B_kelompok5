-- Skema Basis Data Relasional: db_kedai_kopi
-- Studi Kasus SK-03: Kasir dan Stok Kedai Kopi
-- IF21W0508 - Praktikum Pemrograman II (Kelompok 5 - Kelas B)

CREATE DATABASE IF NOT EXISTS db_kedai_kopi
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE db_kedai_kopi;

-- 1. Tabel pengguna (Autentikasi F1)
CREATE TABLE IF NOT EXISTS pengguna (
    id_pengguna INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash CHAR(64) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'KASIR') NOT NULL,
    aktif TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB;

-- 2. Tabel bahan (Master bahan baku)
CREATE TABLE IF NOT EXISTS bahan (
    id_bahan INT AUTO_INCREMENT PRIMARY KEY,
    kode_bahan VARCHAR(20) NOT NULL UNIQUE,
    nama_bahan VARCHAR(100) NOT NULL,
    satuan ENUM('gram', 'ml', 'pcs') NOT NULL,
    stok DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    stok_minimum DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    harga_satuan DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    CHECK (stok >= 0),
    CHECK (stok_minimum >= 0),
    CHECK (harga_satuan >= 0)
) ENGINE=InnoDB;

-- 3. Tabel menu (Master menu untuk OOP Minuman/Makanan)
CREATE TABLE IF NOT EXISTS menu (
    id_menu INT AUTO_INCREMENT PRIMARY KEY,
    kode_menu VARCHAR(20) NOT NULL UNIQUE,
    nama_menu VARCHAR(100) NOT NULL,
    kategori ENUM('MINUMAN', 'MAKANAN') NOT NULL,
    harga DECIMAL(12, 2) NOT NULL,
    persen_diskon DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
    tersedia TINYINT(1) NOT NULL DEFAULT 1,
    CHECK (harga >= 0),
    CHECK (persen_diskon >= 0 AND persen_diskon <= 100)
) ENGINE=InnoDB;

-- 4. Tabel resep (Many-to-many komposisi bahan per menu)
CREATE TABLE IF NOT EXISTS resep (
    id_resep INT AUTO_INCREMENT PRIMARY KEY,
    id_menu INT NOT NULL,
    id_bahan INT NOT NULL,
    jumlah_pakai DECIMAL(12, 2) NOT NULL,
    UNIQUE KEY uq_resep_menu_bahan (id_menu, id_bahan),
    CHECK (jumlah_pakai > 0),
    CONSTRAINT fk_resep_menu FOREIGN KEY (id_menu)
        REFERENCES menu (id_menu)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_resep_bahan FOREIGN KEY (id_bahan)
        REFERENCES bahan (id_bahan)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 5. Tabel pembelian_bahan (Proses bisnis 1: stok masuk)
CREATE TABLE IF NOT EXISTS pembelian_bahan (
    id_pembelian INT AUTO_INCREMENT PRIMARY KEY,
    tanggal DATE NOT NULL,
    supplier VARCHAR(100) NOT NULL,
    id_bahan INT NOT NULL,
    jumlah_beli DECIMAL(12, 2) NOT NULL,
    total_biaya DECIMAL(14, 2) NOT NULL,
    id_pengguna INT NOT NULL,
    CHECK (jumlah_beli > 0),
    CHECK (total_biaya >= 0),
    CONSTRAINT fk_pembelian_bahan FOREIGN KEY (id_bahan)
        REFERENCES bahan (id_bahan)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_pembelian_pengguna FOREIGN KEY (id_pengguna)
        REFERENCES pengguna (id_pengguna)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 6. Tabel penjualan (Header transaksi penjualan kasir)
CREATE TABLE IF NOT EXISTS penjualan (
    id_penjualan INT AUTO_INCREMENT PRIMARY KEY,
    no_nota VARCHAR(30) NOT NULL UNIQUE,
    tanggal DATETIME NOT NULL,
    total_kotor DECIMAL(14, 2) NOT NULL DEFAULT 0.00,
    total_diskon DECIMAL(14, 2) NOT NULL DEFAULT 0.00,
    total_bayar DECIMAL(14, 2) NOT NULL DEFAULT 0.00,
    id_pengguna INT NOT NULL,
    CHECK (total_kotor >= 0),
    CHECK (total_diskon >= 0),
    CHECK (total_bayar >= 0),
    CONSTRAINT fk_penjualan_pengguna FOREIGN KEY (id_pengguna)
        REFERENCES pengguna (id_pengguna)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 7. Tabel detail_penjualan (Detail item menu dalam satu transaksi)
CREATE TABLE IF NOT EXISTS detail_penjualan (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_penjualan INT NOT NULL,
    id_menu INT NOT NULL,
    qty INT NOT NULL,
    harga_satuan DECIMAL(12, 2) NOT NULL,
    diskon_item DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    subtotal DECIMAL(14, 2) NOT NULL,
    CHECK (qty > 0),
    CHECK (harga_satuan >= 0),
    CHECK (diskon_item >= 0),
    CHECK (subtotal >= 0),
    CONSTRAINT fk_detail_penjualan FOREIGN KEY (id_penjualan)
        REFERENCES penjualan (id_penjualan)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_detail_menu FOREIGN KEY (id_menu)
        REFERENCES menu (id_menu)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 8. Tabel stok_opname (Proses bisnis 4: penyesuaian stok fisik vs sistem)
CREATE TABLE IF NOT EXISTS stok_opname (
    id_opname INT AUTO_INCREMENT PRIMARY KEY,
    tanggal DATE NOT NULL,
    id_bahan INT NOT NULL,
    stok_sistem DECIMAL(12, 2) NOT NULL,
    stok_fisik DECIMAL(12, 2) NOT NULL,
    selisih DECIMAL(12, 2) NOT NULL,
    keterangan VARCHAR(255) NULL,
    id_pengguna INT NOT NULL,
    CHECK (stok_sistem >= 0),
    CHECK (stok_fisik >= 0),
    CONSTRAINT fk_opname_bahan FOREIGN KEY (id_bahan)
        REFERENCES bahan (id_bahan)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_opname_pengguna FOREIGN KEY (id_pengguna)
        REFERENCES pengguna (id_pengguna)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;
