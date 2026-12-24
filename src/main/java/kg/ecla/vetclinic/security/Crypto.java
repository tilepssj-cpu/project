package kg.ecla.vetclinic.security;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Encrypts single values with AES-GCM. The key is made from the password at
 * login, lives only in this object and is wiped by {@link #close()} at logout.
 */
public final class Crypto implements AutoCloseable {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;

    private final SecureRandom random = new SecureRandom();
    private final byte[] key;
    private boolean closed;

    public Crypto(char[] password, byte[] keySalt) {
        this.key = PasswordUtil.pbkdf2(password, keySalt);
    }

    /** Result: Base64 of the random IV followed by the encrypted text and its tag. */
    public String encrypt(String plain) {
        byte[] iv = new byte[IV_BYTES];
        random.nextBytes(iv);
        try {
            byte[] encrypted = cipher(Cipher.ENCRYPT_MODE, new GCMParameterSpec(TAG_BITS, iv))
                    .doFinal(plain.getBytes(StandardCharsets.UTF_8));
            return PasswordUtil.encode(ByteBuffer.allocate(IV_BYTES + encrypted.length)
                    .put(iv).put(encrypted).array());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Cannot encrypt the value", e);
        }
    }

    /** Fails if the key is wrong or if the stored text was changed by someone. */
    public String decrypt(String stored) {
        try {
            byte[] all = PasswordUtil.decode(stored);
            byte[] plain = cipher(Cipher.DECRYPT_MODE, new GCMParameterSpec(TAG_BITS, all, 0, IV_BYTES))
                    .doFinal(all, IV_BYTES, all.length - IV_BYTES);
            return new String(plain, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new IllegalStateException("Cannot decrypt the value: wrong key or damaged data", e);
        }
    }

    private Cipher cipher(int mode, GCMParameterSpec parameters) throws GeneralSecurityException {
        if (closed) {
            throw new IllegalStateException("The key was cleared at logout");
        }
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(mode, new SecretKeySpec(key, "AES"), parameters);
        return cipher;
    }

    @Override
    public void close() {
        Arrays.fill(key, (byte) 0);
        closed = true;
    }
}
