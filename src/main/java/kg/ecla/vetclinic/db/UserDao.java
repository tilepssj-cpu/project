package kg.ecla.vetclinic.db;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import kg.ecla.vetclinic.model.User;

/** SQL for the app_user table. */
public final class UserDao {

    private final Database database;

    public UserDao(Database database) {
        this.database = database;
    }

    public Optional<User> find() {
        String sql = """
                SELECT username, password_hash, key_salt, failed_attempts, locked_until
                FROM app_user WHERE id = 1""";
        try (PreparedStatement statement = database.connection().prepareStatement(sql);
             ResultSet row = statement.executeQuery()) {
            if (!row.next()) {
                return Optional.empty();
            }
            return Optional.of(new User(row.getString("username"), row.getString("password_hash"),
                    row.getString("key_salt"), row.getInt("failed_attempts"), row.getLong("locked_until")));
        } catch (SQLException e) {
            throw new DataException("Cannot read the account", e);
        }
    }

    public void insert(String username, String passwordHash, String keySalt) {
        String sql = """
                INSERT INTO app_user (id, username, password_hash, key_salt, created_at)
                VALUES (1, ?, ?, ?, datetime('now'))""";
        try (PreparedStatement statement = database.connection().prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, passwordHash);
            statement.setString(3, keySalt);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Cannot create the account", e);
        }
    }

    /** Saved in the database, so restarting the app does not remove the lockout. */
    public void saveAttempts(int failedAttempts, long lockedUntil) {
        String sql = "UPDATE app_user SET failed_attempts = ?, locked_until = ? WHERE id = 1";
        try (PreparedStatement statement = database.connection().prepareStatement(sql)) {
            statement.setInt(1, failedAttempts);
            statement.setLong(2, lockedUntil);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Cannot save the login attempt", e);
        }
    }
}
