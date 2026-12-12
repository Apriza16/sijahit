package sijahit.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import sijahit.model.AturanRekomendasi;
import sijahit.util.Koneksi;

/** CRUD, pencarian, dan mesin rekomendasi tabel aturan_rekomendasi (modul master 3). */
public class AturanRekomendasiDao {

    private static final String KOLOM =
        "id_aturan, bahan_kain, jenis_acara, jenis_pengguna, nama_model, deskripsi_model, padanan_bawahan";

    private AturanRekomendasi petakan(ResultSet rs) throws SQLException {
        AturanRekomendasi a = new AturanRekomendasi();
        a.setIdAturan(rs.getInt("id_aturan"));
        a.setBahanKain(rs.getString("bahan_kain"));
        a.setJenisAcara(rs.getString("jenis_acara"));
        a.setJenisPengguna(rs.getString("jenis_pengguna"));
        a.setNamaModel(rs.getString("nama_model"));
        a.setDeskripsiModel(rs.getString("deskripsi_model"));
        a.setPadananBawahan(rs.getString("padanan_bawahan"));
        return a;
    }

    public List<AturanRekomendasi> cari(String kata) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM aturan_rekomendasi WHERE bahan_kain LIKE ? OR jenis_acara LIKE ? "
                   + "OR nama_model LIKE ? ORDER BY bahan_kain, jenis_acara, nama_model";
        List<AturanRekomendasi> hasil = new ArrayList<>();
        String pola = "%" + (kata == null ? "" : kata.trim()) + "%";
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pola); ps.setString(2, pola); ps.setString(3, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(petakan(rs));
            }
        }
        return hasil;
    }

    /** Mesin rekomendasi: aturan yang cocok dengan bahan, acara, dan pengguna (PRIA/WANITA). */
    public List<AturanRekomendasi> rekomendasi(String bahan, String acara, String pengguna) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM aturan_rekomendasi "
                   + "WHERE bahan_kain = ? AND jenis_acara = ? AND jenis_pengguna = ? ORDER BY nama_model";
        List<AturanRekomendasi> hasil = new ArrayList<>();
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, bahan); ps.setString(2, acara); ps.setString(3, pengguna);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(petakan(rs));
            }
        }
        return hasil;
    }

    /** Nilai unik sebuah kolom kondisi, untuk mengisi combo (kolom ditentukan dari daftar tetap, bukan masukan pengguna). */
    public List<String> daftarNilai(boolean bahan) throws SQLException {
        String sql = bahan ? "SELECT DISTINCT bahan_kain FROM aturan_rekomendasi ORDER BY 1"
                           : "SELECT DISTINCT jenis_acara FROM aturan_rekomendasi ORDER BY 1";
        List<String> hasil = new ArrayList<>();
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(rs.getString(1));
        }
        return hasil;
    }

    private void isi(PreparedStatement ps, AturanRekomendasi a) throws SQLException {
        ps.setString(1, a.getBahanKain());
        ps.setString(2, a.getJenisAcara());
        ps.setString(3, a.getJenisPengguna());
        ps.setString(4, a.getNamaModel());
        ps.setString(5, a.getDeskripsiModel());
        if (a.getPadananBawahan() == null || a.getPadananBawahan().trim().isEmpty()) ps.setNull(6, Types.VARCHAR);
        else ps.setString(6, a.getPadananBawahan());
    }

    /** Create */
    public int tambah(AturanRekomendasi a) throws SQLException {
        String sql = "INSERT INTO aturan_rekomendasi (bahan_kain, jenis_acara, jenis_pengguna, nama_model, "
                   + "deskripsi_model, padanan_bawahan) VALUES (?,?,?,?,?,?)";
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isi(ps, a);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { k.next(); return k.getInt(1); }
        }
    }

    /** Update */
    public int ubah(AturanRekomendasi a) throws SQLException {
        String sql = "UPDATE aturan_rekomendasi SET bahan_kain=?, jenis_acara=?, jenis_pengguna=?, nama_model=?, "
                   + "deskripsi_model=?, padanan_bawahan=? WHERE id_aturan=?";
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql)) {
            isi(ps, a);
            ps.setInt(7, a.getIdAturan());
            return ps.executeUpdate();
        }
    }

    /** Delete (item pesanan yang mengacu aturan ini tidak terhapus; id_aturan-nya menjadi NULL). */
    public int hapus(int id) throws SQLException {
        String sql = "DELETE FROM aturan_rekomendasi WHERE id_aturan = ?";
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }
}
