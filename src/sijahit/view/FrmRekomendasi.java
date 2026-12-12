package sijahit.view;

import java.awt.BorderLayout;

/** Form rekomendasi model pakaian (menu Transaksi > Rekomendasi Model). */
public class FrmRekomendasi extends FrmDasar {
    public FrmRekomendasi() {
        super("Rekomendasi Model Pakaian");
        setSize(560, 470);
        setLayout(new BorderLayout());
        add(new PanelRekomendasi(null), BorderLayout.CENTER);
    }
}
