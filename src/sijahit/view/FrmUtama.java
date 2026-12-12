package sijahit.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JDesktopPane;
import javax.swing.JFrame;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import sijahit.dao.PesananDao;
import sijahit.model.Pengguna;
import sijahit.util.Sesi;
import sijahit.util.Ui;

/**
 * Form utama berbentuk MDI. Menu dinonaktifkan sesuai peran pengguna:
 * Admin memakai semua menu, Pelanggan hanya menu pesanan, ukuran, dan rekomendasi miliknya.
 */
public class FrmUtama extends JFrame {
    private final JDesktopPane desktop = new JDesktopPane();
    private final JPanel panelRingkasan = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
    private final Map<String, JInternalFrame> terbuka = new HashMap<>();
    private final PesananDao pesananDao = new PesananDao();

    public FrmUtama() {
        super("SIJAHIT - Sistem Informasi Monitoring Pesanan Jahit");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        desktop.setBackground(new Color(232, 236, 244));
        setJMenuBar(buatMenu());

        add(panelRingkasan, BorderLayout.NORTH);
        add(desktop, BorderLayout.CENTER);

        Pengguna p = Sesi.pengguna();
        JLabel status = new JLabel("  Masuk sebagai: " + p.getNamaLengkap() + " (" + p.getPeran() + ")");
        status.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        add(status, BorderLayout.SOUTH);

        segarkanRingkasan();
    }

    private JMenuBar buatMenu() {
        boolean admin = Sesi.isAdmin();
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu("File");
        file.add(item("Logout", () -> { Sesi.akhiri(); dispose(); new FrmLogin().setVisible(true); }, true));
        file.add(item("Keluar", () -> System.exit(0), true));

        JMenu master = new JMenu("Master");
        master.add(item("Data Pelanggan", () -> bukaSekali("pelanggan", FrmPelanggan::new), admin));
        master.add(item(admin ? "Ukuran Badan" : "Ukuran Badan Saya", () -> bukaSekali("ukuran", FrmUkuranBadan::new), true));
        master.add(item("Aturan Rekomendasi", () -> bukaSekali("aturan", FrmAturan::new), admin));
        master.setEnabled(true);

        JMenu transaksi = new JMenu("Transaksi");
        transaksi.add(item("Pesanan Baru", () -> bukaSekali("pesananBaru", FrmPesananBaru::new), true));
        transaksi.add(item("Monitoring Pesanan", () -> bukaSekali("monitoring", FrmMonitoring::new), admin));
        transaksi.add(item("Lacak Pesanan Saya", () -> bukaSekali("lacak", FrmLacak::new), !admin));
        transaksi.add(item("Rekomendasi Model", () -> bukaSekali("rekomendasi", FrmRekomendasi::new), true));

        JMenu laporan = new JMenu("Laporan");
        laporan.add(item("Daftar Pesanan (Tahap 3)", () -> { }, false));
        laporan.add(item("Kartu Ukuran Badan (Tahap 3)", () -> { }, false));
        laporan.add(item("Rekap Pendapatan (Tahap 3)", () -> { }, false));
        laporan.setEnabled(admin);

        JMenu bantuan = new JMenu("Bantuan");
        bantuan.add(item("Tentang", () -> Ui.info(this,
                "SIJAHIT - Sistem Informasi Monitoring Pesanan Jahit\nProyek Pemrograman Desktop (Tahap 2)\nUniversitas Kuningan"), true));

        bar.add(file); bar.add(master); bar.add(transaksi); bar.add(laporan); bar.add(bantuan);
        return bar;
    }

    private JMenuItem item(String teks, Runnable aksi, boolean aktif) {
        JMenuItem m = new JMenuItem(teks);
        m.addActionListener(e -> aksi.run());
        m.setEnabled(aktif);
        return m;
    }

    /** Membuka form anak; bila sudah terbuka, form itu saja yang dipilih (tidak dobel). */
    private void bukaSekali(String kunci, Supplier<JInternalFrame> pembuat) {
        JInternalFrame f = terbuka.get(kunci);
        if (f != null && !f.isClosed()) {
            try { f.setIcon(false); f.setSelected(true); } catch (java.beans.PropertyVetoException ignored) { }
            f.toFront();
            return;
        }
        f = pembuat.get();
        terbuka.put(kunci, f);
        f.addInternalFrameListener(new InternalFrameAdapter() {
            @Override public void internalFrameClosed(InternalFrameEvent e) { segarkanRingkasan(); }
            @Override public void internalFrameActivated(InternalFrameEvent e) { segarkanRingkasan(); }
        });
        desktop.add(f);
        int n = desktop.getAllFrames().length;
        f.setLocation(20 + (n % 6) * 28, 16 + (n % 6) * 28);
        f.setVisible(true);
        try { f.setSelected(true); } catch (java.beans.PropertyVetoException ignored) { }
    }

    /** Membuka form anak dari kode lain (dipakai pengujian dan form lain). */
    public JDesktopPane getDesktop() { return desktop; }

    /** Kartu ringkasan jumlah pesanan per status (khusus Admin). */
    public void segarkanRingkasan() {
        panelRingkasan.removeAll();
        if (Sesi.isAdmin()) {
            try {
                for (Map.Entry<String, Integer> e : pesananDao.ringkasanPerStatus().entrySet()) {
                    JPanel kartu = new JPanel(new BorderLayout());
                    kartu.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(170, 178, 192)),
                            BorderFactory.createEmptyBorder(4, 10, 4, 10)));
                    kartu.setPreferredSize(new Dimension(150, 56));
                    kartu.add(new JLabel(e.getKey()), BorderLayout.NORTH);
                    JLabel angka = new JLabel(String.valueOf(e.getValue()));
                    angka.setFont(angka.getFont().deriveFont(java.awt.Font.BOLD, 20f));
                    angka.setForeground(e.getKey().equals("Dibatalkan") ? Ui.MERAH : Ui.BIRU);
                    kartu.add(angka, BorderLayout.CENTER);
                    panelRingkasan.add(kartu);
                }
            } catch (SQLException ex) {
                panelRingkasan.add(new JLabel("Ringkasan tidak tersedia: " + ex.getMessage()));
            }
        } else {
            panelRingkasan.add(new JLabel("  Selamat datang di Portal Pelanggan SIJAHIT."));
        }
        panelRingkasan.revalidate();
        panelRingkasan.repaint();
    }
}
