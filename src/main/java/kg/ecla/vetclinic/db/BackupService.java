package kg.ecla.vetclinic.db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.sqlite.SQLiteConfig;

/** Saves the database to a file chosen by the user and loads it back. */
public final class BackupService {

    private static final int TABLES = 4;

    private final Database database;

    public BackupService(Database database) {
        this.database = database;
    }

    /** Writes a full copy. Encrypted columns are copied as they are, still encrypted. */
    public void backup(Path target) {
        if (isSameFile(target, database.file())) {
            throw new DataException("Choose another file: this one is the working database");
        }
        Path temporary = target.resolveSibling(target.getFileName() + ".tmp");
        try {
            Files.deleteIfExists(temporary);
            // VACUUM INTO accepts a parameter, unlike "backup to <path>", so no SQL is built from text.
            try (PreparedStatement statement = database.connection().prepareStatement("VACUUM INTO ?")) {
                statement.setString(1, temporary.toAbsolutePath().toString());
                statement.execute();
            }
            // An older backup is replaced only after the new one is complete.
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | SQLException e) {
            throw new DataException("Cannot save the backup to " + target, e);
        }
    }

    /** Replaces the current data. The file is checked first, so a wrong file changes nothing. */
    public void restore(Path source) {
        if (isSameFile(source, database.file())) {
            throw new DataException("Choose another file: this one is the working database");
        }
        checkBackup(source);
        Path file = database.file();
        Path incoming = file.resolveSibling("restore.tmp");
        try {
            // Copy first: if the USB stick fails here, the old database is still untouched.
            Files.copy(source, incoming, StandardCopyOption.REPLACE_EXISTING);
            database.close();
            Files.move(incoming, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new DataException("Cannot restore the backup from " + source, e);
        } finally {
            database.reopen();
        }
    }

    private static void checkBackup(Path source) {
        SQLiteConfig config = new SQLiteConfig();
        config.setReadOnly(true);
        try (Connection connection = config.createConnection("jdbc:sqlite:" + source.toAbsolutePath())) {
            boolean complete = "ok".equals(value(connection, "PRAGMA integrity_check"))
                    && String.valueOf(TABLES).equals(value(connection, """
                            SELECT count(*) FROM sqlite_master WHERE type = 'table'
                            AND name IN ('app_user', 'owners', 'pets', 'visits')"""))
                    && "1".equals(value(connection, "SELECT count(*) FROM app_user"));
            if (!complete) {
                throw new DataException("This file is not a Vet Clinic backup");
            }
        } catch (SQLException e) {
            throw new DataException("This file is not a Vet Clinic backup", e);
        }
    }

    private static String value(Connection connection, String sql) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet row = statement.executeQuery()) {
            return row.next() ? row.getString(1) : null;
        }
    }

    private static boolean isSameFile(Path first, Path second) {
        return first.toAbsolutePath().normalize().equals(second.toAbsolutePath().normalize());
    }
}
