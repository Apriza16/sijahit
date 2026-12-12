package sijahit.util;

import java.sql.SQLException;

/** Mengubah SQLException menjadi pesan yang dapat dipahami pengguna. */
public final class GalatDb {
    private GalatDb() { }

    public static String pesan(SQLException e) {
        switch (e.getErrorCode()) {
            case 1062: return "Data sudah ada (nilai unik ganda). Periksa kembali isian Anda.";
            case 1451: return "Data tidak dapat dihapus karena masih dipakai oleh data lain.";
            case 1452: return "Data rujukan tidak ditemukan (relasi tidak valid).";
            case 4025: case 3819: return "Nilai melanggar aturan basis data (misalnya jumlah harus lebih dari 0).";
            case 1045: return "Gagal masuk ke basis data: nama pengguna atau sandi di db.properties salah.";
            case 1049: return "Basis data tidak ditemukan. Jalankan skrip .sql terlebih dahulu.";
            default:
                String sqlState = e.getSQLState() == null ? "" : e.getSQLState();
                if (sqlState.startsWith("08") || e.getMessage().toLowerCase().contains("connect"))
                    return "Tidak dapat terhubung ke basis data. Pastikan MySQL/XAMPP sudah dijalankan.";
                return "Terjadi kesalahan basis data: " + e.getMessage();
        }
    }
}
