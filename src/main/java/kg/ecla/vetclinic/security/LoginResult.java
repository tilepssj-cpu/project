package kg.ecla.vetclinic.security;

/** What happened after a login attempt. */
public sealed interface LoginResult {

    /** The password was right. The Crypto object holds the key for this session. */
    record Success(Crypto crypto) implements LoginResult {
    }

    record WrongCredentials() implements LoginResult {
    }

    record Locked(long secondsLeft) implements LoginResult {
    }
}
