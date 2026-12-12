package sijahit.model;

import java.sql.Timestamp;

/** Satu baris riwayat perubahan status (tabel riwayat_status). */
public class RiwayatStatus {
    private int idRiwayat;
    private int idPesanan;
    private int idPengguna;
    private String statusLama;
    private String statusBaru;
    private Timestamp waktu;
    private String catatan;
    private String namaPetugas;

    public RiwayatStatus() { }

    public int getIdRiwayat() { return idRiwayat; }
    public void setIdRiwayat(int idRiwayat) { this.idRiwayat = idRiwayat; }
    public int getIdPesanan() { return idPesanan; }
    public void setIdPesanan(int idPesanan) { this.idPesanan = idPesanan; }
    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }
    public String getStatusLama() { return statusLama; }
    public void setStatusLama(String statusLama) { this.statusLama = statusLama; }
    public String getStatusBaru() { return statusBaru; }
    public void setStatusBaru(String statusBaru) { this.statusBaru = statusBaru; }
    public Timestamp getWaktu() { return waktu; }
    public void setWaktu(Timestamp waktu) { this.waktu = waktu; }
    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }
    public String getNamaPetugas() { return namaPetugas; }
    public void setNamaPetugas(String namaPetugas) { this.namaPetugas = namaPetugas; }
}
