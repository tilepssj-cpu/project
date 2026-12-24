package kg.ecla.vetclinic.security;

import java.time.Clock;
import kg.ecla.vetclinic.db.UserDao;
import kg.ecla.vetclinic.model.User;

/** Rules for the account: first registration, login and the lockout. */
public final class AuthService {

    public static final int MAX_ATTEMPTS = 5;
    public static final int LOCK_SECONDS = 30;

    private final UserDao userDao;
    private final Clock clock;

    /** The clock is a parameter so that tests can move time forward. */
    public AuthService(UserDao userDao, Clock clock) {
        this.userDao = userDao;
        this.clock = clock;
    }

    public boolean hasAccount() {
        return userDao.find().isPresent();
    }

    public Crypto register(String username, char[] password) {
        if (hasAccount()) {
            throw new IllegalStateException("An account already exists");
        }
        if (password.length < PasswordUtil.MIN_LENGTH) {
            throw new IllegalArgumentException("The password is too short");
        }
        // Two different salts: the stored password hash must not reveal the AES key.
        byte[] keySalt = PasswordUtil.newSalt();
        userDao.insert(username, PasswordUtil.hash(password), PasswordUtil.encode(keySalt));
        return new Crypto(password, keySalt);
    }

    public LoginResult login(String username, char[] password) {
        User user = userDao.find().orElseThrow(() -> new IllegalStateException("No account yet"));
        long millisLeft = user.lockedUntil() - clock.millis();
        if (millisLeft > 0) {
            return new LoginResult.Locked(Math.ceilDiv(millisLeft, 1000));
        }
        // The password is checked even if the name is wrong, so both cases take the same time.
        boolean passwordMatches = PasswordUtil.verify(password, user.passwordHash());
        if (!passwordMatches || !user.username().equals(username)) {
            return registerFailure(user.failedAttempts() + 1);
        }
        userDao.saveAttempts(0, 0);
        return new LoginResult.Success(new Crypto(password, PasswordUtil.decode(user.keySalt())));
    }

    private LoginResult registerFailure(int attempts) {
        if (attempts < MAX_ATTEMPTS) {
            userDao.saveAttempts(attempts, 0);
            return new LoginResult.WrongCredentials();
        }
        userDao.saveAttempts(0, clock.millis() + LOCK_SECONDS * 1000L);
        return new LoginResult.Locked(LOCK_SECONDS);
    }
}
