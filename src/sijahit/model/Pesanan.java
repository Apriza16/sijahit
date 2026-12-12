package sijahit.model;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** Pesanan jahit (tabel pesanan) beserta daftar itemnya (master-detail). */
public class Pesanan {
    private int idPesanan;
    private String kodePesanan;
    private int idPelanggan;
    private Integer idUkuran;
    private Timestamp tglPesan;
    private Date tglTarget;
    private String status;
    private String catatan;
    private String namaPelanggan;
    private List<PesananDetail> detail = new ArrayList<>();

    public Pesanan() { }

    public int getIdPesanan() { return idPesanan; }
    public void setIdPesanan(int idPesanan) { this.idPesanan = idPesanan; }
    public String getKodePesanan() { return kodePesanan; }
    public void setKodePesanan(String kodePesanan) { this.kodePesanan = kodePesanan; }
    public int getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(int idPelanggan) { this.idPelanggan = idPelanggan; }
    public Integer getIdUkuran() { return idUkuran; }
    public void setIdUkuran(Integer idUkuran) { this.idUkuran = idUkuran; }
    public Timestamp getTglPesan() { return tglPesan; }
    public void setTglPesan(Timestamp tglPesan) { this.tglPesan = tglPesan; }
    public Date getTglTarget() { return tglTarget; }
    public void setTglTarget(Date tglTarget) { this.tglTarget = tglTarget; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }
    public List<PesananDetail> getDetail() { return detail; }
    public void setDetail(List<PesananDetail> detail) { this.detail = detail; }

    public BigDecimal getTotal() {
        BigDecimal t = BigDecimal.ZERO;
        if (detail != null) for (PesananDetail d : detail) t = t.add(d.getSubtotal());
        return t;
    }
}
