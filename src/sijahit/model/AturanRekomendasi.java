package sijahit.model;

/** Aturan rekomendasi model pakaian (tabel aturan_rekomendasi). */
public class AturanRekomendasi {
    private int idAturan;
    private String bahanKain;
    private String jenisAcara;
    private String jenisPengguna;
    private String namaModel;
    private String deskripsiModel;
    private String padananBawahan;

    public AturanRekomendasi() { }

    public int getIdAturan() { return idAturan; }
    public void setIdAturan(int idAturan) { this.idAturan = idAturan; }
    public String getBahanKain() { return bahanKain; }
    public void setBahanKain(String bahanKain) { this.bahanKain = bahanKain; }
    public String getJenisAcara() { return jenisAcara; }
    public void setJenisAcara(String jenisAcara) { this.jenisAcara = jenisAcara; }
    public String getJenisPengguna() { return jenisPengguna; }
    public void setJenisPengguna(String jenisPengguna) { this.jenisPengguna = jenisPengguna; }
    public String getNamaModel() { return namaModel; }
    public void setNamaModel(String namaModel) { this.namaModel = namaModel; }
    public String getDeskripsiModel() { return deskripsiModel; }
    public void setDeskripsiModel(String deskripsiModel) { this.deskripsiModel = deskripsiModel; }
    public String getPadananBawahan() { return padananBawahan; }
    public void setPadananBawahan(String padananBawahan) { this.padananBawahan = padananBawahan; }

    @Override
    public String toString() { return namaModel; }
}
