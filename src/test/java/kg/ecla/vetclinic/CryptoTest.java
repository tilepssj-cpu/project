package kg.ecla.vetclinic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Base64;
import kg.ecla.vetclinic.security.Crypto;
import kg.ecla.vetclinic.security.PasswordUtil;
import org.junit.jupiter.api.Test;

class CryptoTest {

    private final byte[] salt = PasswordUtil.newSalt();
    private final Crypto crypto = new Crypto("password1".toCharArray(), salt);

    @Test
    void decryptsWhatItEncrypted() {
        String text = "+996 555 123 456, аллергия на пенициллин";
        assertEquals(text, crypto.decrypt(crypto.encrypt(text)));
        assertEquals("", crypto.decrypt(crypto.encrypt("")));
    }

    @Test
    void sameTextLooksDifferentEachTime() {
        assertNotEquals(crypto.encrypt("Otitis"), crypto.encrypt("Otitis"));
    }

    @Test
    void samePasswordAndSaltOpenTheDataAgain() {
        String stored = crypto.encrypt("Otitis");
        assertEquals("Otitis", new Crypto("password1".toCharArray(), salt).decrypt(stored));
    }

    @Test
    void wrongPasswordCannotDecrypt() {
        String stored = crypto.encrypt("Otitis");
        Crypto other = new Crypto("password2".toCharArray(), salt);
        assertThrows(IllegalStateException.class, () -> other.decrypt(stored));
    }

    @Test
    void changedDataIsDetected() {
        byte[] bytes = Base64.getDecoder().decode(crypto.encrypt("Otitis"));
        bytes[bytes.length - 1] ^= 1;
        String changed = Base64.getEncoder().encodeToString(bytes);
        assertThrows(IllegalStateException.class, () -> crypto.decrypt(changed));
    }

    @Test
    void keyIsGoneAfterClose() {
        String stored = crypto.encrypt("Otitis");
        crypto.close();
        assertThrows(IllegalStateException.class, () -> crypto.decrypt(stored));
        assertThrows(IllegalStateException.class, () -> crypto.encrypt("Otitis"));
    }
}
