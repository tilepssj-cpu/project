package kg.ecla.vetclinic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import kg.ecla.vetclinic.db.Database;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DatabaseTest {

    @TempDir
    Path folder;

    @Test
    void createsFileAndTables() throws SQLException {
        Path file = folder.resolve("new").resolve("test.db");
        try (Database database = Database.open(file);
             PreparedStatement statement = database.connection().prepareStatement(
                     "SELECT count(*) FROM sqlite_master WHERE type = 'table'");
             ResultSet result = statement.executeQuery()) {
            assertTrue(Files.exists(file));
            assertEquals(4, result.getInt(1));
        }
    }

    @Test
    void defaultFileIsInHomeFolder() {
        assertTrue(Database.defaultFile().startsWith(System.getProperty("user.home")));
    }

    @Test
    void foreignKeysAreEnforced() throws SQLException {
        try (Database database = Database.open(folder.resolve("test.db"));
             PreparedStatement statement = database.connection().prepareStatement(
                     "INSERT INTO pets (owner_id, name, species, breed) VALUES (999, 'Рекс', 'Собака', '')")) {
            assertThrows(SQLException.class, statement::executeUpdate);
        }
    }

    @Test
    void lowerAnyWorksWithCyrillic() throws SQLException {
        try (Database database = Database.open(folder.resolve("test.db"));
             PreparedStatement statement = database.connection().prepareStatement("SELECT lower_any(?)")) {
            statement.setString(1, "МУРКА");
            try (ResultSet result = statement.executeQuery()) {
                assertEquals("мурка", result.getString(1));
            }
        }
    }
}
