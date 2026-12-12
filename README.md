# SIJAHIT - Sistem Informasi Monitoring Pesanan Jahit

Aplikasi desktop Java Swing + MySQL/MariaDB (proyek Pemrograman Desktop, Tahap 2).
Mahasiswa: Apriza Qodri Rodhiyalloh (20250810102) - TINFC-2025-04.

## Kebutuhan
- JDK 17, Apache NetBeans (proyek Java with Ant)
- XAMPP (MySQL/MariaDB, port 3306)

## Cara menjalankan
1. Jalankan MySQL pada XAMPP Control Panel.
2. Buka phpMyAdmin > tab SQL, jalankan seluruh isi `sql/sijahit_tahap2.sql` (membuat db_sijahit + data uji).
3. Periksa `db.properties` (url, user, password sesuai komputer Anda).
4. NetBeans: File > Open Project > pilih folder ini > Run (F6). Main class: `sijahit.Main`.
   Tanpa NetBeans: `build.sh` (Linux/macOS) atau `build.bat` (Windows), lalu `java -jar dist/SIJAHIT.jar`.

## Akun uji (sandi tersimpan sebagai hash PBKDF2)
| Username | Sandi        | Peran     |
|----------|--------------|-----------|
| admin    | Admin#2026   | ADMIN     |
| rina     | Rina#2026    | PELANGGAN |
| siti     | Siti#2026    | PELANGGAN |

## Struktur (Model - DAO - View)
- `sijahit.model`  : 7 kelas entitas (Pengguna, Pelanggan, UkuranBadan, Pesanan, PesananDetail, RiwayatStatus, AturanRekomendasi)
- `sijahit.dao`    : 5 kelas akses data (PenggunaDao, PelangganDao, UkuranBadanDao, AturanRekomendasiDao, PesananDao) - semua query memakai PreparedStatement
- `sijahit.view`   : form Swing (tanpa SQL)
- `sijahit.util`   : Koneksi (membaca db.properties), PasswordUtil (PBKDF2), Validasi, Sesi, Ui, GalatDb

## Uji otomatis
Folder `uji/` berisi `UjiDao.java` dan `UjiGui.java` (menjalankan form sungguhan, memerlukan layar/Xvfb).
