package kg.ecla.vetclinic.db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import org.sqlite.Function;
import org.sqlite.SQLiteConfig;

/** Opens the SQLite file, creates the tables and keeps one connection for the whole app. */
public final class Database implements AutoCloseable {

    private static final List<String> SCHEMA = List.of(
            """
            CREATE TABLE IF NOT EXISTS app_user (
                id              INTEGER PRIMARY KEY CHECK (id = 1),
                username        TEXT    NOT NULL,
                password_hash   TEXT    NOT NULL,
                key_salt        TEXT    NOT NULL,
                failed_attempts INTEGER NOT NULL DEFAULT 0,
                locked_until    INTEGER NOT NULL DEFAULT 0,
                created_at      TEXT    NOT NULL
            )""",
            """
            CREATE TABLE IF NOT EXISTS owners (
                id         INTEGER PRIMARY KEY,
                full_name  TEXT NOT NULL,
                phone      TEXT NOT NULL,
                address    TEXT NOT NULL,
                created_at TEXT NOT NULL
            )""",
            """
            CREATE TABLE IF NOT EXISTS pets (
                id         INTEGER PRIMARY KEY,
                owner_id   INTEGER NOT NULL REFERENCES owners(id) ON DELETE CASCADE,
                name       TEXT NOT NULL,
                species    TEXT NOT NULL,
                breed      TEXT NOT NULL,
                birth_date TEXT
            )""",
            """
            CREATE TABLE IF NOT EXISTS visits (
                id         INTEGER PRIMARY KEY,
                pet_id     INTEGER NOT NULL REFERENCES pets(id) ON DELETE CASCADE,
                visit_date TEXT    NOT NULL,
                reason     TEXT    NOT NULL,
                diagnosis  TEXT    NOT NULL,
                treatment  TEXT    NOT NULL,
                cost       INTEGER NOT NULL CHECK (cost >= 0),
                status     TEXT    NOT NULL CHECK (status IN ('PLANNED', 'DONE', 'CANCELLED'))
            )""",
            "CREATE INDEX IF NOT EXISTS idx_pets_owner ON pets(owner_id)",
            "CREATE INDEX IF NOT EXISTS idx_visits_pet ON visits(pet_id)",
            "CREATE INDEX IF NOT EXISTS idx_visits_date ON visits(visit_date)");

    private final Path file;
    private Connection connection;

    private Database(Path file) {
        this.file = file;
    }

    /** The program folder is read-only after installation, so the data lives in the home folder. */
    public static Path defaultFile() {
        return Path.of(System.getProperty("user.home"), ".vetclinic", "vetclinic.db");
    }

    public static Database open(Path file) {
        Database database = new Database(file);
        database.reopen();
        return database;
    }

    /** Opens the connection again, for example after a backup was restored. */
    public void reopen() {
        close();
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            connection = connect(file);
            for (String sql : SCHEMA) {
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.execute();
                }
            }
        } catch (IOException | SQLException e) {
            close();
            throw new DataException("Cannot open the database: " + file, e);
        }
    }

    private static Connection connect(Path file) throws SQLException {
        SQLiteConfig config = new SQLiteConfig();
        // Same as PRAGMA foreign_keys = ON. SQLite ignores foreign keys without it.
        config.enforceForeignKeys(true);
        Connection connection = config.createConnection("jdbc:sqlite:" + file.toAbsolutePath());
        // The built-in lower() of SQLite only knows Latin letters, so Cyrillic names need our own.
        Function.create(connection, "lower_any", new Function() {
            @Override
            protected void xFunc() throws SQLException {
                String text = value_text(0);
                result(text == null ? null : text.toLowerCase(Locale.ROOT));
            }
        });
        return connection;
    }

    public Connection connection() {
        if (connection == null) {
            throw new DataException("The database is closed");
        }
        return connection;
    }

    public Path file() {
        return file;
    }

    @Override
    public void close() {
        if (connection == null) {
            return;
        }
        try {
            connection.close();
        } catch (SQLException e) {
            throw new DataException("Cannot close the database", e);
        } finally {
            connection = null;
        }
    }
}
