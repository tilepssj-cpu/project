package kg.ecla.vetclinic.security;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Hashes passwords with PBKDF2. The password itself is never stored. */
public final class PasswordUtil {

    public static final int MIN_LENGTH = 8;

    /** A high number makes every guess slow for an attacker who stole the file. */
    private static final int ITERATIONS = 600_000;
    private static final int KEY_BITS = 256;
    private static final int SALT_BYTES = 16;

    private PasswordUtil() {
    }

    /** Returns "salt:hash" in Base64, ready to be stored in the user table. */
    public static String hash(char[] password) {
        byte[] salt = newSalt();
        return encode(salt) + ":" + encode(pbkdf2(password, salt));
    }

    public static boolean verify(char[] password, String stored) {
        String[] parts = stored.split(":");
        byte[] salt = decode(parts[0]);
        byte[] expected = decode(parts[1]);
        // isEqual takes the same time for any mismatch, so timing gives no hints.
        return MessageDigest.isEqual(expected, pbkdf2(password, salt));
    }

    public static byte[] newSalt() {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    static byte[] pbkdf2(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 is not available", e);
        } finally {
            spec.clearPassword();
        }
    }

    public static String encode(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }

    public static byte[] decode(String text) {
        return Base64.getDecoder().decode(text);
    }
}
