package sijahit.model;

import java.math.BigDecimal;

/** Satu item pakaian pada pesanan (tabel pesanan_detail). */
public class PesananDetail {
    private int idDetail;
    private int idPesanan;
    private Integer idAturan;
    private String kategori;
    private String jenisPakaian;
    private String jenisBahan;
    private String model;
    private int jumlah;
    private BigDecimal harga;

    public PesananDetail() { }

    public int getIdDetail() { return idDetail; }
    public void setIdDetail(int idDetail) { this.idDetail = idDetail; }
    public int getIdPesanan() { return idPesanan; }
    public void setIdPesanan(int idPesanan) { this.idPesanan = idPesanan; }
    public Integer getIdAturan() { return idAturan; }
    public void setIdAturan(Integer idAturan) { this.idAturan = idAturan; }
    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }
    public String getJenisPakaian() { return jenisPakaian; }
    public void setJenisPakaian(String jenisPakaian) { this.jenisPakaian = jenisPakaian; }
    public String getJenisBahan() { return jenisBahan; }
    public void setJenisBahan(String jenisBahan) { this.jenisBahan = jenisBahan; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }
    public BigDecimal getHarga() { return harga; }
    public void setHarga(BigDecimal harga) { this.harga = harga; }

    public BigDecimal getSubtotal() { return harga.multiply(BigDecimal.valueOf(jumlah)); }
}
