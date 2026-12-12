package sijahit.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Menyediakan koneksi basis data. Alamat, nama pengguna, dan sandi dibaca
 * dari berkas db.properties (bukan ditulis di kode), sehingga aplikasi dapat
 * dipindah ke komputer lain tanpa kompilasi ulang.
 */
public final class Koneksi {
    private static final String BERKAS_BAWAAN = "db.properties";
    private static Properties konfig;

    private Koneksi() { }

    private static synchronized Properties muatKonfig() throws SQLException {
        if (konfig != null) return konfig;
        // 1) berkas di folder kerja/samping JAR, 2) cadangan di classpath
        Properties p = new Properties();
        String jalur = System.getProperty("sijahit.db", BERKAS_BAWAAN);
        try (InputStream in = new FileInputStream(jalur)) {
            p.load(in);
        } catch (IOException e) {
            try (InputStream in = Koneksi.class.getResourceAsStream("/" + BERKAS_BAWAAN)) {
                if (in == null) throw new SQLException("Berkas db.properties tidak ditemukan.");
                p.load(in);
            } catch (IOException e2) {
                throw new SQLException("Gagal membaca db.properties: " + e2.getMessage(), e2);
            }
        }
        konfig = p;
        return konfig;
    }

    /** Membuka koneksi baru. Pemanggil wajib menutupnya (try-with-resources). */
    public static Connection ambil() throws SQLException {
        Properties p = muatKonfig();
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.user"),
                p.getProperty("db.password", ""));
    }
}
