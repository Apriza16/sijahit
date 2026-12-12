package sijahit.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import sijahit.dao.PelangganDao;
import sijahit.model.Pelanggan;
import sijahit.util.GalatDb;
import sijahit.util.Ui;
import sijahit.util.Validasi;

/** Modul master 1: data pelanggan (tambah, ubah, hapus, cari). */
public class FrmPelanggan extends FrmDasar {
    private final JTextField txtNama = Ui.teks(22);
    private final JTextField txtNoHp = Ui.teks(14);
    private final JTextField txtAlamat = Ui.teks(40);
    private final JTextField txtCari = Ui.teks(22);
    private final DefaultTableModel model = Ui.modelTabel("ID", "Nama", "No. HP", "Alamat", "Akun");
    private final JTable tabel = new JTable(model);
    private final JLabel lblJumlah = new JLabel(" ");
    private final PelangganDao dao = new PelangganDao();
    private List<Pelanggan> data = new ArrayList<>();

    public FrmPelanggan() {
        super("Data Pelanggan");
        setSize(760, 520);
        setLayout(new BorderLayout());

        JPanel isian = new JPanel(new GridBagLayout());
        isian.setBorder(BorderFactory.createTitledBorder("Data Pelanggan"));
        Ui.tambah(isian, new JLabel("Nama"), 0, 0, 1, 0);
        Ui.tambah(isian, txtNama, 1, 0, 1, 1);
        Ui.tambah(isian, new JLabel("No. HP"), 2, 0, 1, 0);
        Ui.tambah(isian, txtNoHp, 3, 0, 1, 1);
        Ui.tambah(isian, new JLabel("Alamat"), 0, 1, 1, 0);
        Ui.tambah(isian, txtAlamat, 1, 1, 3, 1);

        JButton btnTambah = Ui.tombol("Tambah", Ui.BIRU);
        JButton btnUbah = Ui.tombol("Ubah");
        JButton btnHapus = Ui.tombol("Hapus", Ui.MERAH);
        JButton btnBersih = Ui.tombol("Bersihkan");
        JButton btnUkuran = Ui.tombol("Ukuran Badan...", Ui.JINGGA);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        tombol.add(btnTambah); tombol.add(btnUbah); tombol.add(btnHapus); tombol.add(btnBersih); tombol.add(btnUkuran);
        Ui.tambah(isian, tombol, 0, 2, 4, 1);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        cari.add(new JLabel("Cari (nama / no. HP)"));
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
        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());
        btnCari.addActionListener(e -> muat(txtCari.getText()));
        txtCari.addActionListener(e -> muat(txtCari.getText()));
        btnSemua.addActionListener(e -> { txtCari.setText(""); muat(""); });
        btnUkuran.addActionListener(e -> bukaUkuran());
        muat("");
    }

    /** Mengisi JTable dari hasil query (ResultSet -> objek model -> baris tabel). */
    private void muat(String kata) {
        try {
            data = dao.cari(kata);
            model.setRowCount(0);
            for (Pelanggan p : data)
                model.addRow(new Object[] { p.getIdPelanggan(), p.getNama(), p.getNoHp(),
                        p.getAlamat() == null ? "" : p.getAlamat(), p.getIdPengguna() == null ? "Tidak" : "Ada" });
            lblJumlah.setText("  " + data.size() + " data ditampilkan");
        } catch (SQLException ex) {
            Ui.galat(this, GalatDb.pesan(ex));
        }
    }

    private Pelanggan terpilih() {
        int r = tabel.getSelectedRow();
        if (r < 0) return null;
        int id = (Integer) model.getValueAt(tabel.convertRowIndexToModel(r), 0);
        for (Pelanggan p : data) if (p.getIdPelanggan() == id) return p;
        return null;
    }

    private void isiDariTabel() {
        Pelanggan p = terpilih();
        if (p == null) return;
        txtNama.setText(p.getNama());
        txtNoHp.setText(p.getNoHp());
        txtAlamat.setText(p.getAlamat() == null ? "" : p.getAlamat());
    }

    private void bersihkan() {
        txtNama.setText(""); txtNoHp.setText(""); txtAlamat.setText("");
        tabel.clearSelection();
        txtNama.requestFocusInWindow();
    }

    private String periksa() {
        String g = Validasi.wajib(txtNama.getText(), "Nama");
        if (g == null) g = Validasi.noHp(txtNoHp.getText());
        return g;
    }

    private Pelanggan dariForm() {
        Pelanggan p = new Pelanggan();
        p.setNama(txtNama.getText().trim());
        p.setNoHp(txtNoHp.getText().trim());
        p.setAlamat(txtAlamat.getText().trim());
        return p;
    }

    private void tambah() {
        String g = periksa();
        if (g != null) { Ui.galat(this, g); return; }
        try {
            dao.tambah(dariForm());
            Ui.info(this, "Pelanggan berhasil ditambahkan.");
            bersihkan();
            muat(txtCari.getText());
        } catch (SQLException ex) { Ui.galat(this, GalatDb.pesan(ex)); }
    }

    private void ubah() {
        Pelanggan lama = terpilih();
        if (lama == null) { Ui.galat(this, "Pilih satu baris pada tabel yang akan diubah."); return; }
        String g = periksa();
        if (g != null) { Ui.galat(this, g); return; }
        try {
            Pelanggan p = dariForm();
            p.setIdPelanggan(lama.getIdPelanggan());
            dao.ubah(p);
            Ui.info(this, "Data pelanggan berhasil diubah.");
            muat(txtCari.getText());
        } catch (SQLException ex) { Ui.galat(this, GalatDb.pesan(ex)); }
    }

    private void hapus() {
        Pelanggan p = terpilih();
        if (p == null) { Ui.galat(this, "Pilih satu baris pada tabel yang akan dihapus."); return; }
        if (!Ui.tanya(this, "Hapus pelanggan \"" + p.getNama() + "\"?")) return;
        try {
            dao.hapus(p.getIdPelanggan());
            Ui.info(this, "Pelanggan berhasil dihapus.");
            bersihkan();
            muat(txtCari.getText());
        } catch (SQLException ex) { Ui.galat(this, GalatDb.pesan(ex)); }
    }

    private void bukaUkuran() {
        Pelanggan p = terpilih();
        FrmUkuranBadan f = new FrmUkuranBadan();
        if (p != null) f.pilihPelanggan(p.getIdPelanggan());
        buka(f);
    }
}
