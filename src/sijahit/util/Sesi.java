package sijahit.util;

import sijahit.model.Pengguna;

/** Menyimpan pengguna yang sedang login selama aplikasi berjalan. */
public final class Sesi {
    private static Pengguna pengguna;
    private static int idPelanggan = 0; // 0 = tidak ada (mis. Admin)

    private Sesi() { }

    public static void mulai(Pengguna p, int idPelangganTerkait) { pengguna = p; idPelanggan = idPelangganTerkait; }
    public static void akhiri() { pengguna = null; idPelanggan = 0; }
    public static Pengguna pengguna() { return pengguna; }
    public static int idPelanggan() { return idPelanggan; }
    public static boolean isAdmin() { return pengguna != null && pengguna.getPeran() == Pengguna.Peran.ADMIN; }
}
