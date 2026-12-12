package sijahit.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import sijahit.model.Pelanggan;
import sijahit.util.Koneksi;

/** CRUD dan pencarian tabel pelanggan (modul master 1). */
public class PelangganDao {

    private static final String KOLOM = "id_pelanggan, id_pengguna, nama, no_hp, alamat";

    private Pelanggan petakan(ResultSet rs) throws SQLException {
        Pelanggan p = new Pelanggan();
        p.setIdPelanggan(rs.getInt("id_pelanggan"));
        int idp = rs.getInt("id_pengguna");
        p.setIdPengguna(rs.wasNull() ? null : idp);
        p.setNama(rs.getString("nama"));
        p.setNoHp(rs.getString("no_hp"));
        p.setAlamat(rs.getString("alamat"));
        return p;
    }

    public List<Pelanggan> semua() throws SQLException { return cari(""); }

    /** Mencari berdasarkan nama atau nomor HP (kosong = tampilkan semua). */
    public List<Pelanggan> cari(String kata) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM pelanggan WHERE nama LIKE ? OR no_hp LIKE ? ORDER BY nama";
        List<Pelanggan> hasil = new ArrayList<>();
        String pola = "%" + (kata == null ? "" : kata.trim()) + "%";
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(petakan(rs));
            }
        }
        return hasil;
    }

    public Pelanggan cariById(int id) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM pelanggan WHERE id_pelanggan = ?";
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? petakan(rs) : null; }
        }
    }

    /** Create */
    public int tambah(Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan (nama, no_hp, alamat) VALUES (?, ?, ?)";
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoHp());
            if (p.getAlamat() == null || p.getAlamat().trim().isEmpty()) ps.setNull(3, Types.VARCHAR);
            else ps.setString(3, p.getAlamat());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { k.next(); return k.getInt(1); }
        }
    }

    /** Update */
    public int ubah(Pelanggan p) throws SQLException {
        String sql = "UPDATE pelanggan SET nama = ?, no_hp = ?, alamat = ? WHERE id_pelanggan = ?";
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoHp());
            if (p.getAlamat() == null || p.getAlamat().trim().isEmpty()) ps.setNull(3, Types.VARCHAR);
            else ps.setString(3, p.getAlamat());
            ps.setInt(4, p.getIdPelanggan());
            return ps.executeUpdate();
        }
    }

    /** Delete (gagal dengan kode 1451 bila pelanggan masih punya pesanan). */
    public int hapus(int id) throws SQLException {
        String sql = "DELETE FROM pelanggan WHERE id_pelanggan = ?";
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }
}
