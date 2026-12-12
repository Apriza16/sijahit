package sijahit.util;

import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hash kata sandi dengan PBKDF2-HMAC-SHA256 + salt acak (bawaan JDK).
 * Format tersimpan di kolom password_hash: iterasi:salt:hash (Base64).
 */
public final class PasswordUtil {
    private static final int ITERASI = 65536;
    private static final int PANJANG_KUNCI = 256;   // bit
    private static final int PANJANG_SALT = 16;     // byte

    private PasswordUtil() { }

    public static String hash(char[] sandi) {
        byte[] salt = new byte[PANJANG_SALT];
        new SecureRandom().nextBytes(salt);
        byte[] h = pbkdf2(sandi, salt, ITERASI);
        return ITERASI + ":" + Base64.getEncoder().encodeToString(salt)
                + ":" + Base64.getEncoder().encodeToString(h);
    }

    public static boolean verifikasi(char[] sandi, String tersimpan) {
        if (tersimpan == null) return false;
        String[] p = tersimpan.split(":");
        if (p.length != 3) return false;
        try {
            int iter = Integer.parseInt(p[0]);
            byte[] salt = Base64.getDecoder().decode(p[1]);
            byte[] seharusnya = Base64.getDecoder().decode(p[2]);
            byte[] hitung = pbkdf2(sandi, salt, iter);
            return samaWaktuTetap(seharusnya, hitung);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] sandi, byte[] salt, int iter) {
        try {
            PBEKeySpec spec = new PBEKeySpec(sandi, salt, iter, PANJANG_KUNCI);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Algoritma hash tidak tersedia", e);
        }
    }

    /** Perbandingan waktu-tetap agar tidak bocor lewat selisih waktu. */
    private static boolean samaWaktuTetap(byte[] a, byte[] b) {
        if (a.length != b.length) return false;
        int beda = 0;
        for (int i = 0; i < a.length; i++) beda |= a[i] ^ b[i];
        return beda == 0;
    }
}
