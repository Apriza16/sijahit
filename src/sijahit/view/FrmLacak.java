package sijahit.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import sijahit.dao.PesananDao;
import sijahit.model.Pesanan;
import sijahit.model.RiwayatStatus;
import sijahit.util.GalatDb;
import sijahit.util.Sesi;
import sijahit.util.Ui;

/** Pelanggan melacak status dan riwayat status pesanan miliknya sendiri. */
public class FrmLacak extends FrmDasar {
    private final DefaultTableModel model = Ui.modelTabel("Kode", "Tgl pesan", "Target", "Status");
    private final JTable tabel = new JTable(model);
    private final DefaultTableModel modelRiwayat = Ui.modelTabel("Waktu", "Status", "Catatan");
    private final JTable tabelRiwayat = new JTable(modelRiwayat);
    private final PesananDao dao = new PesananDao();
    private List<Pesanan> data = new ArrayList<>();

    public FrmLacak() {
        super("Lacak Pesanan Saya");
        setSize(640, 480);
        setLayout(new BorderLayout());
        JPanel isi = new JPanel(new GridLayout(2, 1, 0, 6));
        JPanel a = new JPanel(new BorderLayout());
        a.setBorder(BorderFactory.createTitledBorder("Pesanan Saya"));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        a.add(Ui.gulir(tabel));
        JPanel b = new JPanel(new BorderLayout());
        b.setBorder(BorderFactory.createTitledBorder("Riwayat Status Pesanan Terpilih"));
        b.add(Ui.gulir(tabelRiwayat));
        isi.add(a); isi.add(b);
        add(isi, BorderLayout.CENTER);
        JButton segar = Ui.tombol("Segarkan", Ui.BIRU);
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(segar);
        add(bawah, BorderLayout.SOUTH);
        segar.addActionListener(e -> muat());
        tabel.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) tampilRiwayat(); });
        muat();
    }

    private void muat() {
        try {
            // idPelanggan diambil dari sesi login: pelanggan tidak dapat melihat pesanan orang lain
            data = dao.cari("Semua", "", Sesi.idPelanggan());
            model.setRowCount(0);
            for (Pesanan p : data) model.addRow(new Object[] { p.getKodePesanan(), Ui.tglJam(p.getTglPesan()), Ui.tgl(p.getTglTarget()), p.getStatus() });
            modelRiwayat.setRowCount(0);
            if (!data.isEmpty()) tabel.setRowSelectionInterval(0, 0);
        } catch (SQLException ex) { Ui.galat(this, GalatDb.pesan(ex)); }
    }

    private void tampilRiwayat() {
        int r = tabel.getSelectedRow();
        if (r < 0) return;
        try {
            modelRiwayat.setRowCount(0);
            for (RiwayatStatus x : dao.riwayatDari(data.get(r).getIdPesanan()))
                modelRiwayat.addRow(new Object[] { Ui.tglJam(x.getWaktu()), x.getStatusBaru(), x.getCatatan() == null ? "" : x.getCatatan() });
        } catch (SQLException ex) { Ui.galat(this, GalatDb.pesan(ex)); }
    }
}
