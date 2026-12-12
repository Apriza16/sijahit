package sijahit;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import sijahit.view.FrmLogin;

/** Titik masuk aplikasi SIJAHIT. */
public class Main {
    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels())
                if ("Nimbus".equals(info.getName())) { UIManager.setLookAndFeel(info.getClassName()); break; }
        } catch (Exception ignored) { /* pakai tampilan bawaan */ }
        SwingUtilities.invokeLater(() -> new FrmLogin().setVisible(true));
    }
}
