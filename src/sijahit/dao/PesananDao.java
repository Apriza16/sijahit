package sijahit.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import sijahit.model.Pesanan;
import sijahit.model.PesananDetail;
import sijahit.model.RiwayatStatus;
import sijahit.util.Koneksi;

/**
 * Transaksi master-detail pesanan jahit. Penyimpanan pesanan, itemnya, dan status awal
 * dilakukan dalam SATU transaksi: setAutoCommit(false) -> commit(), atau rollback() bila gagal.
 */
public class PesananDao {

    public static final String[] ALUR_STATUS = { "Menunggu Antrean", "Dipotong", "Dijahit", "Selesai", "Diambil" };

    // ------------------------------------------------------------------ TRANSAKSI: simpan
    /** Menyimpan pesanan + semua item + riwayat status awal. Mengembalikan kode pesanan. */
    public String simpan(Pesanan p, int idPengguna) throws SQLException {
        if (p.getDetail() == null || p.getDetail().isEmpty())
            throw new SQLException("Pesanan harus memuat minimal satu item.");
        try (Connection con = Koneksi.ambil()) {
            con.setAutoCommit(false);                       // mulai transaksi
            try {
                String kode = buatKode(con);
                int idPesanan;
                String sqlHeader = "INSERT INTO pesanan (kode_pesanan, id_pelanggan, id_ukuran, tgl_target, catatan) "
                                 + "VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sqlHeader, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, kode);
                    ps.setInt(2, p.getIdPelanggan());
                    if (p.getIdUkuran() == null) ps.setNull(3, Types.INTEGER); else ps.setInt(3, p.getIdUkuran());
                    if (p.getTglTarget() == null) ps.setNull(4, Types.DATE); else ps.setDate(4, p.getTglTarget());
                    if (p.getCatatan() == null || p.getCatatan().trim().isEmpty()) ps.setNull(5, Types.VARCHAR);
                    else ps.setString(5, p.getCatatan());
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) { k.next(); idPesanan = k.getInt(1); }
                }
                simpanDetail(con, idPesanan, p.getDetail());   // addBatch
                catatRiwayat(con, idPesanan, idPengguna, null, "Menunggu Antrean", "Pesanan diterima");
                con.commit();                                  // semua berhasil -> permanen
                return kode;
            } catch (SQLException | RuntimeException e) {
                con.rollback();                                // ada yang gagal -> batalkan semua
                throw e;
            }
        }
    }

    private String buatKode(Connection con) throws SQLException {
        String awalan = "FAK-" + new SimpleDateFormat("yyyyMMdd").format(new Date()) + "-";
        String sql = "SELECT COUNT(*) FROM pesanan WHERE kode_pesanan LIKE ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, awalan + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return awalan + String.format("%03d", rs.getInt(1) + 1);
            }
        }
    }

    private void simpanDetail(Connection con, int idPesanan, List<PesananDetail> daftar) throws SQLException {
        String sql = "INSERT INTO pesanan_detail (id_pesanan, id_aturan, kategori, jenis_pakaian, jenis_bahan, model, jumlah, harga) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (PesananDetail d : daftar) {
                ps.setInt(1, idPesanan);
                if (d.getIdAturan() == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, d.getIdAturan());
                ps.setString(3, d.getKategori());
                ps.setString(4, d.getJenisPakaian());
                ps.setString(5, d.getJenisBahan());
                if (d.getModel() == null || d.getModel().trim().isEmpty()) ps.setNull(6, Types.VARCHAR);
                else ps.setString(6, d.getModel());
                ps.setInt(7, d.getJumlah());
                ps.setBigDecimal(8, d.getHarga());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void catatRiwayat(Connection con, int idPesanan, int idPengguna, String lama, String baru, String catatan)
            throws SQLException {
        String sql = "INSERT INTO riwayat_status (id_pesanan, id_pengguna, status_lama, status_baru, catatan) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPesanan);
            ps.setInt(2, idPengguna);
            if (lama == null) ps.setNull(3, Types.VARCHAR); else ps.setString(3, lama);
            ps.setString(4, baru);
            if (catatan == null || catatan.trim().isEmpty()) ps.setNull(5, Types.VARCHAR); else ps.setString(5, catatan);
            ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------------ TRANSAKSI: ubah status
    /** Mengubah status + mencatat riwayat dalam satu transaksi. Baris pesanan dikunci (FOR UPDATE). */
    public void ubahStatus(int idPesanan, String statusBaru, String catatan, int idPengguna) throws SQLException {
        try (Connection con = Koneksi.ambil()) {
            con.setAutoCommit(false);
            try {
                String lama;
                try (PreparedStatement ps = con.prepareStatement("SELECT status FROM pesanan WHERE id_pesanan = ? FOR UPDATE")) {
                    ps.setInt(1, idPesanan);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Pesanan tidak ditemukan.");
                        lama = rs.getString(1);
                    }
                }
                if (lama.equals(statusBaru)) throw new SQLException("Status sudah \"" + statusBaru + "\".");
                if (lama.equals("Dibatalkan")) throw new SQLException("Pesanan yang dibatalkan tidak dapat diubah statusnya.");
                try (PreparedStatement ps = con.prepareStatement("UPDATE pesanan SET status = ? WHERE id_pesanan = ?")) {
                    ps.setString(1, statusBaru);
                    ps.setInt(2, idPesanan);
                    ps.executeUpdate();
                }
                catatRiwayat(con, idPesanan, idPengguna, lama, statusBaru, catatan);
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** Membatalkan pesanan (hanya sebelum selesai). */
    public void batalkan(int idPesanan, int idPengguna) throws SQLException {
        String sql = "SELECT status FROM pesanan WHERE id_pesanan = ?";
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPesanan);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Pesanan tidak ditemukan.");
                String s = rs.getString(1);
                if (s.equals("Selesai") || s.equals("Diambil"))
                    throw new SQLException("Pesanan yang sudah selesai atau diambil tidak dapat dibatalkan.");
            }
        }
        ubahStatus(idPesanan, "Dibatalkan", "Pesanan dibatalkan", idPengguna);
    }

    // ------------------------------------------------------------------ TRANSAKSI: ubah pesanan
    /** Memperbarui target, catatan, dan seluruh item (termasuk harga) dalam satu transaksi. */
    public void perbarui(Pesanan p) throws SQLException {
        if (p.getDetail() == null || p.getDetail().isEmpty())
            throw new SQLException("Pesanan harus memuat minimal satu item.");
        try (Connection con = Koneksi.ambil()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement("UPDATE pesanan SET tgl_target = ?, catatan = ? WHERE id_pesanan = ?")) {
                    if (p.getTglTarget() == null) ps.setNull(1, Types.DATE); else ps.setDate(1, p.getTglTarget());
                    if (p.getCatatan() == null || p.getCatatan().trim().isEmpty()) ps.setNull(2, Types.VARCHAR);
                    else ps.setString(2, p.getCatatan());
                    ps.setInt(3, p.getIdPesanan());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement("DELETE FROM pesanan_detail WHERE id_pesanan = ?")) {
                    ps.setInt(1, p.getIdPesanan());
                    ps.executeUpdate();
                }
                simpanDetail(con, p.getIdPesanan(), p.getDetail());
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // ------------------------------------------------------------------ BACA
    private Pesanan petakan(ResultSet rs) throws SQLException {
        Pesanan p = new Pesanan();
        p.setIdPesanan(rs.getInt("id_pesanan"));
        p.setKodePesanan(rs.getString("kode_pesanan"));
        p.setIdPelanggan(rs.getInt("id_pelanggan"));
        int u = rs.getInt("id_ukuran");
        p.setIdUkuran(rs.wasNull() ? null : u);
        p.setTglPesan(rs.getTimestamp("tgl_pesan"));
        p.setTglTarget(rs.getDate("tgl_target"));
        p.setStatus(rs.getString("status"));
        p.setCatatan(rs.getString("catatan"));
        p.setNamaPelanggan(rs.getString("nama_pelanggan"));
        return p;
    }

    /**
     * Daftar pesanan. status null/"Semua" = semua status; idPelanggan > 0 membatasi pada satu pelanggan;
     * kata dicocokkan dengan kode pesanan atau nama pelanggan.
     */
    public List<Pesanan> cari(String status, String kata, int idPelanggan) throws SQLException {
        boolean pakaiStatus = status != null && !status.equals("Semua");
        String sql = "SELECT p.*, pl.nama AS nama_pelanggan FROM pesanan p JOIN pelanggan pl ON pl.id_pelanggan = p.id_pelanggan "
                   + "WHERE (p.kode_pesanan LIKE ? OR pl.nama LIKE ?) "
                   + (pakaiStatus ? "AND p.status = ? " : "")
                   + (idPelanggan > 0 ? "AND p.id_pelanggan = ? " : "")
                   + "ORDER BY p.tgl_pesan DESC, p.id_pesanan DESC";
        List<Pesanan> hasil = new ArrayList<>();
        String pola = "%" + (kata == null ? "" : kata.trim()) + "%";
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, pola);
            ps.setString(i++, pola);
            if (pakaiStatus) ps.setString(i++, status);
            if (idPelanggan > 0) ps.setInt(i, idPelanggan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(petakan(rs));
            }
        }
        return hasil;
    }

    public List<PesananDetail> detailDari(int idPesanan) throws SQLException {
        String sql = "SELECT id_detail, id_pesanan, id_aturan, kategori, jenis_pakaian, jenis_bahan, model, jumlah, harga "
                   + "FROM pesanan_detail WHERE id_pesanan = ? ORDER BY id_detail";
        List<PesananDetail> hasil = new ArrayList<>();
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPesanan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PesananDetail d = new PesananDetail();
                    d.setIdDetail(rs.getInt("id_detail"));
                    d.setIdPesanan(rs.getInt("id_pesanan"));
                    int a = rs.getInt("id_aturan");
                    d.setIdAturan(rs.wasNull() ? null : a);
                    d.setKategori(rs.getString("kategori"));
                    d.setJenisPakaian(rs.getString("jenis_pakaian"));
                    d.setJenisBahan(rs.getString("jenis_bahan"));
                    d.setModel(rs.getString("model"));
                    d.setJumlah(rs.getInt("jumlah"));
                    d.setHarga(rs.getBigDecimal("harga"));
                    hasil.add(d);
                }
            }
        }
        return hasil;
    }

    public List<RiwayatStatus> riwayatDari(int idPesanan) throws SQLException {
        String sql = "SELECT r.*, u.nama_lengkap FROM riwayat_status r JOIN pengguna u ON u.id_pengguna = r.id_pengguna "
                   + "WHERE r.id_pesanan = ? ORDER BY r.waktu, r.id_riwayat";
        List<RiwayatStatus> hasil = new ArrayList<>();
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPesanan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RiwayatStatus r = new RiwayatStatus();
                    r.setIdRiwayat(rs.getInt("id_riwayat"));
                    r.setIdPesanan(rs.getInt("id_pesanan"));
                    r.setIdPengguna(rs.getInt("id_pengguna"));
                    r.setStatusLama(rs.getString("status_lama"));
                    r.setStatusBaru(rs.getString("status_baru"));
                    r.setWaktu(rs.getTimestamp("waktu"));
                    r.setCatatan(rs.getString("catatan"));
                    r.setNamaPetugas(rs.getString("nama_lengkap"));
                    hasil.add(r);
                }
            }
        }
        return hasil;
    }

    /** Jumlah pesanan per status (untuk kartu ringkasan Admin). */
    public Map<String, Integer> ringkasanPerStatus() throws SQLException {
        Map<String, Integer> peta = new LinkedHashMap<>();
        for (String s : ALUR_STATUS) peta.put(s, 0);
        peta.put("Dibatalkan", 0);
        String sql = "SELECT status, COUNT(*) FROM pesanan GROUP BY status";
        try (Connection con = Koneksi.ambil();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) peta.put(rs.getString(1), rs.getInt(2));
        }
        return peta;
    }
}
