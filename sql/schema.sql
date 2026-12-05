-- ============================================================
--  Aplikasi Laundry - skema database + data awal
--  Cara pakai: import file ini di phpMyAdmin / MySQL Workbench,
--  atau jalankan:  mysql -u root -p < sql/schema.sql
-- ============================================================
CREATE DATABASE IF NOT EXISTS db_laundry
    CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE db_laundry;

-- urutan drop dibalik supaya tidak bentrok foreign key
DROP TABLE IF EXISTS detail_transaksi;
DROP TABLE IF EXISTS transaksi;
DROP TABLE IF EXISTS pewangi;
DROP TABLE IF EXISTS layanan;
DROP TABLE IF EXISTS pelanggan;
DROP TABLE IF EXISTS users;

-- 1) users : akun login (Admin / Petugas)
CREATE TABLE users (
    id_user      INT AUTO_INCREMENT PRIMARY KEY,
    username     VARCHAR(30)  NOT NULL UNIQUE,
    password     CHAR(64)     NOT NULL,                 -- SHA-256 (hex)
    nama_lengkap VARCHAR(60)  NOT NULL,
    role         ENUM('ADMIN','PETUGAS') NOT NULL
) ENGINE=InnoDB;

-- 2) pelanggan : master data #1
CREATE TABLE pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    nama         VARCHAR(60)  NOT NULL,
    no_hp        VARCHAR(20)  NOT NULL,
    alamat       VARCHAR(150) NOT NULL
) ENGINE=InnoDB;

-- 3) layanan : master data #2 (kolom jenis menentukan subclass di Java)
CREATE TABLE layanan (
    id_layanan  INT AUTO_INCREMENT PRIMARY KEY,
    nama        VARCHAR(60)  NOT NULL,
    jenis       ENUM('KILOAN','SATUAN','EXPRESS') NOT NULL,
    harga_dasar DECIMAL(12,2) NOT NULL CHECK (harga_dasar > 0)
) ENGINE=InnoDB;

-- 4) pewangi : master data #3 (punya stok -> dipakai aturan bisnis)
CREATE TABLE pewangi (
    id_pewangi INT AUTO_INCREMENT PRIMARY KEY,
    nama       VARCHAR(60) NOT NULL,
    stok       INT NOT NULL CHECK (stok >= 0)
) ENGINE=InnoDB;

-- 5) transaksi : HEADER. Bagian kiloan = 1 layanan + total berat (kg) untuk semua pakaian campur.
--    id_layanan boleh NULL kalau transaksi hanya berisi item satuan (jumlah = 0).
CREATE TABLE transaksi (
    id_transaksi INT AUTO_INCREMENT PRIMARY KEY,
    no_nota      VARCHAR(30) NOT NULL UNIQUE,
    tanggal      DATETIME    NOT NULL,
    id_pelanggan INT NOT NULL,
    id_user      INT NOT NULL,
    id_layanan   INT NULL,
    id_pewangi   INT NULL,
    jumlah       DECIMAL(10,2) NOT NULL DEFAULT 0,      -- total kg bagian kiloan
    total_bayar  DECIMAL(14,2) NOT NULL,
    CONSTRAINT fk_trx_pelanggan FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan),
    CONSTRAINT fk_trx_user      FOREIGN KEY (id_user)      REFERENCES users(id_user),
    CONSTRAINT fk_trx_layanan   FOREIGN KEY (id_layanan)   REFERENCES layanan(id_layanan),
    CONSTRAINT fk_trx_pewangi   FOREIGN KEY (id_pewangi)   REFERENCES pewangi(id_pewangi)
) ENGINE=InnoDB;

-- 6) detail_transaksi : DETAIL. Dua macam baris:
--    a) catatan pakaian kiloan  -> id_layanan NULL, subtotal 0
--    b) item satuan (bedcover, jas) -> id_layanan terisi, subtotal = harga x pcs
CREATE TABLE detail_transaksi (
    id_detail     INT AUTO_INCREMENT PRIMARY KEY,
    id_transaksi  INT NOT NULL,
    id_layanan    INT NULL,
    jenis_pakaian VARCHAR(60) NOT NULL,                 -- kaos, kemeja, ... atau nama layanan satuan
    jumlah_pcs    INT NOT NULL CHECK (jumlah_pcs > 0),
    subtotal      DECIMAL(14,2) NOT NULL DEFAULT 0,
    CONSTRAINT fk_det_transaksi FOREIGN KEY (id_transaksi) REFERENCES transaksi(id_transaksi) ON DELETE CASCADE,
    CONSTRAINT fk_det_layanan   FOREIGN KEY (id_layanan)   REFERENCES layanan(id_layanan)
) ENGINE=InnoDB;

-- ============================================================
--  DATA AWAL
--  login Admin   : admin   / admin123
--  login Petugas : petugas / petugas123
-- ============================================================
INSERT INTO users (username, password, nama_lengkap, role) VALUES
 ('admin',   SHA2('admin123', 256),   'Administrator', 'ADMIN'),
 ('petugas', SHA2('petugas123', 256), 'Petugas Kasir', 'PETUGAS');

INSERT INTO pelanggan (nama, no_hp, alamat) VALUES
 ('Budi Santoso', '081234567890', 'Jl. Sudirman No. 10, Denpasar'),
 ('Siti Aminah',  '082198765432', 'Jl. Gatot Subroto No. 5, Denpasar'),
 ('Made Wirawan', '085311223344', 'Jl. Imam Bonjol No. 21, Denpasar');

INSERT INTO layanan (nama, jenis, harga_dasar) VALUES
 ('Cuci Kering Kiloan',  'KILOAN',  6000),
 ('Cuci Setrika Kiloan', 'KILOAN',  8000),
 ('Cuci Baju / Kaos',    'SATUAN',  5000),
 ('Cuci Kemeja',         'SATUAN',  7000),
 ('Cuci Celana',         'SATUAN',  7000),
 ('Cuci Jaket',          'SATUAN', 15000),
 ('Cuci Sweater',        'SATUAN', 12000),
 ('Cuci Jas',            'SATUAN', 35000),
 ('Bedcover / Selimut',  'SATUAN', 25000),
 ('Cuci Setrika Express','EXPRESS', 8000);

INSERT INTO pewangi (nama, stok) VALUES
 ('Lavender',    50),
 ('Sakura',      30),
 ('Ocean Fresh', 20),
 ('Vanilla',     40),
 ('Jasmine',     35),
 ('Rose',        25),
 ('Apel Hijau',  30),
 ('Citrus',      45);
