package sijahit.model;

import java.math.BigDecimal;
import java.sql.Date;

/** Catatan ukuran badan (tabel ukuran_badan). namaPelanggan hanya untuk tampilan (hasil join). */
public class UkuranBadan {
    private int idUkuran;
    private int idPelanggan;
    private Date tglUkur;
    private BigDecimal panjangBaju;
    private BigDecimal lebarBahu;
    private BigDecimal lingkarLeher;
    private BigDecimal lingkarBadan;
    private BigDecimal panjangLengan;
    private String jenisLengan;
    private BigDecimal panjangCelana;
    private BigDecimal lingkarPinggang;
    private BigDecimal lingkarPanggul;
    private BigDecimal panjangPesak;
    private BigDecimal lingkarPaha;
    private BigDecimal lingkarLutut;
    private BigDecimal lingkarBawah;
    private String catatan;
    private String namaPelanggan;

    public UkuranBadan() { }

    public int getIdUkuran() { return idUkuran; }
    public void setIdUkuran(int idUkuran) { this.idUkuran = idUkuran; }
    public int getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(int idPelanggan) { this.idPelanggan = idPelanggan; }
    public Date getTglUkur() { return tglUkur; }
    public void setTglUkur(Date tglUkur) { this.tglUkur = tglUkur; }
    public BigDecimal getPanjangBaju() { return panjangBaju; }
    public void setPanjangBaju(BigDecimal panjangBaju) { this.panjangBaju = panjangBaju; }
    public BigDecimal getLebarBahu() { return lebarBahu; }
    public void setLebarBahu(BigDecimal lebarBahu) { this.lebarBahu = lebarBahu; }
    public BigDecimal getLingkarLeher() { return lingkarLeher; }
    public void setLingkarLeher(BigDecimal lingkarLeher) { this.lingkarLeher = lingkarLeher; }
    public BigDecimal getLingkarBadan() { return lingkarBadan; }
    public void setLingkarBadan(BigDecimal lingkarBadan) { this.lingkarBadan = lingkarBadan; }
    public BigDecimal getPanjangLengan() { return panjangLengan; }
    public void setPanjangLengan(BigDecimal panjangLengan) { this.panjangLengan = panjangLengan; }
    public String getJenisLengan() { return jenisLengan; }
    public void setJenisLengan(String jenisLengan) { this.jenisLengan = jenisLengan; }
    public BigDecimal getPanjangCelana() { return panjangCelana; }
    public void setPanjangCelana(BigDecimal panjangCelana) { this.panjangCelana = panjangCelana; }
    public BigDecimal getLingkarPinggang() { return lingkarPinggang; }
    public void setLingkarPinggang(BigDecimal lingkarPinggang) { this.lingkarPinggang = lingkarPinggang; }
    public BigDecimal getLingkarPanggul() { return lingkarPanggul; }
    public void setLingkarPanggul(BigDecimal lingkarPanggul) { this.lingkarPanggul = lingkarPanggul; }
    public BigDecimal getPanjangPesak() { return panjangPesak; }
    public void setPanjangPesak(BigDecimal panjangPesak) { this.panjangPesak = panjangPesak; }
    public BigDecimal getLingkarPaha() { return lingkarPaha; }
    public void setLingkarPaha(BigDecimal lingkarPaha) { this.lingkarPaha = lingkarPaha; }
    public BigDecimal getLingkarLutut() { return lingkarLutut; }
    public void setLingkarLutut(BigDecimal lingkarLutut) { this.lingkarLutut = lingkarLutut; }
    public BigDecimal getLingkarBawah() { return lingkarBawah; }
    public void setLingkarBawah(BigDecimal lingkarBawah) { this.lingkarBawah = lingkarBawah; }
    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }

    @Override
    public String toString() { return tglUkur + (panjangBaju != null ? " - atasan" : "") + (panjangCelana != null ? " - bawahan" : ""); }
}
