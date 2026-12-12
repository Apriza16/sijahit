package sijahit.util;

import java.math.BigDecimal;

/** Aturan validasi masukan. Setiap method mengembalikan pesan galat, atau null bila valid. */
public final class Validasi {
    private Validasi() { }

    public static String wajib(String nilai, String namaKolom) {
        if (nilai == null || nilai.trim().isEmpty()) return namaKolom + " wajib diisi.";
        return null;
    }

    public static String noHp(String nilai) {
        String w = wajib(nilai, "Nomor HP");
        if (w != null) return w;
        if (!nilai.trim().matches("\\+?[0-9]{9,15}"))
            return "Nomor HP harus berupa angka (9-15 digit), contoh 081234567890.";
        return null;
    }

    public static String username(String nilai) {
        String w = wajib(nilai, "Username");
        if (w != null) return w;
        if (!nilai.trim().matches("[A-Za-z0-9_]{4,30}"))
            return "Username 4-30 karakter: huruf, angka, atau garis bawah.";
        return null;
    }

    public static String sandi(char[] s) {
        if (s == null || s.length < 6) return "Kata sandi minimal 6 karakter.";
        return null;
    }

    /** Angka desimal opsional (boleh kosong); bila diisi harus lebih dari 0. */
    public static String ukuranOpsional(String nilai, String namaKolom) {
        if (nilai == null || nilai.trim().isEmpty()) return null;
        try {
            BigDecimal b = new BigDecimal(nilai.trim().replace(',', '.'));
            if (b.signum() <= 0) return namaKolom + " harus lebih dari 0.";
            if (b.compareTo(new BigDecimal("999.9")) > 0) return namaKolom + " terlalu besar (maksimal 999,9 cm).";
        } catch (NumberFormatException e) {
            return namaKolom + " harus berupa angka.";
        }
        return null;
    }

    public static String bilanganPositif(String nilai, String namaKolom) {
        String w = wajib(nilai, namaKolom);
        if (w != null) return w;
        try {
            if (Integer.parseInt(nilai.trim()) <= 0) return namaKolom + " harus lebih dari 0.";
        } catch (NumberFormatException e) {
            return namaKolom + " harus berupa bilangan bulat.";
        }
        return null;
    }

    public static String rupiah(String nilai, String namaKolom) {
        if (nilai == null || nilai.trim().isEmpty()) return null; // harga boleh kosong = 0
        try {
            if (new BigDecimal(nilai.trim()).signum() < 0) return namaKolom + " tidak boleh negatif.";
        } catch (NumberFormatException e) {
            return namaKolom + " harus berupa angka.";
        }
        return null;
    }

    public static BigDecimal keDesimal(String nilai) {
        if (nilai == null || nilai.trim().isEmpty()) return null;
        return new BigDecimal(nilai.trim().replace(',', '.'));
    }
}
