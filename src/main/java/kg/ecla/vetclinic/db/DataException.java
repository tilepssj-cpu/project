package kg.ecla.vetclinic.db;

/** A database error. Unchecked, so that callers do not need throws on every method. */
public class DataException extends RuntimeException {

    public DataException(String message) {
        super(message);
    }

    public DataException(String message, Throwable cause) {
        super(message, cause);
    }
}
