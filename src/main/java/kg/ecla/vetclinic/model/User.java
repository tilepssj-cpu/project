package kg.ecla.vetclinic.model;

/** The single account of the app. lockedUntil is a time in milliseconds, 0 means not locked. */
public record User(String username, String passwordHash, String keySalt,
                   int failedAttempts, long lockedUntil) {
}
