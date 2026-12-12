package sijahit.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import sijahit.dao.AturanRekomendasiDao;
import sijahit.model.AturanRekomendasi;
import sijahit.util.GalatDb;
import sijahit.util.Ui;
import sijahit.util.Validasi;

/** Panel rekomendasi model berbasis aturan; dipakai FrmRekomendasi dan dialog pada FrmPesananBaru. */
public class PanelRekomendasi extends JPanel {
    private final JComboBox<String> cmbBahan = new JComboBox<>();
    private final JComboBox<String> cmbAcara = new JComboBox<>();
    private final JRadioButton rdPria = new JRadioButton("Pria", true);
    private final JRadioButton rdWanita = new JRadioButton("Wanita");
    private final DefaultListModel<AturanRekomendasi> daftar = new DefaultListModel<>();
    private final JList<AturanRekomendasi> lst = new JList<>(daftar);
    private final JTextArea txtHasil = new JTextArea(6, 40);
    private final JButton btnPakai = Ui.tombol("Pakai pada Pesanan", Ui.HIJAU);
    private final AturanRekomendasiDao dao = new AturanRekomendasiDao();

    /** @param pemakai dipanggil saat model dipilih (null = tombol "Pakai" disembunyikan) */
    public PanelRekomendasi(Consumer<AturanRekomendasi> pemakai) {
        setLayout(new BorderLayout(0, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel param = new JPanel(new GridBagLayout());
        param.setBorder(BorderFactory.createTitledBorder("Parameter Preferensi"));
        Ui.baris(param, 0, "Bahan kain", cmbBahan);
        Ui.baris(param, 1, "Jenis acara", cmbAcara);
        ButtonGroup g = new ButtonGroup();
        g.add(rdPria); g.add(rdWanita);
        JPanel pg = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        pg.add(rdPria); pg.add(rdWanita);
        Ui.baris(param, 2, "Pengguna", pg);
        JButton btnCari = Ui.tombol("Dapatkan Rekomendasi", Ui.BIRU);
        Ui.tambah(param, btnCari, 1, 3, 1, 0);
        add(param, BorderLayout.NORTH);

        JPanel hasil = new JPanel(new BorderLayout(0, 4));
        hasil.setBorder(BorderFactory.createTitledBorder("Hasil Rekomendasi (dari tabel aturan_rekomendasi)"));
        lst.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lst.setVisibleRowCount(4);
        hasil.add(new javax.swing.JScrollPane(lst), BorderLayout.NORTH);
        txtHasil.setEditable(false);
        txtHasil.setLineWrap(true);
        txtHasil.setWrapStyleWord(true);
        hasil.add(new javax.swing.JScrollPane(txtHasil), BorderLayout.CENTER);
        if (pemakai != null) {
            JPanel pb = new JPanel(new FlowLayout(FlowLayout.LEFT));
            pb.add(btnPakai);
            hasil.add(pb, BorderLayout.SOUTH);
        }
        add(hasil, BorderLayout.CENTER);

        btnCari.addActionListener(e -> cari());
        lst.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) tampil(); });
        btnPakai.addActionListener(e -> {
            AturanRekomendasi a = lst.getSelectedValue();
            if (a == null) { Ui.galat(this, "Pilih satu model pada daftar hasil."); return; }
            pemakai.accept(a);
        });
        muatCombo();
    }

    private void muatCombo() {
        try {
            for (String b : dao.daftarNilai(true)) cmbBahan.addItem(b);
            for (String a : dao.daftarNilai(false)) cmbAcara.addItem(a);
        } catch (SQLException ex) { Ui.galat(this, GalatDb.pesan(ex)); }
    }

    private void cari() {
        String g = cmbBahan.getSelectedItem() == null ? "Bahan kain wajib dipilih." : null;
        if (g == null && cmbAcara.getSelectedItem() == null) g = "Jenis acara wajib dipilih.";
        if (g != null) { Ui.galat(this, g); return; }
        try {
            List<AturanRekomendasi> hasil = dao.rekomendasi((String) cmbBahan.getSelectedItem(),
                    (String) cmbAcara.getSelectedItem(), rdPria.isSelected() ? "PRIA" : "WANITA");
            daftar.clear();
            for (AturanRekomendasi a : hasil) daftar.addElement(a);
            if (hasil.isEmpty()) txtHasil.setText("Belum ada aturan untuk kombinasi tersebut. Admin dapat menambahkannya di menu Master > Aturan Rekomendasi.");
            else lst.setSelectedIndex(0);
        } catch (SQLException ex) { Ui.galat(this, GalatDb.pesan(ex)); }
    }

    private void tampil() {
        AturanRekomendasi a = lst.getSelectedValue();
        if (a == null) return;
        txtHasil.setText("Parameter: " + a.getBahanKain() + " | " + a.getJenisAcara() + " | " + a.getJenisPengguna()
                + "\n\n" + a.getNamaModel() + "\nModel: " + a.getDeskripsiModel()
                + (a.getPadananBawahan() == null ? "" : "\nBawahan: " + a.getPadananBawahan()));
        txtHasil.setCaretPosition(0);
    }
}
