import java.io.PrintWriter;
import java.sql.*;
import java.util.List;
import sijahit.dao.*;
import sijahit.model.*;
import sijahit.util.*;

/** Uji fungsi lapisan DAO terhadap basis data nyata. Keluaran: uji_dao.txt (KODE|KF|FUNGSI|HARAPAN|HASIL|BUKTI). */
public class UjiDao {
    static PrintWriter out;
    static void cek(String kode, String kf, String fungsi, String harap, boolean ok, String bukti) {
        out.println(kode + "|" + kf + "|" + fungsi + "|" + harap + "|" + (ok ? "Berhasil" : "Gagal") + "|" + bukti);
        System.out.println((ok ? "[OK]    " : "[GAGAL] ") + kode + " " + fungsi + " -> " + bukti);
    }
    static int hitung(String tabel) throws Exception {
        try (Connection c = Koneksi.ambil(); PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM " + tabel); ResultSet r = p.executeQuery()) { r.next(); return r.getInt(1); }
    }

    public static void main(String[] a) throws Exception {
        out = new PrintWriter("uji_dao.txt", "UTF-8");
        PenggunaDao pd = new PenggunaDao(); PelangganDao pl = new PelangganDao(); UkuranBadanDao ud = new UkuranBadanDao();
        AturanRekomendasiDao ad = new AturanRekomendasiDao(); PesananDao ps = new PesananDao();

        // U03 hash
        Pengguna adm = pd.cariByUsername("admin");
        boolean hashFormat = adm.getPasswordHash().matches("65536:[A-Za-z0-9+/=]+:[A-Za-z0-9+/=]+") && !adm.getPasswordHash().contains("Admin#2026");
        boolean benar = PasswordUtil.verifikasi("Admin#2026".toCharArray(), adm.getPasswordHash());
        boolean salah = !PasswordUtil.verifikasi("salah123".toCharArray(), adm.getPasswordHash());
        boolean unik = !PasswordUtil.hash("x12345".toCharArray()).equals(PasswordUtil.hash("x12345".toCharArray()));
        cek("U03", "KF-01", "Sandi disimpan sebagai hash (PBKDF2 + salt) dan diverifikasi saat login",
            "Kolom password_hash berisi iterasi:salt:hash; sandi benar lolos, sandi salah ditolak",
            hashFormat && benar && salah && unik, "format hash sesuai=" + hashFormat + ", sandi benar=" + benar + ", sandi salah ditolak=" + salah + ", salt acak (dua hash sandi sama berbeda)=" + unik);

        // U05 registrasi + rollback
        int p0 = hitung("pengguna"), l0 = hitung("pelanggan");
        Pengguna ak = new Pengguna(); ak.setUsername("uji_baru"); ak.setNamaLengkap("Penguji Baru"); ak.setPasswordHash(PasswordUtil.hash("Uji#1234".toCharArray()));
        Pelanggan pr = new Pelanggan(); pr.setNama("Penguji Baru"); pr.setNoHp("081299990001"); pr.setAlamat("Cipicung");
        pd.daftarPelanggan(ak, pr);
        boolean okDaftar = hitung("pengguna") == p0 + 1 && hitung("pelanggan") == l0 + 1 && pd.idPelangganDari(pd.cariByUsername("uji_baru").getIdPengguna()) > 0;
        Pengguna ak2 = new Pengguna(); ak2.setUsername("uji_gagal"); ak2.setNamaLengkap("Gagal"); ak2.setPasswordHash("x");
        Pelanggan pr2 = new Pelanggan(); pr2.setNama("Gagal"); pr2.setNoHp(null);   // melanggar NOT NULL -> langkah ke-2 gagal
        boolean gagalTerjadi = false;
        try { pd.daftarPelanggan(ak2, pr2); } catch (SQLException e) { gagalTerjadi = true; }
        boolean rollbackOk = gagalTerjadi && pd.cariByUsername("uji_gagal") == null && hitung("pengguna") == p0 + 1;
        boolean ganda = false;
        try { pd.daftarPelanggan(ak, pr); } catch (SQLException e) { ganda = e.getErrorCode() == 1062; }
        cek("U05", "KF-02", "Registrasi akun pelanggan (akun + profil dalam satu transaksi)",
            "Akun dan profil tersimpan bersamaan; bila profil gagal, akun ikut dibatalkan; username ganda ditolak",
            okDaftar && rollbackOk && ganda, "tersimpan=" + okDaftar + ", rollback saat profil gagal=" + rollbackOk + ", username ganda ditolak=" + ganda);

        // U10 CRUD pelanggan
        Pelanggan t = new Pelanggan(); t.setNama("Pelanggan Uji CRUD"); t.setNoHp("081200000077"); t.setAlamat("Alamat uji");
        int id = pl.tambah(t);
        boolean ada = pl.cariById(id) != null;
        t.setIdPelanggan(id); t.setNama("Pelanggan Uji Diubah"); pl.ubah(t);
        boolean ubah = pl.cariById(id).getNama().equals("Pelanggan Uji Diubah");
        pl.hapus(id);
        boolean hapus = pl.cariById(id) == null;
        boolean tolak = false; String pesanTolak = "";
        try { pl.hapus(1); } catch (SQLException e) { tolak = e.getErrorCode() == 1451; pesanTolak = GalatDb.pesan(e); }
        cek("U10", "KF-03", "Ubah dan hapus pelanggan; hapus pelanggan yang masih punya pesanan ditolak",
            "Ubah dan hapus berhasil; pelanggan ber-pesanan tidak terhapus (FK RESTRICT) dengan pesan yang jelas",
            ada && ubah && hapus && tolak, "tambah=" + ada + ", ubah=" + ubah + ", hapus=" + hapus + ", hapus pelanggan ber-pesanan ditolak=" + tolak + " (\"" + pesanTolak + "\")");

        // U21 injeksi SQL
        int hasilInj = pl.cari("' OR '1'='1").size(), hasilInj2 = pl.cari("x'; DROP TABLE pelanggan; --").size();
        boolean tabelAda = hitung("pelanggan") > 0;
        cek("U21", "KNF-02", "Pencarian dengan masukan berbahaya (SQL injection) tidak dieksekusi sebagai perintah",
            "Masukan diperlakukan sebagai teks biasa lewat PreparedStatement: 0 hasil, tabel tetap ada",
            hasilInj == 0 && hasilInj2 == 0 && tabelAda, "cari \"' OR '1'='1\" = " + hasilInj + " baris; cari \"x'; DROP TABLE...\" = " + hasilInj2 + " baris; tabel pelanggan masih ada=" + tabelAda);

        // U11 ukuran
        UkuranBadan u = new UkuranBadan(); u.setIdPelanggan(3); u.setTglUkur(java.sql.Date.valueOf("2026-06-01")); u.setPanjangBaju(new java.math.BigDecimal("70.5")); u.setLingkarBadan(new java.math.BigDecimal("90")); u.setJenisLengan("PENDEK"); u.setCatatan("uji");
        int idU = ud.tambah(u);
        UkuranBadan baca = ud.daftarUntuk(3).stream().filter(x -> x.getIdUkuran() == idU).findFirst().orElse(null);
        boolean simpanOk = baca != null && baca.getPanjangBaju().compareTo(new java.math.BigDecimal("70.5")) == 0 && baca.getLebarBahu() == null;
        String g1 = Validasi.ukuranOpsional("-5", "Panjang baju"), g2 = Validasi.ukuranOpsional("abc", "Lebar bahu"), g3 = Validasi.ukuranOpsional("1200", "Lingkar badan");
        boolean valOk = g1 != null && g2 != null && g3 != null;
        baca.setCatatan("diubah"); ud.ubah(baca); boolean ubahU = ud.cari("diubah", 0).size() >= 1;
        ud.hapus(idU); boolean hapusU = ud.daftarUntuk(3).stream().noneMatch(x -> x.getIdUkuran() == idU);
        boolean batas = ud.cari("", 1).stream().allMatch(x -> x.getIdPelanggan() == 1);
        cek("U11", "KF-04", "Simpan, ubah, cari, hapus ukuran badan; ukuran tidak valid ditolak; peran Pelanggan dibatasi pada ukuran miliknya",
            "Data tersimpan utuh; angka negatif, bukan angka, dan > 999,9 ditolak; pencarian peran Pelanggan hanya memuat miliknya",
            simpanOk && valOk && ubahU && hapusU && batas, "simpan=" + simpanOk + ", validasi (-5, abc, 1200) ditolak=" + valOk + ", ubah=" + ubahU + ", hapus=" + hapusU + ", pembatasan per pelanggan=" + batas);

        // U13 rollback transaksi pesanan
        int ps0 = hitung("pesanan"), pd0 = hitung("pesanan_detail"), rs0 = hitung("riwayat_status");
        Pesanan bad = new Pesanan(); bad.setIdPelanggan(3);
        PesananDetail d1 = new PesananDetail(); d1.setKategori("ATASAN"); d1.setJenisPakaian("Kemeja"); d1.setJenisBahan("Batik"); d1.setJumlah(1); d1.setHarga(new java.math.BigDecimal("100000"));
        PesananDetail d2 = new PesananDetail(); d2.setKategori("BAWAHAN"); d2.setJenisPakaian("Celana"); d2.setJenisBahan("Bahan"); d2.setJumlah(0); d2.setHarga(new java.math.BigDecimal("90000")); // melanggar CHECK jumlah > 0
        bad.getDetail().add(d1); bad.getDetail().add(d2);
        boolean melempar = false;
        try { ps.simpan(bad, 1); } catch (SQLException e) { melempar = true; }
        int ps1 = hitung("pesanan"), pd1 = hitung("pesanan_detail"), rs1 = hitung("riwayat_status");
        boolean rb = melempar && ps1 == ps0 && pd1 == pd0 && rs1 == rs0;
        cek("U13", "KF-05", "Rollback: item kedua melanggar aturan basis data (jumlah = 0) saat pesanan disimpan",
            "Transaksi dibatalkan: tidak ada baris baru di pesanan, pesanan_detail, maupun riwayat_status",
            rb, "gagal terdeteksi=" + melempar + "; pesanan " + ps0 + "->" + ps1 + ", pesanan_detail " + pd0 + "->" + pd1 + ", riwayat_status " + rs0 + "->" + rs1);

        // U12b commit
        d2.setJumlah(1);
        String kode = ps.simpan(bad, 1);
        boolean cm = hitung("pesanan") == ps0 + 1 && hitung("pesanan_detail") == pd0 + 2 && hitung("riwayat_status") == rs0 + 1 && kode.matches("FAK-\\d{8}-\\d{3}");
        cek("U12", "KF-05", "Commit: pesanan 2 item disimpan lengkap dengan riwayat status awal",
            "Tepat 1 baris pesanan, 2 baris detail, 1 baris riwayat; kode pesanan berformat FAK-yyyyMMdd-nnn",
            cm, "kode=" + kode + "; pesanan +1, pesanan_detail +2, riwayat_status +1");

        // U16 batal
        Pesanan baru = ps.cari("Semua", kode, 0).get(0);
        boolean tolakSelesai = false;
        try { ps.batalkan(4, 1); } catch (SQLException e) { tolakSelesai = true; }       // pesanan 4 berstatus Selesai
        ps.batalkan(baru.getIdPesanan(), 1);
        boolean batalOk = ps.cari("Dibatalkan", kode, 0).size() == 1 && ps.riwayatDari(baru.getIdPesanan()).size() == 2;
        boolean statusSama = false;
        try { ps.ubahStatus(1, "Dijahit", null, 1); } catch (SQLException e) { statusSama = true; }
        boolean dibatalkanTolak = false;
        try { ps.ubahStatus(baru.getIdPesanan(), "Dipotong", null, 1); } catch (SQLException e) { dibatalkanTolak = true; }
        cek("U16", "KF-06", "Membatalkan pesanan: pesanan Selesai ditolak, pesanan antrean berhasil dibatalkan",
            "Pesanan Selesai/Diambil tidak dapat dibatalkan; pesanan yang dibatalkan tercatat di riwayat dan tidak dapat diubah lagi",
            tolakSelesai && batalOk && statusSama && dibatalkanTolak, "tolak pesanan Selesai=" + tolakSelesai + ", batal pesanan antrean + riwayat=" + batalOk + ", status sama ditolak=" + statusSama + ", ubah pesanan dibatalkan ditolak=" + dibatalkanTolak);

        // U17 ringkasan+filter
        java.util.Map<String,Integer> rg = ps.ringkasanPerStatus();
        int total = rg.values().stream().mapToInt(Integer::intValue).sum();
        boolean filter = ps.cari("Selesai", "", 0).stream().allMatch(x -> x.getStatus().equals("Selesai"));
        boolean cariNama = ps.cari("Semua", "Rina", 0).stream().allMatch(x -> x.getNamaPelanggan().contains("Rina")) && !ps.cari("Semua", "Rina", 0).isEmpty();
        cek("U17", "KF-08", "Ringkasan jumlah pesanan per status, filter status, dan pencarian pesanan",
            "Jumlah per status = jumlah seluruh pesanan; filter dan pencarian hanya mengembalikan baris yang sesuai",
            total == hitung("pesanan") && filter && cariNama, "ringkasan=" + rg + ", total sama dengan tabel pesanan=" + (total == hitung("pesanan")) + ", filter Selesai benar=" + filter + ", cari nama benar=" + cariNama);

        // U18 lacak
        boolean milikSendiri = ps.cari("Semua", "", 2).stream().allMatch(x -> x.getIdPelanggan() == 2) && !ps.cari("Semua", "", 2).isEmpty();
        boolean riwayatAda = !ps.riwayatDari(ps.cari("Semua", "", 2).get(0).getIdPesanan()).isEmpty();
        cek("U18", "KF-09", "Pelanggan melacak status: hanya pesanan miliknya yang tampil beserta riwayat status",
            "Query dibatasi id_pelanggan dari sesi; riwayat status tampil", milikSendiri && riwayatAda, "semua baris milik pelanggan 2=" + milikSendiri + ", riwayat tampil=" + riwayatAda);

        // U19 rekomendasi
        List<AturanRekomendasi> r = ad.rekomendasi("Batik", "Formal", "PRIA");
        boolean rekOk = r.size() == 1 && r.get(0).getNamaModel().equals("Kemeja Batik Lengan Panjang");
        boolean kosong = ad.rekomendasi("Linen", "Formal", "PRIA").isEmpty();
        cek("U19", "KF-10", "Rekomendasi model berdasarkan bahan, acara, dan pengguna",
            "Batik + Formal + Pria menghasilkan Kemeja Batik Lengan Panjang; kombinasi tanpa aturan menghasilkan daftar kosong",
            rekOk && kosong, "hasil=" + (r.isEmpty() ? "-" : r.get(0).getNamaModel()) + ", kombinasi tanpa aturan kosong=" + kosong);

        // U20 CRUD aturan
        AturanRekomendasi n = new AturanRekomendasi(); n.setBahanKain("Katun"); n.setJenisAcara("Kasual"); n.setJenisPengguna("PRIA"); n.setNamaModel("Kemeja Katun Uji"); n.setDeskripsiModel("Deskripsi uji");
        int idA = ad.tambah(n); n.setIdAturan(idA); n.setNamaModel("Kemeja Katun Diubah"); ad.ubah(n);
        boolean aOk = ad.cari("Katun Diubah").size() == 1;
        boolean dup = false; try { n.setIdAturan(0); ad.tambah(n); } catch (SQLException e) { dup = e.getErrorCode() == 1062; }
        ad.hapus(idA); boolean aHapus = ad.cari("Katun Diubah").isEmpty();
        cek("U20", "KF-11", "CRUD aturan rekomendasi; aturan ganda ditolak",
            "Tambah, ubah, cari, hapus berhasil; kombinasi bahan-acara-pengguna-model yang sama ditolak (UNIQUE)", aOk && dup && aHapus, "tambah+ubah+cari=" + aOk + ", duplikat ditolak=" + dup + ", hapus=" + aHapus);

        // U15 status + riwayat (DAO)
        int idp = ps.cari("Semua", "", 2).get(0).getIdPesanan();
        String lama = ps.cari("Semua", "", 2).get(0).getStatus();
        ps.ubahStatus(2, "Dijahit", "uji", 1);
        boolean sOk = ps.cari("Dijahit", "", 0).stream().anyMatch(x -> x.getIdPesanan() == 2) && ps.riwayatDari(2).get(ps.riwayatDari(2).size() - 1).getStatusBaru().equals("Dijahit");
        cek("U15", "KF-07", "Memperbarui status pesanan dan mencatat riwayat (status lama, status baru, petugas, waktu)",
            "Status pesanan berubah dan satu baris riwayat baru tercatat", sOk, "pesanan 2: Dipotong -> Dijahit, riwayat bertambah=" + sOk);
        out.close();
    }
}
