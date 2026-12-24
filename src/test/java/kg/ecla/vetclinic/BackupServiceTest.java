package kg.ecla.vetclinic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import kg.ecla.vetclinic.db.BackupService;
import kg.ecla.vetclinic.db.DataException;
import kg.ecla.vetclinic.db.Database;
import kg.ecla.vetclinic.db.UserDao;
import kg.ecla.vetclinic.security.AuthService;
import kg.ecla.vetclinic.security.Crypto;
import kg.ecla.vetclinic.security.LoginResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BackupServiceTest {

    @TempDir
    Path folder;

    private Database database;
    private AuthService auth;
    private BackupService backups;
    private TestData data;

    @BeforeEach
    void openDatabase() {
        database = Database.open(folder.resolve("test.db"));
        auth = new AuthService(new UserDao(database), Clock.systemUTC());
        Crypto crypto = auth.register("admin", "password1".toCharArray());
        backups = new BackupService(database);
        data = new TestData(database, crypto);
        data.fill();
    }

    @AfterEach
    void closeDatabase() {
        database.close();
    }

    @Test
    void deletedDataComesBackAfterRestore() {
        Path file = folder.resolve("it's a копия.vetbackup");
        backups.backup(file);
        data.owners.findAll().forEach(owner -> data.owners.delete(owner.id()));
        assertEquals(0, data.owners.findAll().size());

        backups.restore(file);

        LoginResult.Success login = assertInstanceOf(LoginResult.Success.class,
                auth.login("admin", "password1".toCharArray()));
        TestData restored = new TestData(database, login.crypto());
        assertEquals("+996 700 987 654", restored.owners.search("john").getFirst().phone());
        assertEquals(4, restored.visits.search("", null, null, null).size());
    }

    @Test
    void backupReplacesAnOlderFileAndStaysEncrypted() throws Exception {
        Path file = folder.resolve("copy.vetbackup");
        Files.writeString(file, "old");
        backups.backup(file);
        assertFalse(Files.readString(file, StandardCharsets.ISO_8859_1).contains("Otitis"));
    }

    @Test
    void wrongFileIsRejectedAndDataStays() throws Exception {
        Path text = Files.writeString(folder.resolve("notes.txt"), "This is not a database. ".repeat(100));
        Path empty = Files.createFile(folder.resolve("empty.db"));
        assertThrows(DataException.class, () -> backups.restore(text));
        assertThrows(DataException.class, () -> backups.restore(empty));
        assertThrows(DataException.class, () -> backups.restore(folder.resolve("missing.db")));
        assertEquals(2, data.owners.findAll().size());
    }

    @Test
    void workingDatabaseCannotBeItsOwnBackup() {
        assertThrows(DataException.class, () -> backups.backup(database.file()));
        assertThrows(DataException.class, () -> backups.restore(database.file()));
        assertEquals(2, data.owners.findAll().size());
    }
}
