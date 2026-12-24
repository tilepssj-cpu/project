package kg.ecla.vetclinic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import kg.ecla.vetclinic.db.Database;
import kg.ecla.vetclinic.db.UserDao;
import kg.ecla.vetclinic.security.AuthService;
import kg.ecla.vetclinic.security.LoginResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AuthServiceTest {

    @TempDir
    Path folder;

    private final TestClock clock = new TestClock();
    private Database database;
    private AuthService auth;

    @BeforeEach
    void openDatabase() {
        database = Database.open(folder.resolve("test.db"));
        auth = new AuthService(new UserDao(database), clock);
    }

    @AfterEach
    void closeDatabase() {
        database.close();
    }

    @Test
    void firstRunHasNoAccount() {
        assertFalse(auth.hasAccount());
        auth.register("admin", password("password1"));
        assertTrue(auth.hasAccount());
        assertThrows(IllegalStateException.class, () -> auth.register("other", password("password1")));
    }

    @Test
    void shortPasswordIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> auth.register("admin", password("1234567")));
        assertFalse(auth.hasAccount());
    }

    @Test
    void wrongNameAndWrongPasswordLookTheSame() {
        auth.register("admin", password("password1"));
        LoginResult wrongPassword = auth.login("admin", password("password2"));
        LoginResult wrongName = auth.login("root", password("password1"));
        assertEquals(wrongPassword, wrongName);
        assertInstanceOf(LoginResult.WrongCredentials.class, wrongName);
    }

    @Test
    void loginGivesAKeyThatOpensOldData() {
        String stored = auth.register("admin", password("password1")).encrypt("Otitis");
        LoginResult.Success success = assertInstanceOf(LoginResult.Success.class,
                auth.login("admin", password("password1")));
        assertEquals("Otitis", success.crypto().decrypt(stored));
    }

    @Test
    void fiveMistakesLockTheLoginForThirtySeconds() {
        auth.register("admin", password("password1"));
        fail(4);
        assertEquals(new LoginResult.Locked(30), auth.login("admin", password("wrong pass")));

        clock.advance(Duration.ofSeconds(29));
        assertEquals(new LoginResult.Locked(1), auth.login("admin", password("password1")));

        clock.advance(Duration.ofSeconds(1));
        assertInstanceOf(LoginResult.Success.class, auth.login("admin", password("password1")));
    }

    @Test
    void lockoutSurvivesARestart() {
        auth.register("admin", password("password1"));
        fail(5);
        database.reopen();
        assertInstanceOf(LoginResult.Locked.class, auth.login("admin", password("password1")));
    }

    @Test
    void successResetsTheCounter() {
        auth.register("admin", password("password1"));
        fail(4);
        auth.login("admin", password("password1"));
        assertInstanceOf(LoginResult.WrongCredentials.class, auth.login("admin", password("wrong pass")));
    }

    private void fail(int times) {
        for (int i = 0; i < times; i++) {
            auth.login("admin", password("wrong pass"));
        }
    }

    private static char[] password(String text) {
        return text.toCharArray();
    }

    /** A clock that moves only when the test says so. */
    private static final class TestClock extends Clock {
        private Instant now = Instant.parse("2026-12-24T10:00:00Z");

        void advance(Duration time) {
            now = now.plus(time);
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }
}
