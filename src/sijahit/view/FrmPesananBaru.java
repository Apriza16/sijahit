package sijahit.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import sijahit.dao.PelangganDao;
import sijahit.dao.PesananDao;
import sijahit.dao.UkuranBadanDao;
import sijahit.model.AturanRekomendasi;
import sijahit.model.Pelanggan;
import sijahit.model.Pesanan;
import sijahit.model.PesananDetail;
import sijahit.model.UkuranBadan;
import sijahit.util.GalatDb;
import sijahit.util.Sesi;
import sijahit.util.Ui;
import sijahit.util.Validasi;

/**
 * Modul transaksi (Jalur A): pesanan jahit master-detail. Header pesanan di bagian atas,
 * item pakaian di tabel; tombol Simpan menyimpan semuanya dalam satu transaksi (commit/rollback).
 */
public class FrmPesananBaru extends FrmDasar {
    private final JTextField txtKode = Ui.teks(18);
    private final JComboBox<Pelanggan> cmbPelanggan = new JComboBox<>();
    private final JComboBox<Object> cmbUkuran = new JComboBox<>();
    private final JTextField txtTarget = Ui.teks(10);
    private final JTextField txtCatatan = Ui.teks(30);
    private final JComboBox<String> cmbKategori = new JComboBox<>(new String[] { "ATASAN", "BAWAHAN" });
    private final JTextField txtJenis = Ui.teks(12);
    private final JTextField txtBahan = Ui.teks(10);
    private final JTextField txtModel = Ui.teks(26);
    private final JTextField txtJumlah = Ui.teks(4);
    private final JTextField txtHarga = Ui.teks(9);
    private final DefaultTableModel model = Ui.modelTabel("No", "Kategori", "Jenis pakaian", "Bahan", "Model", "Jml", "Harga (Rp)", "Subtotal (Rp)");
    private final JTable tabel = new JTable(model);
    private final JLabel lblTotal = new JLabel("Total: Rp0");
    private final List<PesananDetail> item = new ArrayList<>();
    private Integer idAturanTerpilih = null;
    private final PesananDao pesananDao = new PesananDao();
    private final UkuranBadanDao ukuranDao = new UkuranBadanDao();

    public FrmPesananBaru() {
        super("Pesanan Baru");
        setSize(900, 540);
        setLayout(new BorderLayout());
        txtKode.setText("(otomatis saat disimpan)");
        txtKode.setEditable(false);
        txtJumlah.setText("1");

        JPanel master = new JPanel(new GridBagLayout());
        master.setBorder(BorderFactory.createTitledBorder("Data Pesanan (master)"));
        Ui.tambah(master, new JLabel("Kode pesanan"), 0, 0, 1, 0); Ui.tambah(master, txtKode, 1, 0, 1, 1);
        Ui.tambah(master, new JLabel("Pelanggan"), 2, 0, 1, 0);    Ui.tambah(master, cmbPelanggan, 3, 0, 1, 1);
        Ui.tambah(master, new JLabel("Target selesai (yyyy-MM-dd)"), 4, 0, 1, 0); Ui.tambah(master, txtTarget, 5, 0, 1, 0);
        Ui.tambah(master, new JLabel("Ukuran dipakai"), 0, 1, 1, 0); Ui.tambah(master, cmbUkuran, 1, 1, 1, 1);
        Ui.tambah(master, new JLabel("Catatan"), 2, 1, 1, 0);        Ui.tambah(master, txtCatatan, 3, 1, 3, 1);

        JPanel detail = new JPanel(new GridBagLayout());
        detail.setBorder(BorderFactory.createTitledBorder("Tambah Item Pakaian (detail)"));
        Ui.tambah(detail, new JLabel("Kategori"), 0, 0, 1, 0);       Ui.tambah(detail, cmbKategori, 1, 0, 1, 0);
        Ui.tambah(detail, new JLabel("Jenis pakaian"), 2, 0, 1, 0);  Ui.tambah(detail, txtJenis, 3, 0, 1, 1);
        Ui.tambah(detail, new JLabel("Bahan"), 4, 0, 1, 0);          Ui.tambah(detail, txtBahan, 5, 0, 1, 1);
        Ui.tambah(detail, new JLabel("Jumlah"), 6, 0, 1, 0);         Ui.tambah(detail, txtJumlah, 7, 0, 1, 0);
        Ui.tambah(detail, new JLabel("Model"), 0, 1, 1, 0);          Ui.tambah(detail, txtModel, 1, 1, 3, 1);
        JButton btnRek = Ui.tombol("Lihat Rekomendasi...", Ui.HIJAU);
        Ui.tambah(detail, btnRek, 4, 1, 2, 0);
        Ui.tambah(detail, new JLabel("Harga satuan"), 6, 1, 1, 0);   Ui.tambah(detail, txtHarga, 7, 1, 1, 0);
        JButton btnTambahItem = Ui.tombol("Tambah Item", Ui.BIRU);
        JButton btnHapusItem = Ui.tombol("Hapus Item");
        JPanel pi = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        pi.add(btnTambahItem); pi.add(btnHapusItem);
        Ui.tambah(detail, pi, 0, 2, 8, 1);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(master, BorderLayout.NORTH);
        atas.add(detail, BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);
        add(Ui.gulir(tabel), BorderLayout.CENTER);

        JButton btnSimpan = Ui.tombol("Simpan Pesanan", Ui.BIRU);
        JButton btnBatal = Ui.tombol("Batal");
        JButton btnTutup = Ui.tombol("Tutup");
        JPanel bawah = new JPanel(new BorderLayout());
        lblTotal.setFont(lblTotal.getFont().deriveFont(java.awt.Font.BOLD, 14f));
        lblTotal.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        bawah.add(lblTotal, BorderLayout.WEST);
        JPanel tb = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
        tb.add(btnSimpan); tb.add(btnBatal); tb.add(btnTutup);
        bawah.add(tb, BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);

        boolean admin = Sesi.isAdmin();
        txtHarga.setEnabled(admin);     // harga ditetapkan Admin; pesanan Pelanggan dimulai dari Rp0
        if (!admin) txtHarga.setText("0");

        muatPelanggan();
        cmbPelanggan.addActionListener(e -> muatUkuran());
        btnRek.addActionListener(e -> bukaRekomendasi());
        btnTambahItem.addActionListener(e -> tambahItem());
        btnHapusItem.addActionListener(e -> hapusItem());
        btnSimpan.addActionListener(e -> simpan());
        btnBatal.addActionListener(e -> reset());
        btnTutup.addActionListener(e -> dispose());
    }

    private void muatPelanggan() {
        try {
            PelangganDao pd = new PelangganDao();
            if (Sesi.isAdmin()) {
                for (Pelanggan p : pd.semua()) cmbPelanggan.addItem(p);
            } else {
                Pelanggan p = pd.cariById(Sesi.idPelanggan());
                if (p != null) cmbPelanggan.addItem(p);
                cmbPelanggan.setEnabled(false);
            }
        } catch (SQLException ex) { Ui.galat(this, GalatDb.pesan(ex)); }
        muatUkuran();
    }

    private void muatUkuran() {
        cmbUkuran.removeAllItems();
        cmbUkuran.addItem("(tanpa ukuran tersimpan)");
        Pelanggan p = (Pelanggan) cmbPelanggan.getSelectedItem();
        if (p == null) return;
        try {
            for (UkuranBadan u : ukuranDao.daftarUntuk(p.getIdPelanggan())) cmbUkuran.addItem(u);
            if (cmbUkuran.getItemCount() > 1) cmbUkuran.setSelectedIndex(1);   // ukuran terbaru
        } catch (SQLException ex) { Ui.galat(this, GalatDb.pesan(ex)); }
    }

    private void bukaRekomendasi() {
        JDialog d = new JDialog(SwingUtilities.getWindowAncestor(this), "Rekomendasi Model Pakaian", JDialog.ModalityType.APPLICATION_MODAL);
        d.add(new PanelRekomendasi((AturanRekomendasi a) -> {
            txtModel.setText(a.getNamaModel());
            idAturanTerpilih = a.getIdAturan();
            if (txtJenis.getText().trim().isEmpty()) txtJenis.setText(a.getNamaModel());
            if (txtBahan.getText().trim().isEmpty()) txtBahan.setText(a.getBahanKain());
            d.dispose();
        }));
        d.setSize(560, 470);
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }

    private void tambahItem() {
        String g = Validasi.wajib(txtJenis.getText(), "Jenis pakaian");
        if (g == null) g = Validasi.wajib(txtBahan.getText(), "Bahan");
        if (g == null) g = Validasi.bilanganPositif(txtJumlah.getText(), "Jumlah");
        if (g == null) g = Validasi.rupiah(txtHarga.getText(), "Harga");
        if (g != null) { Ui.galat(this, g); return; }
        PesananDetail d = new PesananDetail();
        d.setKategori((String) cmbKategori.getSelectedItem());
        d.setJenisPakaian(txtJenis.getText().trim());
        d.setJenisBahan(txtBahan.getText().trim());
        d.setModel(txtModel.getText().trim());
        d.setIdAturan(txtModel.getText().trim().isEmpty() ? null : idAturanTerpilih);
        d.setJumlah(Integer.parseInt(txtJumlah.getText().trim()));
        d.setHarga(txtHarga.getText().trim().isEmpty() ? BigDecimal.ZERO : new BigDecimal(txtHarga.getText().trim()));
        item.add(d);
        txtJenis.setText(""); txtBahan.setText(""); txtModel.setText(""); txtJumlah.setText("1");
        if (Sesi.isAdmin()) txtHarga.setText("");
        idAturanTerpilih = null;
        segarkanTabel();
        txtJenis.requestFocusInWindow();
    }

    private void hapusItem() {
        int r = tabel.getSelectedRow();
        if (r < 0) { Ui.galat(this, "Pilih satu item pada tabel yang akan dihapus."); return; }
        item.remove(r);
        segarkanTabel();
    }

    private void segarkanTabel() {
        model.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        int no = 1;
        for (PesananDetail d : item) {
            model.addRow(new Object[] { no++, d.getKategori(), d.getJenisPakaian(), d.getJenisBahan(),
                    d.getModel() == null ? "" : d.getModel(), d.getJumlah(), d.getHarga().toPlainString(), d.getSubtotal().toPlainString() });
            total = total.add(d.getSubtotal());
        }
        lblTotal.setText("Total: " + Ui.rupiah(total));
    }

    private void reset() {
        item.clear();
        segarkanTabel();
        txtTarget.setText(""); txtCatatan.setText("");
        txtJenis.setText(""); txtBahan.setText(""); txtModel.setText(""); txtJumlah.setText("1");
        if (Sesi.isAdmin()) txtHarga.setText("");
        txtKode.setText("(otomatis saat disimpan)");
    }

    /** Menyimpan pesanan: validasi dulu, lalu PesananDao.simpan() yang berjalan dalam satu transaksi. */
    private void simpan() {
        Pelanggan p = (Pelanggan) cmbPelanggan.getSelectedItem();
        if (p == null) { Ui.galat(this, "Pelanggan wajib dipilih."); return; }
        if (item.isEmpty()) { Ui.galat(this, "Tambahkan minimal satu item pakaian sebelum menyimpan."); return; }
        java.sql.Date target = null;
        if (!txtTarget.getText().trim().isEmpty()) {
            try { target = Ui.tanggal(txtTarget.getText()); }
            catch (IllegalArgumentException e) { Ui.galat(this, "Target selesai harus berformat yyyy-MM-dd, contoh 2026-06-20."); return; }
            if (target.before(java.sql.Date.valueOf(java.time.LocalDate.now()))) {
                Ui.galat(this, "Target selesai tidak boleh sebelum hari ini."); return;
            }
        }
        Pesanan ps = new Pesanan();
        ps.setIdPelanggan(p.getIdPelanggan());
        Object u = cmbUkuran.getSelectedItem();
        ps.setIdUkuran(u instanceof UkuranBadan ? ((UkuranBadan) u).getIdUkuran() : null);
        ps.setTglTarget(target);
        ps.setCatatan(txtCatatan.getText().trim());
        ps.setDetail(new ArrayList<>(item));
        try {
            String kode = pesananDao.simpan(ps, Sesi.pengguna().getIdPengguna());
            txtKode.setText(kode);
            Ui.info(this, "Pesanan berhasil disimpan.\nKode pesanan: " + kode);
            reset();
            txtKode.setText(kode);
        } catch (SQLException ex) {
            Ui.galat(this, "Pesanan gagal disimpan, tidak ada data yang tersimpan.\n" + GalatDb.pesan(ex));
        }
    }
}
