package sijahit.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import sijahit.model.UkuranBadan;
import sijahit.util.Koneksi;

/** CRUD dan pencarian tabel ukuran_badan (modul master 2). */
public class UkuranBadanDao {

    private static final String SELECT =
        "SELECT u.*, p.nama AS nama_pelanggan FROM ukuran_badan u JOIN pelanggan p ON p.id_pelanggan = u.id_pelanggan ";

    private UkuranBadan petakan(ResultSet rs) throws SQLException {
        UkuranBadan u = new UkuranBadan();
        u.setIdUkuran(rs.getInt("id_ukuran"));
        u.setIdPelanggan(rs.getInt("id_pelanggan"));
        u.setTglUkur(rs.getDate("tgl_ukur"));
        u.setPanjangBaju(rs.getBigDecimal("panjang_baju"));
        u.setLebarBahu(rs.getBigDecimal("lebar_bahu"));
        u.setLingkarLeher(rs.getBigDecimal("lingkar_leher"));
        u.setLingkarBadan(rs.getBigDecimal("lingkar_badan"));
        u.setPanjangLengan(rs.getBigDecimal("panjang_lengan"));
        u.setJenisLengan(rs.getString("jenis_lengan"));
        u.setPanjangCelana(rs.getBigDecimal("panjang_celana"));
        u.setLingkarPinggang(rs.getBigDecimal("lingkar_pinggang"));
        u.setLingkarPanggul(rs.getBigDecimal("lingkar_panggul"));
        u.setPanjangPesak(rs.getBigDecimal("panjang_pesak"));
        u.setLingkarPaha(rs.getBigDecimal("lingkar_paha"));
        u.setLingkarLutut(rs.getBigDecimal("lingkar_lutut"));
        u.setLingkarBawah(rs.getBigDecimal("lingkar_bawah"));
        u.setCatatan(rs.getString("catatan"));
        u.setNamaPelanggan(rs.getString("nama_pelanggan"));
        return u;
    }

    /**
     * Pencarian berdasarkan nama pelanggan atau catatan. Bila idPelanggan > 0
     * (peran Pelanggan), hasil dibatasi pada ukuran milik pelanggan tersebut.
     */
    public List<UkuranBadan> cari(String kata, int idPelanggan) throws SQLException {
        String sql = SELECT + "WHERE (p.nama LIKE ? OR IFNULL(u.catatan,'') LIKE ?) "
                   + (idPelanggan > 0 ? "AND u.id_pelanggan = ? " : "")
                   + "ORDER BY u.tgl_ukur DESC, u.id_ukuran DESC";
        List<UkuranBadan> hasil = new ArrayList<>();
        String pola = "%" + (kata == null ? "" : kata.trim()) + "%";
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            if (idPelanggan > 0) ps.setInt(3, idPelanggan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(petakan(rs));
            }
        }
        return hasil;
    }

    /** Riwayat ukuran satu pelanggan (dipakai combo "ukuran dipakai" di form pesanan). */
    public List<UkuranBadan> daftarUntuk(int idPelanggan) throws SQLException {
        String sql = SELECT + "WHERE u.id_pelanggan = ? ORDER BY u.tgl_ukur DESC, u.id_ukuran DESC";
        List<UkuranBadan> hasil = new ArrayList<>();
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPelanggan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(petakan(rs));
            }
        }
        return hasil;
    }

    private void isi(PreparedStatement ps, UkuranBadan u) throws SQLException {
        ps.setInt(1, u.getIdPelanggan());
        ps.setDate(2, u.getTglUkur());
        BigDecimal[] v = { u.getPanjangBaju(), u.getLebarBahu(), u.getLingkarLeher(), u.getLingkarBadan(), u.getPanjangLengan() };
        int i = 3;
        for (BigDecimal b : v) { if (b == null) ps.setNull(i++, Types.DECIMAL); else ps.setBigDecimal(i++, b); }
        if (u.getJenisLengan() == null) ps.setNull(i++, Types.VARCHAR); else ps.setString(i++, u.getJenisLengan());
        BigDecimal[] w = { u.getPanjangCelana(), u.getLingkarPinggang(), u.getLingkarPanggul(), u.getPanjangPesak(),
                           u.getLingkarPaha(), u.getLingkarLutut(), u.getLingkarBawah() };
        for (BigDecimal b : w) { if (b == null) ps.setNull(i++, Types.DECIMAL); else ps.setBigDecimal(i++, b); }
        if (u.getCatatan() == null || u.getCatatan().trim().isEmpty()) ps.setNull(i, Types.VARCHAR);
        else ps.setString(i, u.getCatatan());
    }

    /** Create */
    public int tambah(UkuranBadan u) throws SQLException {
        String sql = "INSERT INTO ukuran_badan (id_pelanggan, tgl_ukur, panjang_baju, lebar_bahu, lingkar_leher, "
                   + "lingkar_badan, panjang_lengan, jenis_lengan, panjang_celana, lingkar_pinggang, lingkar_panggul, "
                   + "panjang_pesak, lingkar_paha, lingkar_lutut, lingkar_bawah, catatan) "
                   + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isi(ps, u);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { k.next(); return k.getInt(1); }
        }
    }

    /** Update */
    public int ubah(UkuranBadan u) throws SQLException {
        String sql = "UPDATE ukuran_badan SET id_pelanggan=?, tgl_ukur=?, panjang_baju=?, lebar_bahu=?, lingkar_leher=?, "
                   + "lingkar_badan=?, panjang_lengan=?, jenis_lengan=?, panjang_celana=?, lingkar_pinggang=?, "
                   + "lingkar_panggul=?, panjang_pesak=?, lingkar_paha=?, lingkar_lutut=?, lingkar_bawah=?, catatan=? "
                   + "WHERE id_ukuran=?";
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql)) {
            isi(ps, u);
            ps.setInt(17, u.getIdUkuran());
            return ps.executeUpdate();
        }
    }

    /** Delete (pesanan yang memakainya tidak ikut terhapus; id_ukuran-nya menjadi NULL). */
    public int hapus(int id) throws SQLException {
        String sql = "DELETE FROM ukuran_badan WHERE id_ukuran = ?";
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }
}
