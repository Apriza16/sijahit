package sijahit.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import sijahit.dao.PenggunaDao;
import sijahit.model.Pengguna;
import sijahit.util.GalatDb;
import sijahit.util.PasswordUtil;
import sijahit.util.Sesi;
import sijahit.util.Ui;
import sijahit.util.Validasi;

/** Form login: memeriksa username + hash sandi, lalu membuka FrmUtama sesuai peran. */
public class FrmLogin extends JFrame {
    private final JTextField txtUsername = Ui.teks(20);
    private final JPasswordField txtSandi = new JPasswordField(20);
    private final JCheckBox chkLihat = new JCheckBox("Tampilkan kata sandi");
    private final JButton btnMasuk = Ui.tombol("Masuk", Ui.BIRU);
    private final JButton btnDaftar = Ui.tombol("Daftar Akun Pelanggan");
    private final PenggunaDao dao = new PenggunaDao();

    public FrmLogin() {
        super("SIJAHIT - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel kepala = new JPanel(new GridBagLayout());
        kepala.setBackground(Ui.BIRU);
        kepala.setPreferredSize(new Dimension(420, 72));
        JPanel isiKepala = new JPanel(new BorderLayout());
        isiKepala.setOpaque(false);
        JLabel nama = new JLabel("SIJAHIT", SwingConstants.CENTER);
        nama.setFont(nama.getFont().deriveFont(java.awt.Font.BOLD, 26f));
        nama.setForeground(new Color(235, 200, 120));
        JLabel sub = new JLabel("Sistem Informasi Monitoring Pesanan Jahit", SwingConstants.CENTER);
        sub.setForeground(Color.WHITE);
        isiKepala.add(nama, BorderLayout.CENTER);
        isiKepala.add(sub, BorderLayout.SOUTH);
        kepala.add(isiKepala);
        add(kepala, BorderLayout.NORTH);

        JPanel isi = new JPanel(new GridBagLayout());
        isi.setBorder(BorderFactory.createEmptyBorder(16, 24, 8, 24));
        Ui.baris(isi, 0, "Username", txtUsername);
        Ui.baris(isi, 1, "Kata sandi", txtSandi);
        Ui.tambah(isi, chkLihat, 1, 2, 1, 0);
        add(isi, BorderLayout.CENTER);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        tombol.add(btnMasuk);
        tombol.add(btnDaftar);
        add(tombol, BorderLayout.SOUTH);

        char bawaan = txtSandi.getEchoChar();
        chkLihat.addActionListener(e -> txtSandi.setEchoChar(chkLihat.isSelected() ? (char) 0 : bawaan));
        btnMasuk.addActionListener(e -> masuk());
        txtSandi.addActionListener(e -> masuk());
        btnDaftar.addActionListener(e -> new FrmRegistrasi(this).setVisible(true));
        getRootPane().setDefaultButton(btnMasuk);

        pack();
        setLocationRelativeTo(null);
    }

    private void masuk() {
        String galat = Validasi.wajib(txtUsername.getText(), "Username");
        if (galat == null && txtSandi.getPassword().length == 0) galat = "Kata sandi wajib diisi.";
        if (galat != null) { Ui.galat(this, galat); return; }
        try {
            Pengguna p = dao.cariByUsername(txtUsername.getText().trim());
            // Pesan sengaja sama untuk username salah dan sandi salah agar tidak membocorkan akun yang ada.
            if (p == null || !p.isAktif() || !PasswordUtil.verifikasi(txtSandi.getPassword(), p.getPasswordHash())) {
                Ui.galat(this, "Username atau kata sandi salah.");
                txtSandi.setText("");
                return;
            }
            Sesi.mulai(p, dao.idPelangganDari(p.getIdPengguna()));
            new FrmUtama().setVisible(true);
            dispose();
        } catch (SQLException ex) {
            Ui.galat(this, GalatDb.pesan(ex));
        }
    }
}
