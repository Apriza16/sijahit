package sijahit.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import sijahit.dao.PesananDao;
import sijahit.model.Pesanan;
import sijahit.model.PesananDetail;
import sijahit.model.RiwayatStatus;
import sijahit.util.GalatDb;
import sijahit.util.Sesi;
import sijahit.util.Ui;

/** Monitoring pesanan (Admin): daftar + filter + pencarian, ubah status, ubah/batalkan pesanan. */
public class FrmMonitoring extends FrmDasar {
    private final JComboBox<String> cmbFilter = new JComboBox<>();
    private final JTextField txtCari = Ui.teks(18);
    private final DefaultTableModel model = Ui.modelTabel("Kode", "Pelanggan", "Tgl pesan", "Target", "Status");
    private final JTable tabel = new JTable(model);
    private final JTextArea txtDetail = new JTextArea(6, 24);
    private final DefaultTableModel modelRiwayat = Ui.modelTabel("Waktu", "Status", "Petugas", "Catatan");
    private final JTable tabelRiwayat = new JTable(modelRiwayat);
    private final JComboBox<String> cmbStatusBaru = new JComboBox<>(PesananDao.ALUR_STATUS);
    private final JTextField txtCatatan = Ui.teks(16);
    private final JLabel lblJumlah = new JLabel(" ");
    private final PesananDao dao = new PesananDao();
    private List<Pesanan> data = new ArrayList<>();

    public FrmMonitoring() {
        super("Monitoring Pesanan");
        setSize(1050, 540);
        setLayout(new BorderLayout());

        cmbFilter.addItem("Semua");
        for (String s : PesananDao.ALUR_STATUS) cmbFilter.addItem(s);
        cmbFilter.addItem("Dibatalkan");
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        filter.add(new JLabel("Filter status")); filter.add(cmbFilter);
        filter.add(new JLabel("Cari (kode / nama)")); filter.add(txtCari);
        JButton btnCari = Ui.tombol("Cari");
        JButton btnSegar = Ui.tombol("Segarkan");
        filter.add(btnCari); filter.add(btnSegar);
        add(filter, BorderLayout.NORTH);

        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setBorder(BorderFactory.createTitledBorder("Daftar Pesanan Masuk"));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        kiri.add(Ui.gulir(tabel), BorderLayout.CENTER);
        kiri.add(lblJumlah, BorderLayout.SOUTH);

        JPanel kanan = new JPanel(new GridLayout(2, 1, 0, 4));
        JPanel pDetail = new JPanel(new BorderLayout());
        pDetail.setBorder(BorderFactory.createTitledBorder("Detail Pesanan"));
        txtDetail.setEditable(false);
        pDetail.add(new javax.swing.JScrollPane(txtDetail));
        JPanel pRiwayat = new JPanel(new BorderLayout());
        pRiwayat.setBorder(BorderFactory.createTitledBorder("Riwayat Status"));
        pRiwayat.add(Ui.gulir(tabelRiwayat));
        kanan.add(pDetail); kanan.add(pRiwayat);

        javax.swing.JSplitPane belah = new javax.swing.JSplitPane(javax.swing.JSplitPane.HORIZONTAL_SPLIT, kiri, kanan);
        belah.setResizeWeight(0.55);
        add(belah, BorderLayout.CENTER);

        JPanel ubah = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        ubah.setBorder(BorderFactory.createTitledBorder("Perbarui Status Pesanan"));
        ubah.add(new JLabel("Status baru")); ubah.add(cmbStatusBaru);
        ubah.add(new JLabel("Catatan")); ubah.add(txtCatatan);
        JButton btnStatus = Ui.tombol("Simpan Status", Ui.BIRU);
        JButton btnUbah = Ui.tombol("Ubah Pesanan...");
        JButton btnBatal = Ui.tombol("Batalkan Pesanan", Ui.MERAH);
        ubah.add(btnStatus); ubah.add(btnUbah); ubah.add(btnBatal);
        add(ubah, BorderLayout.SOUTH);

        int[] lebar = { 135, 110, 115, 80, 110 };
        for (int i = 0; i < lebar.length; i++) tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        tabel.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) tampilDetail(); });
        btnCari.addActionListener(e -> muat());
        txtCari.addActionListener(e -> muat());
        cmbFilter.addActionListener(e -> muat());
        btnSegar.addActionListener(e -> { txtCari.setText(""); cmbFilter.setSelectedIndex(0); muat(); });
        btnStatus.addActionListener(e -> ubahStatus());
        btnUbah.addActionListener(e -> ubahPesanan());
        btnBatal.addActionListener(e -> batalkan());
        muat();
    }

    private void muat() {
        try {
            data = dao.cari((String) cmbFilter.getSelectedItem(), txtCari.getText(), 0);
            model.setRowCount(0);
            for (Pesanan p : data)
                model.addRow(new Object[] { p.getKodePesanan(), p.getNamaPelanggan(), Ui.tglJam(p.getTglPesan()),
                        Ui.tgl(p.getTglTarget()), p.getStatus() });
            lblJumlah.setText("  " + data.size() + " pesanan");
            txtDetail.setText(""); modelRiwayat.setRowCount(0);
        } catch (SQLException ex) { Ui.galat(this, GalatDb.pesan(ex)); }
    }

    private Pesanan terpilih() {
        int r = tabel.getSelectedRow();
        return r < 0 ? null : data.get(r);
    }

    private void tampilDetail() {
        Pesanan p = terpilih();
        if (p == null) return;
        try {
            List<PesananDetail> d = dao.detailDari(p.getIdPesanan());
            p.setDetail(d);
            StringBuilder sb = new StringBuilder();
            sb.append("Kode      : ").append(p.getKodePesanan()).append('\n');
            sb.append("Pelanggan : ").append(p.getNamaPelanggan()).append('\n');
            sb.append("Target    : ").append(Ui.tgl(p.getTglTarget())).append('\n');
            int n = 1;
            for (PesananDetail x : d)
                sb.append(n++).append(". ").append(x.getJenisPakaian()).append(", ").append(x.getJenisBahan())
                  .append(x.getModel() == null || x.getModel().isEmpty() ? "" : " (" + x.getModel() + ")")
                  .append(" x").append(x.getJumlah()).append(" @ ").append(Ui.rupiah(x.getHarga())).append('\n');
            sb.append("Total     : ").append(Ui.rupiah(p.getTotal()));
            txtDetail.setText(sb.toString());
            txtDetail.setCaretPosition(0);
            modelRiwayat.setRowCount(0);
            for (RiwayatStatus r : dao.riwayatDari(p.getIdPesanan()))
                modelRiwayat.addRow(new Object[] { Ui.tglJam(r.getWaktu()), r.getStatusBaru(), r.getNamaPetugas(),
                        r.getCatatan() == null ? "" : r.getCatatan() });
            cmbStatusBaru.setSelectedItem(p.getStatus());
        } catch (SQLException ex) { Ui.galat(this, GalatDb.pesan(ex)); }
    }

    private void ubahStatus() {
        Pesanan p = terpilih();
        if (p == null) { Ui.galat(this, "Pilih satu pesanan pada tabel."); return; }
        try {
            dao.ubahStatus(p.getIdPesanan(), (String) cmbStatusBaru.getSelectedItem(), txtCatatan.getText(),
                    Sesi.pengguna().getIdPengguna());
            txtCatatan.setText("");
            int baris = tabel.getSelectedRow();
            muat();
            if (baris >= 0 && baris < tabel.getRowCount()) tabel.setRowSelectionInterval(baris, baris);
            Ui.info(this, "Status pesanan berhasil diperbarui.");
        } catch (SQLException ex) { Ui.galat(this, ex.getErrorCode() == 0 ? ex.getMessage() : GalatDb.pesan(ex)); }
    }

    private void ubahPesanan() {
        Pesanan p = terpilih();
        if (p == null) { Ui.galat(this, "Pilih satu pesanan pada tabel."); return; }
        try {
            DlgUbahPesanan d = new DlgUbahPesanan(SwingUtilities.getWindowAncestor(this), p, dao.detailDari(p.getIdPesanan()));
            d.setVisible(true);
            if (d.isTersimpan()) { int r = tabel.getSelectedRow(); muat(); if (r >= 0 && r < tabel.getRowCount()) tabel.setRowSelectionInterval(r, r); }
        } catch (SQLException ex) { Ui.galat(this, GalatDb.pesan(ex)); }
    }

    private void batalkan() {
        Pesanan p = terpilih();
        if (p == null) { Ui.galat(this, "Pilih satu pesanan pada tabel."); return; }
        if (!Ui.tanya(this, "Batalkan pesanan " + p.getKodePesanan() + "?")) return;
        try {
            dao.batalkan(p.getIdPesanan(), Sesi.pengguna().getIdPengguna());
            muat();
            Ui.info(this, "Pesanan dibatalkan.");
        } catch (SQLException ex) { Ui.galat(this, ex.getErrorCode() == 0 ? ex.getMessage() : GalatDb.pesan(ex)); }
    }
}
