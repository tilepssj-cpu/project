package kg.ecla.vetclinic.controller;

import java.io.File;
import java.time.LocalDate;
import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;
import kg.ecla.vetclinic.db.BackupService;
import kg.ecla.vetclinic.db.DataException;

/** Saves the database to a file and loads it back. */
public final class BackupController implements Page {

    private final BackupService backups;
    private final Consumer<String> onRestored;

    @FXML private Button backupButton;

    public BackupController(BackupService backups, Consumer<String> onRestored) {
        this.backups = backups;
        this.onRestored = onRestored;
    }

    @FXML
    private void backup() {
        FileChooser chooser = chooser("Save backup");
        chooser.setInitialFileName("vet-clinic-" + LocalDate.now() + ".vetbackup");
        File file = chooser.showSaveDialog(backupButton.getScene().getWindow());
        if (file == null) {
            return;
        }
        try {
            backups.backup(file.toPath());
            Dialogs.info("Backup saved", file.getAbsolutePath());
        } catch (DataException e) {
            Dialogs.error(e);
        }
    }

    @FXML
    private void restore() {
        File file = chooser("Choose a backup").showOpenDialog(backupButton.getScene().getWindow());
        if (file == null || !Dialogs.confirm("Replace all current data?",
                "Everything in the app will be replaced with the data from " + file.getName()
                        + ". After that you will need to log in again.", "Restore")) {
            return;
        }
        try {
            backups.restore(file.toPath());
        } catch (DataException e) {
            Dialogs.error(e);
            return;
        }
        onRestored.accept("Backup restored. Log in with the password from that backup.");
    }

    private static FileChooser chooser(String title) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(new ExtensionFilter("Vet Clinic backup", "*.vetbackup"));
        return chooser;
    }

    @Override
    public void clear() {
        // This page shows no data.
    }
}
