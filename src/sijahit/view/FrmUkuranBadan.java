package sijahit.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import sijahit.dao.PelangganDao;
import sijahit.dao.UkuranBadanDao;
import sijahit.model.Pelanggan;
import sijahit.model.UkuranBadan;
import sijahit.util.GalatDb;
import sijahit.util.Sesi;
import sijahit.util.Ui;
import sijahit.util.Validasi;

/** Modul master 2: ukuran badan per pelanggan (riwayat per tanggal ukur). */
public class FrmUkuranBadan extends FrmDasar {
    private final JComboBox<Pelanggan> cmbPelanggan = new JComboBox<>();
    private final JTextField txtTgl = Ui.teks(10);
    private final String[] namaAtasan = { "Panjang baju", "Lebar bahu", "Lingkar leher", "Lingkar badan", "Panjang lengan" };
    private final String[] namaBawahan = { "Panjang celana", "Lingkar pinggang", "Lingkar panggul", "Panjang pesak",
                                           "Lingkar paha", "Lingkar lutut", "Lingkar bawah" };
    private final JTextField[] fAtasan = new JTextField[5];
    private final JTextField[] fBawahan = new JTextField[7];
    private final JRadioButton rdTanpa = new JRadioButton("-", true);
    private final JRadioButton rdPendek = new JRadioButton("Pendek");
    private final JRadioButton rdPanjang = new JRadioButton("Panjang");
    private final JTextField txtCatatan = Ui.teks(40);
    private final JTextField txtCari = Ui.teks(20);
    private final DefaultTableModel model = Ui.modelTabel("ID", "Pelanggan", "Tgl ukur", "Atasan", "Bawahan",
            "Lingkar badan", "Lingkar pinggang", "Catatan");
    private final JTable tabel = new JTable(model);
    private final JLabel lblJumlah = new JLabel(" ");
    private final UkuranBadanDao dao = new UkuranBadanDao();
    private List<UkuranBadan> data = new ArrayList<>();
    private final int batasPelanggan = Sesi.isAdmin() ? 0 : Sesi.idPelanggan();

    public FrmUkuranBadan() {
        super(Sesi.isAdmin() ? "Ukuran Badan Pelanggan" : "Ukuran Badan Saya");
        setSize(900, 550);
        setLayout(new BorderLayout());

        JPanel isian = new JPanel(new BorderLayout());
        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        baris1.add(new JLabel("Pelanggan")); baris1.add(cmbPelanggan);
        baris1.add(new JLabel("Tanggal ukur (yyyy-MM-dd)")); baris1.add(txtTgl);
        isian.add(baris1, BorderLayout.NORTH);

        JPanel kolom = new JPanel(new java.awt.GridLayout(1, 2, 8, 0));
        JPanel pAtasan = new JPanel(new GridBagLayout());
        pAtasan.setBorder(BorderFactory.createTitledBorder("Ukuran Atasan (cm)"));
        for (int i = 0; i < 5; i++) { fAtasan[i] = Ui.teks(8); Ui.baris(pAtasan, i, namaAtasan[i], fAtasan[i]); }
        ButtonGroup g = new ButtonGroup();
        g.add(rdTanpa); g.add(rdPendek); g.add(rdPanjang);
        JPanel pl = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        pl.add(rdTanpa); pl.add(rdPendek); pl.add(rdPanjang);
        Ui.baris(pAtasan, 5, "Jenis lengan", pl);
        JPanel pBawahan = new JPanel(new GridBagLayout());
        pBawahan.setBorder(BorderFactory.createTitledBorder("Ukuran Bawahan (cm)"));
        for (int i = 0; i < 7; i++) { fBawahan[i] = Ui.teks(8); Ui.baris(pBawahan, i, namaBawahan[i], fBawahan[i]); }
        kolom.add(pAtasan); kolom.add(pBawahan);
        isian.add(kolom, BorderLayout.CENTER);

        JPanel bawahIsian = new JPanel(new GridBagLayout());
        Ui.baris(bawahIsian, 0, "Catatan", txtCatatan);
        JButton btnTambah = Ui.tombol("Tambah", Ui.BIRU);
        JButton btnUbah = Ui.tombol("Ubah");
        JButton btnHapus = Ui.tombol("Hapus", Ui.MERAH);
        JButton btnBersih = Ui.tombol("Bersihkan");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        tombol.add(btnTambah); tombol.add(btnUbah); tombol.add(btnHapus); tombol.add(btnBersih);
        tombol.add(new JLabel("   Cari (nama / catatan)")); tombol.add(txtCari);
        JButton btnCari = Ui.tombol("Cari");
        tombol.add(btnCari);
        Ui.tambah(bawahIsian, tombol, 0, 1, 2, 1);
        isian.add(bawahIsian, BorderLayout.SOUTH);
        add(isian, BorderLayout.NORTH);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setAutoCreateRowSorter(true);
        add(Ui.gulir(tabel), BorderLayout.CENTER);
        add(lblJumlah, BorderLayout.SOUTH);

        isiCombo();
        txtTgl.setText(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        tabel.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) isiDariTabel(); });
        btnTambah.addActionListener(e -> simpan(true));
        btnUbah.addActionListener(e -> simpan(false));
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());
        btnCari.addActionListener(e -> muat());
        txtCari.addActionListener(e -> muat());
        muat();
    }

    private void isiCombo() {
        try {
            PelangganDao pd = new PelangganDao();
            if (batasPelanggan > 0) {
                Pelanggan p = pd.cariById(batasPelanggan);
                if (p != null) cmbPelanggan.addItem(p);
                cmbPelanggan.setEnabled(false);
            } else {
                for (Pelanggan p : pd.semua()) cmbPelanggan.addItem(p);
            }
        } catch (SQLException ex) { Ui.galat(this, GalatDb.pesan(ex)); }
    }

    /** Dipanggil FrmPelanggan agar form langsung memilih pelanggan terpilih. */
    public void pilihPelanggan(int idPelanggan) {
        for (int i = 0; i < cmbPelanggan.getItemCount(); i++)
            if (cmbPelanggan.getItemAt(i).getIdPelanggan() == idPelanggan) { cmbPelanggan.setSelectedIndex(i); return; }
    }

    private void muat() {
        try {
            data = dao.cari(txtCari.getText(), batasPelanggan);
            model.setRowCount(0);
            for (UkuranBadan u : data)
                model.addRow(new Object[] { u.getIdUkuran(), u.getNamaPelanggan(), Ui.tgl(u.getTglUkur()),
                        u.getPanjangBaju() != null ? "Ya" : "-", u.getPanjangCelana() != null ? "Ya" : "-",
                        teks(u.getLingkarBadan()), teks(u.getLingkarPinggang()), u.getCatatan() == null ? "" : u.getCatatan() });
            lblJumlah.setText("  " + data.size() + " catatan ukuran ditampilkan");
        } catch (SQLException ex) { Ui.galat(this, GalatDb.pesan(ex)); }
    }

    private static String teks(BigDecimal b) { return b == null ? "-" : b.stripTrailingZeros().toPlainString(); }

    private UkuranBadan terpilih() {
        int r = tabel.getSelectedRow();
        if (r < 0) return null;
        int id = (Integer) model.getValueAt(tabel.convertRowIndexToModel(r), 0);
        for (UkuranBadan u : data) if (u.getIdUkuran() == id) return u;
        return null;
    }

    private BigDecimal[] nilaiAtasan(UkuranBadan u) {
        return new BigDecimal[] { u.getPanjangBaju(), u.getLebarBahu(), u.getLingkarLeher(), u.getLingkarBadan(), u.getPanjangLengan() };
    }

    private BigDecimal[] nilaiBawahan(UkuranBadan u) {
        return new BigDecimal[] { u.getPanjangCelana(), u.getLingkarPinggang(), u.getLingkarPanggul(), u.getPanjangPesak(),
                                  u.getLingkarPaha(), u.getLingkarLutut(), u.getLingkarBawah() };
    }

    private void isiDariTabel() {
        UkuranBadan u = terpilih();
        if (u == null) return;
        pilihPelanggan(u.getIdPelanggan());
        txtTgl.setText(Ui.tgl(u.getTglUkur()));
        BigDecimal[] a = nilaiAtasan(u), b = nilaiBawahan(u);
        for (int i = 0; i < 5; i++) fAtasan[i].setText(teks(a[i]).equals("-") ? "" : teks(a[i]));
        for (int i = 0; i < 7; i++) fBawahan[i].setText(teks(b[i]).equals("-") ? "" : teks(b[i]));
        String jl = u.getJenisLengan();
        if ("PENDEK".equals(jl)) rdPendek.setSelected(true); else if ("PANJANG".equals(jl)) rdPanjang.setSelected(true); else rdTanpa.setSelected(true);
        txtCatatan.setText(u.getCatatan() == null ? "" : u.getCatatan());
    }

    private void bersihkan() {
        for (JTextField f : fAtasan) f.setText("");
        for (JTextField f : fBawahan) f.setText("");
        rdTanpa.setSelected(true);
        txtCatatan.setText("");
        txtTgl.setText(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        tabel.clearSelection();
    }

    /** Mengembalikan pesan galat pertama, atau null bila seluruh isian valid. */
    private String periksa() {
        if (cmbPelanggan.getSelectedItem() == null) return "Pelanggan wajib dipilih.";
        try { Ui.tanggal(txtTgl.getText()); }
        catch (IllegalArgumentException e) { return "Tanggal ukur harus berformat yyyy-MM-dd, contoh 2026-06-05."; }
        boolean adaIsi = false;
        for (int i = 0; i < 5; i++) {
            String g = Validasi.ukuranOpsional(fAtasan[i].getText(), namaAtasan[i]);
            if (g != null) return g;
            adaIsi |= !fAtasan[i].getText().trim().isEmpty();
        }
        for (int i = 0; i < 7; i++) {
            String g = Validasi.ukuranOpsional(fBawahan[i].getText(), namaBawahan[i]);
            if (g != null) return g;
            adaIsi |= !fBawahan[i].getText().trim().isEmpty();
        }
        if (!adaIsi) return "Isi minimal satu ukuran (atasan atau bawahan).";
        return null;
    }

    private UkuranBadan dariForm() {
        UkuranBadan u = new UkuranBadan();
        u.setIdPelanggan(((Pelanggan) cmbPelanggan.getSelectedItem()).getIdPelanggan());
        u.setTglUkur(Ui.tanggal(txtTgl.getText()));
        u.setPanjangBaju(Validasi.keDesimal(fAtasan[0].getText())); u.setLebarBahu(Validasi.keDesimal(fAtasan[1].getText()));
        u.setLingkarLeher(Validasi.keDesimal(fAtasan[2].getText())); u.setLingkarBadan(Validasi.keDesimal(fAtasan[3].getText()));
        u.setPanjangLengan(Validasi.keDesimal(fAtasan[4].getText()));
        u.setJenisLengan(rdPendek.isSelected() ? "PENDEK" : rdPanjang.isSelected() ? "PANJANG" : null);
        u.setPanjangCelana(Validasi.keDesimal(fBawahan[0].getText())); u.setLingkarPinggang(Validasi.keDesimal(fBawahan[1].getText()));
        u.setLingkarPanggul(Validasi.keDesimal(fBawahan[2].getText())); u.setPanjangPesak(Validasi.keDesimal(fBawahan[3].getText()));
        u.setLingkarPaha(Validasi.keDesimal(fBawahan[4].getText())); u.setLingkarLutut(Validasi.keDesimal(fBawahan[5].getText()));
        u.setLingkarBawah(Validasi.keDesimal(fBawahan[6].getText()));
        u.setCatatan(txtCatatan.getText().trim());
        return u;
    }

    private void simpan(boolean baru) {
        UkuranBadan lama = terpilih();
        if (!baru && lama == null) { Ui.galat(this, "Pilih satu baris pada tabel yang akan diubah."); return; }
        String g = periksa();
        if (g != null) { Ui.galat(this, g); return; }
        try {
            UkuranBadan u = dariForm();
            if (baru) dao.tambah(u); else { u.setIdUkuran(lama.getIdUkuran()); dao.ubah(u); }
            Ui.info(this, baru ? "Ukuran badan berhasil disimpan." : "Ukuran badan berhasil diubah.");
            if (baru) bersihkan();
            muat();
        } catch (SQLException ex) { Ui.galat(this, GalatDb.pesan(ex)); }
    }

    private void hapus() {
        UkuranBadan u = terpilih();
        if (u == null) { Ui.galat(this, "Pilih satu baris pada tabel yang akan dihapus."); return; }
        if (!Ui.tanya(this, "Hapus catatan ukuran tanggal " + Ui.tgl(u.getTglUkur()) + " milik " + u.getNamaPelanggan() + "?")) return;
        try {
            dao.hapus(u.getIdUkuran());
            Ui.info(this, "Catatan ukuran berhasil dihapus.");
            bersihkan();
            muat();
        } catch (SQLException ex) { Ui.galat(this, GalatDb.pesan(ex)); }
    }
}
