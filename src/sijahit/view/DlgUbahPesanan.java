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
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import sijahit.dao.PesananDao;
import sijahit.model.Pesanan;
import sijahit.model.PesananDetail;
import sijahit.util.GalatDb;
import sijahit.util.Ui;
import sijahit.util.Validasi;

/** Dialog Admin untuk menetapkan harga tiap item, target selesai, dan catatan pesanan. */
public class DlgUbahPesanan extends JDialog {
    private final Pesanan pesanan;
    private final List<PesananDetail> item;
    private final JTextField txtTarget = Ui.teks(10);
    private final JTextField txtCatatan = Ui.teks(30);
    private final DefaultTableModel model;
    private final JTable tabel;
    private boolean tersimpan = false;

    public DlgUbahPesanan(java.awt.Window induk, Pesanan p, List<PesananDetail> daftar) {
        super(induk, "Ubah Pesanan " + p.getKodePesanan(), ModalityType.APPLICATION_MODAL);
        this.pesanan = p;
        this.item = daftar;
        setLayout(new BorderLayout());
        JPanel atas = new JPanel(new GridBagLayout());
        atas.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));
        Ui.baris(atas, 0, "Target selesai (yyyy-MM-dd)", txtTarget);
        Ui.baris(atas, 1, "Catatan", txtCatatan);
        add(atas, BorderLayout.NORTH);
        txtTarget.setText(p.getTglTarget() == null ? "" : Ui.tgl(p.getTglTarget()));
        txtCatatan.setText(p.getCatatan() == null ? "" : p.getCatatan());

        model = new DefaultTableModel(new String[] { "Kategori", "Jenis pakaian", "Bahan", "Model", "Jml", "Harga satuan (Rp)" }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 5; }   // hanya harga yang dapat disunting
        };
        for (PesananDetail d : daftar)
            model.addRow(new Object[] { d.getKategori(), d.getJenisPakaian(), d.getJenisBahan(),
                    d.getModel() == null ? "" : d.getModel(), d.getJumlah(), d.getHarga().toPlainString() });
        tabel = new JTable(model);
        add(Ui.gulir(tabel), BorderLayout.CENTER);

        JButton simpan = Ui.tombol("Simpan", Ui.BIRU);
        JButton batal = Ui.tombol("Batal");
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        bawah.add(simpan); bawah.add(batal);
        add(bawah, BorderLayout.SOUTH);
        simpan.addActionListener(e -> simpan());
        batal.addActionListener(e -> dispose());
        setSize(720, 340);
        setLocationRelativeTo(induk);
    }

    public boolean isTersimpan() { return tersimpan; }

    private void simpan() {
        if (tabel.isEditing()) tabel.getCellEditor().stopCellEditing();
        java.sql.Date target = null;
        if (!txtTarget.getText().trim().isEmpty()) {
            try { target = Ui.tanggal(txtTarget.getText()); }
            catch (IllegalArgumentException e) { Ui.galat(this, "Target selesai harus berformat yyyy-MM-dd."); return; }
        }
        List<PesananDetail> baru = new ArrayList<>();
        for (int i = 0; i < item.size(); i++) {
            String h = String.valueOf(model.getValueAt(i, 5));
            String g = Validasi.rupiah(h, "Harga baris " + (i + 1));
            if (g == null && h.trim().isEmpty()) g = "Harga baris " + (i + 1) + " wajib diisi (isi 0 bila belum ditetapkan).";
            if (g != null) { Ui.galat(this, g); return; }
            PesananDetail d = item.get(i);
            d.setHarga(new BigDecimal(h.trim()));
            baru.add(d);
        }
        pesanan.setTglTarget(target);
        pesanan.setCatatan(txtCatatan.getText().trim());
        pesanan.setDetail(baru);
        try {
            new PesananDao().perbarui(pesanan);
            tersimpan = true;
            Ui.info(this, "Pesanan berhasil diperbarui.");
            dispose();
        } catch (SQLException ex) { Ui.galat(this, GalatDb.pesan(ex)); }
    }
}
