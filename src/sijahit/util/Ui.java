package sijahit.util;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Fungsi bantu tampilan agar kode form tetap ringkas. */
public final class Ui {
    public static final Color BIRU = new Color(22, 49, 94);
    public static final Color JINGGA = new Color(194, 106, 0);
    public static final Color HIJAU = new Color(30, 123, 75);
    public static final Color MERAH = new Color(176, 40, 40);

    private Ui() { }

    public static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void galat(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean tanya(Component induk, String pesan) {
        return JOptionPane.showConfirmDialog(induk, pesan, "Konfirmasi", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static JTextField teks(int kolom) { return new JTextField(kolom); }

    public static JButton tombol(String teks) { return new JButton(teks); }

    public static JButton tombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        return b;
    }

    public static JLabel judul(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 14f));
        l.setForeground(BIRU);
        return l;
    }

    /** Model tabel yang tidak dapat disunting langsung (perubahan lewat form isian). */
    public static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    public static JScrollPane gulir(JTable t) { return new JScrollPane(t); }

    public static GridBagConstraints gbc(int x, int y, int lebar, double bobotX) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x; c.gridy = y; c.gridwidth = lebar; c.weightx = bobotX;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(3, 5, 3, 5);
        return c;
    }

    public static void tambah(JPanel p, JComponent k, int x, int y, int lebar, double bobotX) {
        p.add(k, gbc(x, y, lebar, bobotX));
    }

    public static void baris(JPanel p, int y, String label, JComponent isian) {
        tambah(p, new JLabel(label), 0, y, 1, 0);
        tambah(p, isian, 1, y, 1, 1);
    }

    /** Mengurai tanggal yyyy-MM-dd; melempar IllegalArgumentException bila tidak valid. */
    public static java.sql.Date tanggal(String s) {
        java.sql.Date d = java.sql.Date.valueOf(s.trim());   // IAE bila format salah
        return d;
    }

    public static String tgl(java.util.Date d) { return d == null ? "-" : new SimpleDateFormat("yyyy-MM-dd").format(d); }

    public static String tglJam(java.util.Date d) { return d == null ? "-" : new SimpleDateFormat("yyyy-MM-dd HH:mm").format(d); }

    public static String rupiah(BigDecimal b) {
        NumberFormat f = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        f.setMaximumFractionDigits(0);
        return f.format(b == null ? BigDecimal.ZERO : b);
    }
}
