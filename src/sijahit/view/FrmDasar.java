package sijahit.view;

import javax.swing.JInternalFrame;

/** Kerangka dasar form anak (MDI): dapat diubah ukurannya, ditutup, dan diminimalkan. */
public abstract class FrmDasar extends JInternalFrame {
    protected FrmDasar(String judul) {
        super(judul, true, true, true, true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    /** Membuka form anak lain pada desktop yang sama. */
    protected void buka(JInternalFrame f) {
        if (getDesktopPane() == null) return;
        getDesktopPane().add(f);
        f.setVisible(true);
        try { f.setSelected(true); } catch (java.beans.PropertyVetoException ignored) { }
    }
}
