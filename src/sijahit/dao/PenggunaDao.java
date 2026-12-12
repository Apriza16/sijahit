package sijahit.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import sijahit.model.Pelanggan;
import sijahit.model.Pengguna;
import sijahit.util.Koneksi;

/** Akses data tabel pengguna (login dan registrasi). Semua query memakai PreparedStatement. */
public class PenggunaDao {

    private Pengguna petakan(ResultSet rs) throws SQLException {
        Pengguna p = new Pengguna();
        p.setIdPengguna(rs.getInt("id_pengguna"));
        p.setUsername(rs.getString("username"));
        p.setPasswordHash(rs.getString("password_hash"));
        p.setNamaLengkap(rs.getString("nama_lengkap"));
        p.setPeran(Pengguna.Peran.valueOf(rs.getString("peran")));
        p.setAktif(rs.getBoolean("aktif"));
        return p;
    }

    /** Mencari akun berdasarkan username; null bila tidak ada. */
    public Pengguna cariByUsername(String username) throws SQLException {
        String sql = "SELECT id_pengguna, username, password_hash, nama_lengkap, peran, aktif "
                   + "FROM pengguna WHERE username = ?";
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    /** id_pelanggan milik akun (0 bila akun tidak terkait pelanggan, mis. Admin). */
    public int idPelangganDari(int idPengguna) throws SQLException {
        String sql = "SELECT id_pelanggan FROM pelanggan WHERE id_pengguna = ?";
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public boolean usernameAda(String username) throws SQLException {
        String sql = "SELECT 1 FROM pengguna WHERE username = ?";
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    /**
     * Registrasi pelanggan: menyimpan akun (tabel pengguna) dan profil (tabel pelanggan)
     * dalam SATU transaksi. Bila salah satu gagal, keduanya dibatalkan (rollback).
     */
    public void daftarPelanggan(Pengguna akun, Pelanggan profil) throws SQLException {
        String sqlAkun = "INSERT INTO pengguna (username, password_hash, nama_lengkap, peran) VALUES (?, ?, ?, 'PELANGGAN')";
        String sqlProfil = "INSERT INTO pelanggan (id_pengguna, nama, no_hp, alamat) VALUES (?, ?, ?, ?)";
        try (Connection con = Koneksi.ambil()) {
            con.setAutoCommit(false);
            try {
                int idBaru;
                try (PreparedStatement ps = con.prepareStatement(sqlAkun, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, akun.getUsername());
                    ps.setString(2, akun.getPasswordHash());
                    ps.setString(3, akun.getNamaLengkap());
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) {
                        k.next();
                        idBaru = k.getInt(1);
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(sqlProfil)) {
                    ps.setInt(1, idBaru);
                    ps.setString(2, profil.getNama());
                    ps.setString(3, profil.getNoHp());
                    ps.setString(4, profil.getAlamat());
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
