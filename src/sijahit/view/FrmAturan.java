package sijahit.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import sijahit.dao.AturanRekomendasiDao;
import sijahit.model.AturanRekomendasi;
import sijahit.util.GalatDb;
import sijahit.util.Ui;
import sijahit.util.Validasi;

/** Modul master 3: aturan rekomendasi model pakaian (tambah, ubah, hapus, cari). */
public class FrmAturan extends FrmDasar {
    private final JTextField txtBahan = Ui.teks(14);
    private final JTextField txtAcara = Ui.teks(14);
    private final JComboBox<String> cmbPengguna = new JComboBox<>(new String[] { "PRIA", "WANITA" });
    private final JTextField txtModel = Ui.teks(30);
    private final JTextField txtDeskripsi = Ui.teks(50);
    private final JTextField txtPadanan = Ui.teks(50);
    private final JTextField txtCari = Ui.teks(22);
    private final DefaultTableModel model = Ui.modelTabel("ID", "Bahan", "Acara", "Pengguna", "Model", "Padanan Bawahan");
    private final JTable tabel = new JTable(model);
    private final JLabel lblJumlah = new JLabel(" ");
    private final AturanRekomendasiDao dao = new AturanRekomendasiDao();
    private List<AturanRekomendasi> data = new ArrayList<>();

    public FrmAturan() {
        super("Aturan Rekomendasi Model Pakaian");
        setSize(860, 520);
        setLayout(new BorderLayout());

        JPanel isian = new JPanel(new GridBagLayout());
        isian.setBorder(BorderFactory.createTitledBorder("Aturan Rekomendasi"));
        Ui.tambah(isian, new JLabel("Bahan kain"), 0, 0, 1, 0);  Ui.tambah(isian, txtBahan, 1, 0, 1, 1);
        Ui.tambah(isian, new JLabel("Jenis acara"), 2, 0, 1, 0); Ui.tambah(isian, txtAcara, 3, 0, 1, 1);
        Ui.tambah(isian, new JLabel("Pengguna"), 4, 0, 1, 0);    Ui.tambah(isian, cmbPengguna, 5, 0, 1, 0);
        Ui.tambah(isian, new JLabel("Nama model"), 0, 1, 1, 0);  Ui.tambah(isian, txtModel, 1, 1, 5, 1);
        Ui.tambah(isian, new JLabel("Deskripsi"), 0, 2, 1, 0);   Ui.tambah(isian, txtDeskripsi, 1, 2, 5, 1);
        Ui.tambah(isian, new JLabel("Padanan bawahan"), 0, 3, 1, 0); Ui.tambah(isian, txtPadanan, 1, 3, 5, 1);

        JButton btnTambah = Ui.tombol("Tambah", Ui.BIRU);
        JButton btnUbah = Ui.tombol("Ubah");
        JButton btnHapus = Ui.tombol("Hapus", Ui.MERAH);
        JButton btnBersih = Ui.tombol("Bersihkan");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        tombol.add(btnTambah); tombol.add(btnUbah); tombol.add(btnHapus); tombol.add(btnBersih);
        Ui.tambah(isian, tombol, 0, 4, 6, 1);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        cari.add(new JLabel("Cari (bahan / acara / model)"));
        cari.add(txtCari);
        JButton btnCari = Ui.tombol("Cari");
        JButton btnSemua = Ui.tombol("Tampilkan Semua");
        cari.add(btnCari); cari.add(btnSemua);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(isian, BorderLayout.NORTH);
        atas.add(cari, BorderLayout.SOUTH);
        add(atas, BorderLayout.NORTH);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setAutoCreateRowSorter(true);
        add(Ui.gulir(tabel), BorderLayout.CENTER);
        add(lblJumlah, BorderLayout.SOUTH);

        tabel.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) isiDariTabel(); });
        btnTambah.addActionListener(e -> simpan(true));
        btnUbah.addActionListener(e -> simpan(false));
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());
        btnCari.addActionListener(e -> muat(txtCari.getText()));
        txtCari.addActionListener(e -> muat(txtCari.getText()));
        btnSemua.addActionListener(e -> { txtCari.setText(""); muat(""); });
        muat("");
    }

    private void muat(String kata) {
        try {
            data = dao.cari(kata);
            model.setRowCount(0);
            for (AturanRekomendasi a : data)
                model.addRow(new Object[] { a.getIdAturan(), a.getBahanKain(), a.getJenisAcara(), a.getJenisPengguna(),
                        a.getNamaModel(), a.getPadananBawahan() == null ? "" : a.getPadananBawahan() });
            lblJumlah.setText("  " + data.size() + " aturan ditampilkan");
        } catch (SQLException ex) { Ui.galat(this, GalatDb.pesan(ex)); }
    }

    private AturanRekomendasi terpilih() {
        int r = tabel.getSelectedRow();
        if (r < 0) return null;
        int id = (Integer) model.getValueAt(tabel.convertRowIndexToModel(r), 0);
        for (AturanRekomendasi a : data) if (a.getIdAturan() == id) return a;
        return null;
    }

    private void isiDariTabel() {
        AturanRekomendasi a = terpilih();
        if (a == null) return;
        txtBahan.setText(a.getBahanKain()); txtAcara.setText(a.getJenisAcara());
        cmbPengguna.setSelectedItem(a.getJenisPengguna()); txtModel.setText(a.getNamaModel());
        txtDeskripsi.setText(a.getDeskripsiModel());
        txtPadanan.setText(a.getPadananBawahan() == null ? "" : a.getPadananBawahan());
    }

    private void bersihkan() {
        txtBahan.setText(""); txtAcara.setText(""); txtModel.setText(""); txtDeskripsi.setText(""); txtPadanan.setText("");
        cmbPengguna.setSelectedIndex(0);
        tabel.clearSelection();
    }

    private String periksa() {
        String g = Validasi.wajib(txtBahan.getText(), "Bahan kain");
        if (g == null) g = Validasi.wajib(txtAcara.getText(), "Jenis acara");
        if (g == null) g = Validasi.wajib(txtModel.getText(), "Nama model");
        if (g == null) g = Validasi.wajib(txtDeskripsi.getText(), "Deskripsi");
        return g;
    }

    private AturanRekomendasi dariForm() {
        AturanRekomendasi a = new AturanRekomendasi();
        a.setBahanKain(txtBahan.getText().trim()); a.setJenisAcara(txtAcara.getText().trim());
        a.setJenisPengguna((String) cmbPengguna.getSelectedItem()); a.setNamaModel(txtModel.getText().trim());
        a.setDeskripsiModel(txtDeskripsi.getText().trim()); a.setPadananBawahan(txtPadanan.getText().trim());
        return a;
    }

    private void simpan(boolean baru) {
        AturanRekomendasi lama = terpilih();
        if (!baru && lama == null) { Ui.galat(this, "Pilih satu baris pada tabel yang akan diubah."); return; }
        String g = periksa();
        if (g != null) { Ui.galat(this, g); return; }
        try {
            AturanRekomendasi a = dariForm();
            if (baru) dao.tambah(a); else { a.setIdAturan(lama.getIdAturan()); dao.ubah(a); }
            Ui.info(this, baru ? "Aturan berhasil ditambahkan." : "Aturan berhasil diubah.");
            if (baru) bersihkan();
            muat(txtCari.getText());
        } catch (SQLException ex) { Ui.galat(this, GalatDb.pesan(ex)); }
    }

    private void hapus() {
        AturanRekomendasi a = terpilih();
        if (a == null) { Ui.galat(this, "Pilih satu baris pada tabel yang akan dihapus."); return; }
        if (!Ui.tanya(this, "Hapus aturan \"" + a.getNamaModel() + "\"?")) return;
        try {
            dao.hapus(a.getIdAturan());
            Ui.info(this, "Aturan berhasil dihapus.");
            bersihkan();
            muat(txtCari.getText());
        } catch (SQLException ex) { Ui.galat(this, GalatDb.pesan(ex)); }
    }
}
