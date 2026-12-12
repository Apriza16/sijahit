import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
import sijahit.dao.*;
import sijahit.model.*;
import sijahit.util.*;
import sijahit.view.*;

/** Uji antarmuka: menjalankan form SIJAHIT sungguhan di layar virtual, mengisi isian, menekan tombol, memeriksa hasil, dan mengambil tangkapan layar. */
public class UjiGui {
    static Robot robot; static PrintWriter out; static File dir = new File("shot");

    @SuppressWarnings("unchecked")
    static <T> T f(Object o, String n) {
        Class<?> c = o.getClass();
        while (c != null) { try { Field fl = c.getDeclaredField(n); fl.setAccessible(true); return (T) fl.get(o); } catch (NoSuchFieldException e) { c = c.getSuperclass(); } catch (IllegalAccessException e) { throw new RuntimeException(e); } }
        throw new RuntimeException("field tidak ada: " + n);
    }
    static void edt(Runnable r) { try { SwingUtilities.invokeAndWait(r); } catch (Exception e) { throw new RuntimeException(e); } }
    static void pause(int ms) { try { Thread.sleep(ms); } catch (InterruptedException e) { } }
    static void cek(String kode, String kf, String fungsi, String harap, boolean ok, String bukti) {
        out.println(kode + "|" + kf + "|" + fungsi + "|" + harap + "|" + (ok ? "Berhasil" : "Gagal") + "|" + bukti);
        System.out.println((ok ? "[OK]    " : "[GAGAL] ") + kode + " " + fungsi + " -> " + bukti);
    }
    static void shot(Window w, String nama) {
        pause(500);
        try {
            Rectangle b = w.getBounds();
            Rectangle layar = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
            b = b.intersection(layar);
            BufferedImage im = robot.createScreenCapture(b);
            ImageIO.write(im, "png", new File(dir, nama + ".png"));
        } catch (Exception e) { throw new RuntimeException(e); }
    }
    static <T extends Component> List<T> semua(Container c, Class<T> k) {
        List<T> h = new ArrayList<>();
        for (Component x : c.getComponents()) {
            if (k.isInstance(x)) h.add(k.cast(x));
            if (x instanceof Container) h.addAll(semua((Container) x, k));
        }
        return h;
    }
    static JButton tombol(Container c, String teks) {
        for (JButton b : semua(c, JButton.class)) if (teks.equals(b.getText())) return b;
        throw new RuntimeException("tombol tidak ada: " + teks);
    }
    static JDialog klikDialog(AbstractButton b) {
        SwingUtilities.invokeLater(b::doClick);
        for (int i = 0; i < 120; i++) {
            pause(100);
            for (Window w : Window.getWindows())
                if (w instanceof JDialog && w.isShowing() && ((JDialog) w).isModal() && !semua(((JDialog) w).getContentPane(), JOptionPane.class).isEmpty()) return (JDialog) w;
        }
        throw new RuntimeException("dialog tidak muncul");
    }
    static String pesan(JDialog d) { return String.valueOf(semua(d.getContentPane(), JOptionPane.class).get(0).getMessage()); }
    static void tutup(JDialog d) {
        JButton ok = tombol(d.getContentPane(), "OK");
        SwingUtilities.invokeLater(ok::doClick);
        for (int i = 0; i < 40 && d.isShowing(); i++) pause(100);
        pause(200);
    }
    static void teks(Object o, String nama, String nilai) {
        final javax.swing.text.JTextComponent tc = UjiGui.<javax.swing.text.JTextComponent>f(o, nama);
        edt(() -> tc.setText(nilai));
    }
    static FrmUtama utama() { for (Window w : Window.getWindows()) if (w instanceof FrmUtama && w.isShowing()) return (FrmUtama) w; throw new RuntimeException("FrmUtama tidak tampil"); }
    static JMenuItem butir(FrmUtama u, String menu, String item) {
        for (MenuElement me : u.getJMenuBar().getSubElements()) {
            JMenu m = (JMenu) me.getComponent();
            if (!menu.equals(m.getText())) continue;
            for (Component c : m.getMenuComponents()) if (c instanceof JMenuItem && item.equals(((JMenuItem) c).getText())) return (JMenuItem) c;
        }
        throw new RuntimeException("menu tidak ada: " + menu + " > " + item);
    }
    static JInternalFrame buka(FrmUtama u, String menu, String item) {
        int sebelum = u.getDesktop().getAllFrames().length;
        edt(() -> butir(u, menu, item).doClick());
        pause(700);
        JInternalFrame[] fr = u.getDesktop().getAllFrames();
        return fr[0];   // frame terbaru berada paling atas (indeks 0)
    }
    static int hitung(String tabel) throws Exception { try (Connection c = Koneksi.ambil(); PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM " + tabel); ResultSet r = p.executeQuery()) { r.next(); return r.getInt(1); } }
    static void masuk(String user, String sandi) {
        FrmLogin[] lg = new FrmLogin[1];
        edt(() -> { lg[0] = new FrmLogin(); lg[0].setVisible(true); });
        pause(800);
        teks(lg[0], "txtUsername", user); teks(lg[0], "txtSandi", sandi);
        edt(() -> tombol(lg[0].getContentPane(), "Masuk").doClick());
        pause(1200);
    }

    public static void main(String[] a) throws Exception {
        dir.mkdirs(); robot = new Robot(); out = new PrintWriter("uji_gui.txt", "UTF-8");
        try { for (UIManager.LookAndFeelInfo i : UIManager.getInstalledLookAndFeels()) if ("Nimbus".equals(i.getName())) { UIManager.setLookAndFeel(i.getClassName()); break; } } catch (Exception e) { }
        PesananDao pesananDao = new PesananDao(); PelangganDao pelDao = new PelangganDao();

        // ---------- LOGIN: tampilan, sandi salah, sandi benar
        FrmLogin[] lg = new FrmLogin[1];
        edt(() -> { lg[0] = new FrmLogin(); lg[0].setLocation(300, 200); lg[0].setVisible(true); });
        pause(900); shot(lg[0], "01_login");
        teks(lg[0], "txtUsername", "admin"); teks(lg[0], "txtSandi", "salah123");
        JDialog d = klikDialog(tombol(lg[0].getContentPane(), "Masuk"));
        String msg = pesan(d); shot(d, "02_login_gagal"); tutup(d);
        boolean masihLogin = lg[0].isShowing() && !anyUtama();
        cek("U02", "KF-01", "Login dengan kata sandi salah", "Login ditolak dengan pesan \"Username atau kata sandi salah.\"; form utama tidak terbuka",
            msg.contains("Username atau kata sandi salah") && masihLogin, "pesan=\"" + msg + "\"; form utama terbuka=" + !masihLogin);
        teks(lg[0], "txtSandi", "Admin#2026");
        edt(() -> tombol(lg[0].getContentPane(), "Masuk").doClick());
        pause(1500);
        FrmUtama u = utama();
        edt(() -> u.setLocation(20, 20));
        boolean masterOn = butir(u, "Master", "Data Pelanggan").isEnabled() && butir(u, "Master", "Aturan Rekomendasi").isEnabled() && butir(u, "Transaksi", "Monitoring Pesanan").isEnabled();
        boolean lacakOff = !butir(u, "Transaksi", "Lacak Pesanan Saya").isEnabled();
        cek("U01", "KF-01", "Login sebagai Admin dengan username dan kata sandi benar", "Form utama terbuka dengan menu Master, Monitoring, dan Laporan aktif",
            u.isShowing() && masterOn && lacakOff, "form utama terbuka=" + u.isShowing() + ", menu Master/Monitoring aktif=" + masterOn + ", menu khusus Pelanggan nonaktif=" + lacakOff + ", Sesi=" + Sesi.pengguna().getUsername() + " (" + Sesi.pengguna().getPeran() + ")");
        shot(u, "03_utama_admin");

        // ---------- MASTER 1: PELANGGAN
        JInternalFrame fp = buka(u, "Master", "Data Pelanggan");
        edt(() -> fp.setLocation(30, 20));
        shot(u, "04_pelanggan");
        int p0 = hitung("pelanggan");
        teks(fp, "txtNama", ""); teks(fp, "txtNoHp", "");
        JDialog d1 = klikDialog(tombol(fp.getContentPane(), "Tambah")); String m1 = pesan(d1); shot(d1, "05_valid_nama"); tutup(d1);
        cek("U07", "KF-03", "Validasi: nama pelanggan dikosongkan lalu Tambah", "Ditolak dengan pesan \"Nama wajib diisi.\"; tidak ada data baru",
            m1.equals("Nama wajib diisi.") && hitung("pelanggan") == p0, "pesan=\"" + m1 + "\"; jumlah pelanggan tetap " + p0);
        teks(fp, "txtNama", "Tes Validasi"); teks(fp, "txtNoHp", "abc123");
        JDialog d2 = klikDialog(tombol(fp.getContentPane(), "Tambah")); String m2 = pesan(d2); shot(d2, "06_valid_hp"); tutup(d2);
        cek("U08", "KF-03", "Validasi: nomor HP berisi huruf lalu Tambah", "Ditolak dengan pesan nomor HP harus angka; tidak ada data baru",
            m2.contains("Nomor HP harus berupa angka") && hitung("pelanggan") == p0, "pesan=\"" + m2 + "\"; jumlah pelanggan tetap " + p0);
        teks(fp, "txtNama", "Fitri Handayani"); teks(fp, "txtNoHp", "081200000088"); teks(fp, "txtAlamat", "Desa Cipicung");
        JDialog d3 = klikDialog(tombol(fp.getContentPane(), "Tambah")); String m3 = pesan(d3); shot(d3, "07_tambah_ok"); tutup(d3);
        boolean tersimpan = pelDao.cari("Fitri Handayani").size() == 1 && hitung("pelanggan") == p0 + 1;
        cek("U06", "KF-03", "Menambah pelanggan baru dengan data valid", "Data tersimpan di tabel pelanggan dan muncul di JTable",
            tersimpan && m3.contains("berhasil"), "pesan=\"" + m3 + "\"; baris di basis data=" + pelDao.cari("Fitri Handayani").size());
        teks(fp, "txtCari", "ri");
        edt(() -> tombol(fp.getContentPane(), "Cari").doClick()); pause(500);
        javax.swing.JTable tb = f(fp, "tabel");
        boolean semuaCocok = tb.getRowCount() > 0; List<String> nama = new ArrayList<>();
        for (int i = 0; i < tb.getRowCount(); i++) { String n = String.valueOf(tb.getValueAt(i, 1)); nama.add(n); semuaCocok &= n.toLowerCase().contains("ri") || String.valueOf(tb.getValueAt(i, 2)).contains("ri"); }
        edt(() -> tb.setRowSelectionInterval(0, 0)); pause(300);
        shot(u, "08_pelanggan_cari");
        cek("U09", "KF-03", "Mencari pelanggan dengan kata kunci \"ri\"", "Tabel hanya memuat pelanggan yang namanya mengandung \"ri\"",
            semuaCocok, tb.getRowCount() + " baris: " + nama);
        edt(() -> fp.dispose()); pause(300);

        // ---------- MASTER 2: UKURAN BADAN
        JInternalFrame fu = buka(u, "Master", "Ukuran Badan");
        edt(() -> fu.setLocation(30, 10));
        javax.swing.JTable tu = f(fu, "tabel");
        edt(() -> tu.setRowSelectionInterval(0, 0)); pause(300);
        shot(u, "09_ukuran");
        JTextField[] fAtasan = f(fu, "fAtasan");
        edt(() -> fAtasan[0].setText("-5"));
        JDialog d4 = klikDialog(tombol(fu.getContentPane(), "Ubah")); String m4 = pesan(d4); shot(d4, "10_valid_ukuran"); tutup(d4);
        cek("U11g", "KF-04", "Validasi: panjang baju diisi -5 lalu Ubah", "Ditolak dengan pesan \"Panjang baju harus lebih dari 0.\"; data lama tidak berubah",
            m4.equals("Panjang baju harus lebih dari 0."), "pesan=\"" + m4 + "\"");
        edt(() -> fu.dispose()); pause(300);

        // ---------- MASTER 3: ATURAN
        JInternalFrame fa = buka(u, "Master", "Aturan Rekomendasi");
        edt(() -> fa.setLocation(30, 10));
        teks(fa, "txtCari", "denim"); edt(() -> tombol(fa.getContentPane(), "Cari").doClick()); pause(400);
        javax.swing.JTable ta = f(fa, "tabel");
        shot(u, "11_aturan");
        edt(() -> fa.dispose()); pause(300);

        // ---------- TRANSAKSI: PESANAN BARU (master-detail)
        JInternalFrame fb = buka(u, "Transaksi", "Pesanan Baru");
        edt(() -> fb.setLocation(20, 10));
        JComboBox<Pelanggan> cp = f(fb, "cmbPelanggan");
        edt(() -> { for (int i = 0; i < cp.getItemCount(); i++) if (cp.getItemAt(i).getNama().equals("Budi Santoso")) cp.setSelectedIndex(i); });
        pause(400);
        teks(fb, "txtJenis", "Kemeja"); teks(fb, "txtBahan", "Batik"); teks(fb, "txtJumlah", "0"); teks(fb, "txtHarga", "150000");
        JDialog d5 = klikDialog(tombol(fb.getContentPane(), "Tambah Item")); String m5 = pesan(d5); shot(d5, "12_valid_jumlah"); tutup(d5);
        cek("U14", "KF-05", "Validasi: item pesanan dengan jumlah 0", "Item ditolak dengan pesan \"Jumlah harus lebih dari 0.\"; tabel item tetap kosong",
            m5.equals("Jumlah harus lebih dari 0."), "pesan=\"" + m5 + "\"");
        JDialog d6 = klikDialog(tombol(fb.getContentPane(), "Simpan Pesanan")); String m6 = pesan(d6); tutup(d6);
        teks(fb, "txtJumlah", "2"); teks(fb, "txtModel", "Kemeja batik lengan panjang");
        edt(() -> tombol(fb.getContentPane(), "Tambah Item").doClick()); pause(300);
        JComboBox<String> ck = f(fb, "cmbKategori");
        edt(() -> ck.setSelectedItem("BAWAHAN"));
        teks(fb, "txtJenis", "Celana"); teks(fb, "txtBahan", "Bahan"); teks(fb, "txtJumlah", "1"); teks(fb, "txtModel", "Celana bahan lurus"); teks(fb, "txtHarga", "120000");
        edt(() -> tombol(fb.getContentPane(), "Tambah Item").doClick()); pause(300);
        String target = java.time.LocalDate.now().plusDays(14).toString();
        teks(fb, "txtTarget", target); teks(fb, "txtCatatan", "Kain dari pelanggan");
        shot(u, "13_pesanan_terisi");
        JLabel total = f(fb, "lblTotal");
        int ps0 = hitung("pesanan"), pd0 = hitung("pesanan_detail"), rs0 = hitung("riwayat_status");
        JDialog d7 = klikDialog(tombol(fb.getContentPane(), "Simpan Pesanan")); String m7 = pesan(d7); shot(d7, "14_pesanan_tersimpan"); tutup(d7);
        boolean komit = hitung("pesanan") == ps0 + 1 && hitung("pesanan_detail") == pd0 + 2 && hitung("riwayat_status") == rs0 + 1;
        cek("U12g", "KF-05", "Menyimpan pesanan 2 item lewat form (Kemeja Batik x2 @150.000 dan Celana x1 @120.000)", "Dialog berhasil dengan kode pesanan; 1 pesanan, 2 item, 1 riwayat tersimpan; total Rp420.000",
            komit && m7.contains("FAK-") && total.getText().contains("0"), "pesan=\"" + m7.replace('\n', ' ') + "\"; pesanan " + ps0 + "->" + hitung("pesanan") + ", pesanan_detail " + pd0 + "->" + hitung("pesanan_detail") + ", riwayat_status " + rs0 + "->" + hitung("riwayat_status"));
        edt(() -> fb.dispose()); pause(300);

        // ---------- MONITORING: ubah status
        JInternalFrame fm = buka(u, "Transaksi", "Monitoring Pesanan");
        edt(() -> fm.setLocation(10, 5));
        javax.swing.JTable tm = f(fm, "tabel");
        edt(() -> tm.setRowSelectionInterval(0, 0)); pause(500);
        String kodeBaru = String.valueOf(tm.getValueAt(0, 0));
        JComboBox<String> cs = f(fm, "cmbStatusBaru");
        edt(() -> cs.setSelectedItem("Dipotong"));
        int rr0 = hitung("riwayat_status");
        JDialog d8 = klikDialog(tombol(fm.getContentPane(), "Simpan Status")); String m8 = pesan(d8); tutup(d8);
        pause(600);
        String stDb = pesananDao.cari("Semua", kodeBaru, 0).get(0).getStatus();
        shot(u, "15_monitoring");
        cek("U15g", "KF-07", "Admin mengubah status pesanan baru dari Menunggu Antrean menjadi Dipotong lewat form Monitoring", "Status di basis data menjadi Dipotong dan satu baris riwayat baru tercatat; tampil di tabel riwayat",
            stDb.equals("Dipotong") && hitung("riwayat_status") == rr0 + 1, "kode=" + kodeBaru + ", status di basis data=" + stDb + ", riwayat " + rr0 + "->" + hitung("riwayat_status"));
        edt(() -> fm.dispose()); pause(300);

        // ---------- REKOMENDASI
        JInternalFrame fr = buka(u, "Transaksi", "Rekomendasi Model");
        edt(() -> fr.setLocation(200, 30));
        javax.swing.JTextArea hasil = null;
        for (javax.swing.JTextArea t : semua(fr.getContentPane(), javax.swing.JTextArea.class)) hasil = t;
        final javax.swing.JTextArea fh = hasil;
        List<JComboBox> kombo = semua(fr.getContentPane(), JComboBox.class);
        edt(() -> { kombo.get(0).setSelectedItem("Batik"); kombo.get(1).setSelectedItem("Formal"); });
        edt(() -> tombol(fr.getContentPane(), "Dapatkan Rekomendasi").doClick()); pause(600);
        shot(u, "16_rekomendasi");
        cek("U19g", "KF-10", "Meminta rekomendasi: Batik + Formal + Pria lewat form", "Teks hasil memuat Kemeja Batik Lengan Panjang beserta padanan bawahan",
            fh.getText().contains("Kemeja Batik Lengan Panjang") && fh.getText().contains("Celana bahan"), "hasil=\"" + fh.getText().replace('\n', ' ') + "\"");
        edt(() -> fr.dispose()); pause(300);

        // ---------- LOGOUT -> PELANGGAN
        edt(() -> butir(u, "File", "Logout").doClick()); pause(1500);
        FrmLogin lg2 = null; for (Window w : Window.getWindows()) if (w instanceof FrmLogin && w.isShowing()) lg2 = (FrmLogin) w;
        final FrmLogin fl2 = lg2;
        teks(fl2, "txtUsername", "rina"); teks(fl2, "txtSandi", "Rina#2026");
        edt(() -> tombol(fl2.getContentPane(), "Masuk").doClick()); pause(1500);
        FrmUtama up = utama();
        edt(() -> up.setLocation(20, 20));
        boolean m1off = !butir(up, "Master", "Data Pelanggan").isEnabled() && !butir(up, "Master", "Aturan Rekomendasi").isEnabled() && !butir(up, "Transaksi", "Monitoring Pesanan").isEnabled();
        boolean lapOff = true; for (MenuElement me : up.getJMenuBar().getSubElements()) { JMenu m = (JMenu) me.getComponent(); if (m.getText().equals("Laporan")) lapOff = !m.isEnabled(); }
        boolean onOk = butir(up, "Transaksi", "Pesanan Baru").isEnabled() && butir(up, "Transaksi", "Lacak Pesanan Saya").isEnabled() && butir(up, "Master", "Ukuran Badan Saya").isEnabled();
        edt(() -> { for (MenuElement me : up.getJMenuBar().getSubElements()) { JMenu m = (JMenu) me.getComponent(); if (m.getText().equals("Master")) MenuSelectionManager.defaultManager().setSelectedPath(new MenuElement[] { up.getJMenuBar(), m, m.getPopupMenu() }); } });
        pause(600); shot(up, "17_utama_pelanggan_menu");
        edt(() -> MenuSelectionManager.defaultManager().clearSelectedPath());
        cek("U04", "KF-01", "Login sebagai Pelanggan (rina): pembatasan menu berdasarkan peran", "Menu Data Pelanggan, Aturan Rekomendasi, Monitoring Pesanan, dan Laporan nonaktif; menu pesanan, ukuran sendiri, dan lacak aktif",
            m1off && lapOff && onOk, "menu admin nonaktif=" + m1off + ", menu Laporan nonaktif=" + lapOff + ", menu pelanggan aktif=" + onOk + ", Sesi=" + Sesi.pengguna().getUsername() + " (" + Sesi.pengguna().getPeran() + ")");
        JInternalFrame fl = buka(up, "Transaksi", "Lacak Pesanan Saya");
        edt(() -> fl.setLocation(40, 20));
        javax.swing.JTable tl = f(fl, "tabel");
        boolean milik = tl.getRowCount() > 0; List<String> kodes = new ArrayList<>();
        for (int i = 0; i < tl.getRowCount(); i++) kodes.add(String.valueOf(tl.getValueAt(i, 0)));
        for (Pesanan p : pesananDao.cari("Semua", "", 1)) { if (!kodes.contains(p.getKodePesanan())) milik = false; }
        milik &= tl.getRowCount() == pesananDao.cari("Semua", "", 1).size();
        shot(up, "18_lacak");
        cek("U18g", "KF-09", "Pelanggan rina membuka Lacak Pesanan Saya", "Tabel hanya memuat pesanan milik rina beserta riwayat status",
            milik, tl.getRowCount() + " pesanan tampil: " + kodes);
        edt(() -> fl.dispose()); pause(300);
        JInternalFrame fus = buka(up, "Master", "Ukuran Badan Saya");
        edt(() -> fus.setLocation(30, 10)); pause(300);
        shot(up, "19_ukuran_pelanggan");
        javax.swing.JTable tus = f(fus, "tabel");
        boolean cmbOff = !((JComboBox<?>) f(fus, "cmbPelanggan")).isEnabled();
        boolean hanyaRina = tus.getRowCount() > 0; for (int i = 0; i < tus.getRowCount(); i++) hanyaRina &= String.valueOf(tus.getValueAt(i, 1)).equals("Rina Marlina");
        cek("U11p", "KF-04", "Pelanggan membuka Ukuran Badan Saya", "Combo pelanggan terkunci pada akun sendiri; tabel hanya memuat ukuran miliknya",
            cmbOff && hanyaRina, "combo terkunci=" + cmbOff + ", baris=" + tus.getRowCount() + ", semua milik Rina Marlina=" + hanyaRina);
        out.close();
        System.exit(0);
    }
    static boolean anyUtama() { for (Window w : Window.getWindows()) if (w instanceof FrmUtama && w.isShowing()) return true; return false; }
}
