-- ============================================================
-- SIJAHIT - Sistem Informasi Monitoring Pesanan Jahit
-- Skrip basis data Tahap 2: DDL + data uji
-- Mahasiswa : Apriza Qodri Rodhiyalloh (20250810102)
-- Cara pakai: jalankan seluruh berkas ini di phpMyAdmin (tab SQL)
--             atau: mysql -u root < NIM_Nama_Tahap2.sql
-- Skrip dapat dijalankan ulang: tabel lama dihapus lebih dulu.
-- Akun uji: admin / Admin#2026 (ADMIN), rina / Rina#2026 dan
--           siti / Siti#2026 (PELANGGAN). Sandi tersimpan sebagai hash.
-- Seluruh nama dan nomor HP pada data uji adalah data fiktif.
-- ============================================================

CREATE DATABASE IF NOT EXISTS db_sijahit
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE db_sijahit;

DROP TABLE IF EXISTS riwayat_status;
DROP TABLE IF EXISTS pesanan_detail;
DROP TABLE IF EXISTS pesanan;
DROP TABLE IF EXISTS ukuran_badan;
DROP TABLE IF EXISTS aturan_rekomendasi;
DROP TABLE IF EXISTS pelanggan;
DROP TABLE IF EXISTS pengguna;

-- 1. Akun pengguna (login dan peran)
CREATE TABLE pengguna (
  id_pengguna    INT AUTO_INCREMENT PRIMARY KEY,
  username       VARCHAR(30)  NOT NULL,
  password_hash  VARCHAR(255) NOT NULL,
  nama_lengkap   VARCHAR(100) NOT NULL,
  peran          ENUM('ADMIN','PELANGGAN') NOT NULL,
  aktif          TINYINT(1)   NOT NULL DEFAULT 1,
  dibuat_pada    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_pengguna_username UNIQUE (username)
) ENGINE=InnoDB;

-- 2. Pelanggan (boleh tanpa akun login)
CREATE TABLE pelanggan (
  id_pelanggan   INT AUTO_INCREMENT PRIMARY KEY,
  id_pengguna    INT          NULL,
  nama           VARCHAR(100) NOT NULL,
  no_hp          VARCHAR(20)  NOT NULL,
  alamat         VARCHAR(200) NULL,
  dibuat_pada    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_pelanggan_pengguna UNIQUE (id_pengguna),
  CONSTRAINT fk_pelanggan_pengguna FOREIGN KEY (id_pengguna)
    REFERENCES pengguna (id_pengguna)
    ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- 3. Aturan rekomendasi model pakaian (rule-based)
CREATE TABLE aturan_rekomendasi (
  id_aturan        INT AUTO_INCREMENT PRIMARY KEY,
  bahan_kain       VARCHAR(50)  NOT NULL,
  jenis_acara      VARCHAR(50)  NOT NULL,
  jenis_pengguna   ENUM('PRIA','WANITA') NOT NULL,
  nama_model       VARCHAR(100) NOT NULL,
  deskripsi_model  VARCHAR(300) NOT NULL,
  padanan_bawahan  VARCHAR(150) NULL,
  CONSTRAINT uq_aturan UNIQUE (bahan_kain, jenis_acara,
                               jenis_pengguna, nama_model)
) ENGINE=InnoDB;

-- 4. Riwayat ukuran badan pelanggan (satu baris per tanggal ukur)
CREATE TABLE ukuran_badan (
  id_ukuran        INT AUTO_INCREMENT PRIMARY KEY,
  id_pelanggan     INT          NOT NULL,
  tgl_ukur         DATE         NOT NULL,
  panjang_baju     DECIMAL(5,1) NULL,
  lebar_bahu       DECIMAL(5,1) NULL,
  lingkar_leher    DECIMAL(5,1) NULL,
  lingkar_badan    DECIMAL(5,1) NULL,
  panjang_lengan   DECIMAL(5,1) NULL,
  jenis_lengan     ENUM('PENDEK','PANJANG') NULL,
  panjang_celana   DECIMAL(5,1) NULL,
  lingkar_pinggang DECIMAL(5,1) NULL,
  lingkar_panggul  DECIMAL(5,1) NULL,
  panjang_pesak    DECIMAL(5,1) NULL,
  lingkar_paha     DECIMAL(5,1) NULL,
  lingkar_lutut    DECIMAL(5,1) NULL,
  lingkar_bawah    DECIMAL(5,1) NULL,
  catatan          VARCHAR(200) NULL,
  CONSTRAINT fk_ukuran_pelanggan FOREIGN KEY (id_pelanggan)
    REFERENCES pelanggan (id_pelanggan)
    ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

-- 5. Pesanan (master)
CREATE TABLE pesanan (
  id_pesanan     INT AUTO_INCREMENT PRIMARY KEY,
  kode_pesanan   VARCHAR(20)  NOT NULL,
  id_pelanggan   INT          NOT NULL,
  id_ukuran      INT          NULL,
  tgl_pesan      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  tgl_target     DATE         NULL,
  status         ENUM('Menunggu Antrean','Dipotong','Dijahit',
                      'Selesai','Diambil','Dibatalkan')
                 NOT NULL DEFAULT 'Menunggu Antrean',
  catatan        VARCHAR(200) NULL,
  CONSTRAINT uq_pesanan_kode UNIQUE (kode_pesanan),
  CONSTRAINT fk_pesanan_pelanggan FOREIGN KEY (id_pelanggan)
    REFERENCES pelanggan (id_pelanggan)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_pesanan_ukuran FOREIGN KEY (id_ukuran)
    REFERENCES ukuran_badan (id_ukuran)
    ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- 6. Rincian pesanan (detail)
CREATE TABLE pesanan_detail (
  id_detail      INT AUTO_INCREMENT PRIMARY KEY,
  id_pesanan     INT          NOT NULL,
  id_aturan      INT          NULL,
  kategori       ENUM('ATASAN','BAWAHAN') NOT NULL,
  jenis_pakaian  VARCHAR(50)  NOT NULL,
  jenis_bahan    VARCHAR(50)  NOT NULL,
  model          VARCHAR(100) NULL,
  jumlah         INT          NOT NULL DEFAULT 1,
  harga          DECIMAL(12,2) NOT NULL DEFAULT 0,
  CONSTRAINT ck_detail_jumlah CHECK (jumlah > 0),
  CONSTRAINT ck_detail_harga  CHECK (harga >= 0),
  CONSTRAINT fk_detail_pesanan FOREIGN KEY (id_pesanan)
    REFERENCES pesanan (id_pesanan)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_detail_aturan FOREIGN KEY (id_aturan)
    REFERENCES aturan_rekomendasi (id_aturan)
    ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- 7. Riwayat perubahan status pesanan
CREATE TABLE riwayat_status (
  id_riwayat     INT AUTO_INCREMENT PRIMARY KEY,
  id_pesanan     INT          NOT NULL,
  id_pengguna    INT          NOT NULL,
  status_lama    VARCHAR(20)  NULL,
  status_baru    VARCHAR(20)  NOT NULL,
  waktu          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  catatan        VARCHAR(200) NULL,
  CONSTRAINT fk_riwayat_pesanan FOREIGN KEY (id_pesanan)
    REFERENCES pesanan (id_pesanan)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_riwayat_pengguna FOREIGN KEY (id_pengguna)
    REFERENCES pengguna (id_pengguna)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ============================================================
-- DATA UJI
-- ============================================================
INSERT INTO pengguna (id_pengguna, username, password_hash, nama_lengkap, peran) VALUES
 (1, 'admin', '65536:/4Adr2HnwmIPs4XhVFkUqA==:J16P2iQIqt7rHXgjoJGOib3ssitgm3WlwgiXp7yn/wA=', 'Bapak Hasan (Admin)', 'ADMIN'),
 (2, 'rina',  '65536:3y+DylfRmYkCQG/YfxbI+A==:lcZB9mC5G28V+Mdqtqh3uBt9bX24lTPBM92pDt2TN9I=', 'Rina Marlina', 'PELANGGAN'),
 (3, 'siti',  '65536:xzGxjZnHRdKj7WTayFle4Q==:KhlvifyFWWtyuYEmXFduOMKvCAxsDQ0C4OBS1VAqULQ=', 'Siti Aisyah', 'PELANGGAN');

INSERT INTO pelanggan (id_pelanggan, id_pengguna, nama, no_hp, alamat) VALUES
 (1, 2,    'Rina Marlina',  '081200000001', 'Desa Cipicung, Kec. Cipicung'),
 (2, 3,    'Siti Aisyah',   '081200000002', 'Desa Cipicung, Kec. Cipicung'),
 (3, NULL, 'Budi Santoso',  '081200000003', 'Desa Cipicung, Kec. Cipicung'),
 (4, NULL, 'Dewi Lestari',  '081200000004', 'Desa Cipicung, Kec. Cipicung'),
 (5, NULL, 'Agus Salim',    '081200000005', 'Desa Cipicung, Kec. Cipicung'),
 (6, NULL, 'Nurul Hidayah', '081200000006', NULL);

INSERT INTO ukuran_badan (id_ukuran, id_pelanggan, tgl_ukur, panjang_baju, lebar_bahu, lingkar_leher, lingkar_badan,
                          panjang_lengan, jenis_lengan, panjang_celana, lingkar_pinggang, lingkar_panggul, panjang_pesak,
                          lingkar_paha, lingkar_lutut, lingkar_bawah, catatan) VALUES
 (1, 1, '2026-05-20', 74.0, 40.0, 18.0, 58.0, 24.0, 'PENDEK', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Ukuran atasan untuk kemeja batik'),
 (2, 1, '2026-05-20', NULL, NULL, NULL, NULL, NULL, NULL, 98.0, 70.0, 94.0, 26.0, 56.0, 40.0, 36.0, 'Ukuran celana bahan'),
 (3, 2, '2026-05-21', 62.0, 36.0, 15.0, 48.0, 56.0, 'PANJANG', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Untuk kebaya'),
 (4, 3, '2026-05-22', 76.0, 44.0, 19.5, 62.0, 62.0, 'PANJANG', 100.0, 78.0, 98.0, 28.0, 60.0, 42.0, 38.0, NULL),
 (5, 4, '2026-05-23', 64.0, 37.0, 15.5, 50.0, 22.0, 'PENDEK', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
 (6, 5, '2026-05-24', NULL, NULL, NULL, NULL, NULL, NULL, 102.0, 82.0, 100.0, 29.0, 61.0, 43.0, 39.0, 'Celana kerja');

INSERT INTO aturan_rekomendasi (id_aturan, bahan_kain, jenis_acara, jenis_pengguna, nama_model, deskripsi_model, padanan_bawahan) VALUES
 (1, 'Batik',  'Formal',     'PRIA',   'Kemeja Batik Lengan Panjang', 'Kerah tegak, kancing penuh, lengan panjang manset', 'Celana bahan hitam/navy, panjang penuh'),
 (2, 'Batik',  'Kasual',     'PRIA',   'Kemeja Batik Lengan Pendek',  'Kerah standar, kancing penuh, lengan pendek, potongan lurus', 'Celana chino atau jeans gelap'),
 (3, 'Batik',  'Formal',     'WANITA', 'Blus Batik Kerah Shanghai',   'Kerah shanghai, kancing depan, lengan 3/4', 'Rok span atau celana bahan hitam'),
 (4, 'Denim',  'Kasual',     'PRIA',   'Kemeja Denim Lengan Panjang', 'Kerah kemeja, dua saku dada, kancing penuh', 'Celana jeans atau chino krem'),
 (5, 'Denim',  'Kasual',     'WANITA', 'Rok Denim A-Line',            'Pinggang tinggi, potongan A, panjang selutut', 'Atasan polos atau kaus'),
 (6, 'Polos',  'Formal',     'PRIA',   'Kemeja Polos Slim Fit',       'Kerah klasik, potongan ramping, satu saku dada', 'Celana bahan abu-abu/hitam'),
 (7, 'Sutra',  'Pernikahan', 'WANITA', 'Kebaya Sutra Modern',         'Leher V, lengan panjang, potongan pas badan, kutu baru', 'Kain batik wiru atau rok panjang'),
 (8, 'Linen',  'Kasual',     'WANITA', 'Blus Linen Oversize',         'Potongan longgar, leher bulat, lengan 3/4', 'Celana kulot linen');

INSERT INTO pesanan (id_pesanan, kode_pesanan, id_pelanggan, id_ukuran, tgl_pesan, tgl_target, status, catatan) VALUES
 (1, 'FAK-20260525-001', 1, 1, '2026-05-25 09:10:00', '2026-06-05', 'Dijahit',          'Kain batik dari pelanggan'),
 (2, 'FAK-20260525-002', 1, 2, '2026-05-25 09:15:00', '2026-06-05', 'Dipotong',         NULL),
 (3, 'FAK-20260526-001', 2, 3, '2026-05-26 10:30:00', '2026-06-12', 'Menunggu Antrean','Untuk acara pernikahan kakak'),
 (4, 'FAK-20260527-001', 3, 4, '2026-05-27 13:00:00', '2026-06-08', 'Selesai',         NULL),
 (5, 'FAK-20260528-001', 4, 5, '2026-05-28 08:45:00', NULL,         'Diambil',          NULL),
 (6, 'FAK-20260529-001', 5, 6, '2026-05-29 15:20:00', '2026-06-10', 'Dibatalkan',       'Dibatalkan pelanggan');

INSERT INTO pesanan_detail (id_detail, id_pesanan, id_aturan, kategori, jenis_pakaian, jenis_bahan, model, jumlah, harga) VALUES
 (1, 1, 1,    'ATASAN',  'Kemeja', 'Batik',  'Kemeja Batik Lengan Panjang', 1, 150000),
 (2, 2, NULL, 'BAWAHAN', 'Celana', 'Bahan',  'Celana bahan lurus', 1, 120000),
 (3, 3, 7,    'ATASAN',  'Kebaya', 'Sutra',  'Kebaya Sutra Modern', 1, 350000),
 (4, 4, 1,    'ATASAN',  'Kemeja', 'Batik',  'Kemeja Batik Lengan Panjang', 2, 150000),
 (5, 4, NULL, 'BAWAHAN', 'Celana', 'Bahan',  'Celana bahan lurus', 1, 120000),
 (6, 5, 6,    'ATASAN',  'Kemeja', 'Polos',  'Kemeja Polos Slim Fit', 1, 130000),
 (7, 6, NULL, 'BAWAHAN', 'Celana', 'Bahan',  NULL, 1, 120000),
 (8, 3, NULL, 'BAWAHAN', 'Rok',    'Batik',  'Rok span', 1, 100000),
 (9, 5, NULL, 'BAWAHAN', 'Celana', 'Bahan',  NULL, 1, 120000);

INSERT INTO riwayat_status (id_riwayat, id_pesanan, id_pengguna, status_lama, status_baru, waktu, catatan) VALUES
 (1,  1, 1, NULL,               'Menunggu Antrean', '2026-05-25 09:10:00', 'Pesanan diterima'),
 (2,  1, 1, 'Menunggu Antrean', 'Dipotong',         '2026-05-26 08:00:00', NULL),
 (3,  1, 1, 'Dipotong',         'Dijahit',          '2026-05-28 09:30:00', NULL),
 (4,  2, 1, NULL,               'Menunggu Antrean', '2026-05-25 09:15:00', 'Pesanan diterima'),
 (5,  2, 1, 'Menunggu Antrean', 'Dipotong',         '2026-05-27 10:00:00', NULL),
 (6,  3, 1, NULL,               'Menunggu Antrean', '2026-05-26 10:30:00', 'Pesanan diterima'),
 (7,  4, 1, NULL,               'Menunggu Antrean', '2026-05-27 13:00:00', 'Pesanan diterima'),
 (8,  4, 1, 'Menunggu Antrean', 'Dipotong',         '2026-05-28 08:00:00', NULL),
 (9,  4, 1, 'Dipotong',         'Dijahit',          '2026-05-30 09:00:00', NULL),
 (10, 4, 1, 'Dijahit',          'Selesai',          '2026-06-04 16:00:00', 'Siap diambil'),
 (11, 5, 1, NULL,               'Menunggu Antrean', '2026-05-28 08:45:00', 'Pesanan diterima'),
 (12, 5, 1, 'Menunggu Antrean', 'Selesai',          '2026-05-29 11:00:00', NULL),
 (13, 5, 1, 'Selesai',          'Diambil',          '2026-05-30 10:00:00', 'Sudah diambil pelanggan'),
 (14, 6, 1, NULL,               'Menunggu Antrean', '2026-05-29 15:20:00', 'Pesanan diterima'),
 (15, 6, 1, 'Menunggu Antrean', 'Dibatalkan',       '2026-05-30 09:00:00', 'Pesanan dibatalkan');
