package sijahit.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import sijahit.dao.PenggunaDao;
import sijahit.model.Pelanggan;
import sijahit.model.Pengguna;
import sijahit.util.GalatDb;
import sijahit.util.PasswordUtil;
import sijahit.util.Ui;
import sijahit.util.Validasi;

/** Dialog registrasi akun pelanggan (akun + profil disimpan dalam satu transaksi). */
public class FrmRegistrasi extends JDialog {
    private final JTextField txtUsername = Ui.teks(20);
    private final JTextField txtNama = Ui.teks(20);
    private final JTextField txtNoHp = Ui.teks(20);
    private final JTextField txtAlamat = Ui.teks(20);
    private final JPasswordField txtSandi = new JPasswordField(20);
    private final JPasswordField txtUlang = new JPasswordField(20);
    private final PenggunaDao dao = new PenggunaDao();

    public FrmRegistrasi(JFrame induk) {
        super(induk, "Registrasi Akun Pelanggan", true);
        setLayout(new BorderLayout());
        JPanel isi = new JPanel(new GridBagLayout());
        isi.setBorder(BorderFactory.createEmptyBorder(12, 16, 4, 16));
        Ui.baris(isi, 0, "Username", txtUsername);
        Ui.baris(isi, 1, "Nama lengkap", txtNama);
        Ui.baris(isi, 2, "Nomor HP", txtNoHp);
        Ui.baris(isi, 3, "Alamat", txtAlamat);
        Ui.baris(isi, 4, "Kata sandi", txtSandi);
        Ui.baris(isi, 5, "Ulangi sandi", txtUlang);
        add(isi, BorderLayout.CENTER);

        JButton simpan = Ui.tombol("Daftar", Ui.BIRU);
        JButton batal = Ui.tombol("Batal");
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        bawah.add(simpan);
        bawah.add(batal);
        add(bawah, BorderLayout.SOUTH);
        simpan.addActionListener(e -> daftar());
        batal.addActionListener(e -> dispose());
        pack();
        setLocationRelativeTo(induk);
    }

    private void daftar() {
        String galat = Validasi.username(txtUsername.getText());
        if (galat == null) galat = Validasi.wajib(txtNama.getText(), "Nama lengkap");
        if (galat == null) galat = Validasi.noHp(txtNoHp.getText());
        if (galat == null) galat = Validasi.sandi(txtSandi.getPassword());
        if (galat == null && !java.util.Arrays.equals(txtSandi.getPassword(), txtUlang.getPassword()))
            galat = "Kata sandi dan ulangi sandi tidak sama.";
        if (galat != null) { Ui.galat(this, galat); return; }
        try {
            if (dao.usernameAda(txtUsername.getText().trim())) {
                Ui.galat(this, "Username sudah dipakai. Pilih username lain.");
                return;
            }
            Pengguna akun = new Pengguna();
            akun.setUsername(txtUsername.getText().trim());
            akun.setNamaLengkap(txtNama.getText().trim());
            akun.setPasswordHash(PasswordUtil.hash(txtSandi.getPassword()));
            Pelanggan profil = new Pelanggan();
            profil.setNama(txtNama.getText().trim());
            profil.setNoHp(txtNoHp.getText().trim());
            profil.setAlamat(txtAlamat.getText().trim());
            dao.daftarPelanggan(akun, profil);
            Ui.info(this, "Registrasi berhasil. Silakan login dengan username Anda.");
            dispose();
        } catch (SQLException ex) {
            Ui.galat(this, GalatDb.pesan(ex));
        }
    }
}
