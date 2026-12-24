package kg.ecla.vetclinic;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import kg.ecla.vetclinic.security.PasswordUtil;
import org.junit.jupiter.api.Test;

class PasswordUtilTest {

    @Test
    void acceptsOnlyTheRightPassword() {
        String stored = PasswordUtil.hash("correct horse".toCharArray());
        assertTrue(PasswordUtil.verify("correct horse".toCharArray(), stored));
        assertFalse(PasswordUtil.verify("Correct horse".toCharArray(), stored));
    }

    @Test
    void samePasswordGivesDifferentHashes() {
        String first = PasswordUtil.hash("password1".toCharArray());
        String second = PasswordUtil.hash("password1".toCharArray());
        assertNotEquals(first, second);
        assertFalse(first.contains("password1"));
    }
}
