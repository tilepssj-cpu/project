package kg.ecla.vetclinic.controller;

import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.StackPane;
import kg.ecla.vetclinic.Session;
import kg.ecla.vetclinic.Views;
import kg.ecla.vetclinic.db.BackupService;

/** The main window: menu on the left, the chosen page on the right. */
public final class MainController {

    private final Session session;
    private final BackupService backups;
    private final Consumer<String> onLogout;
    private Page page;

    @FXML private ToggleGroup menu;
    @FXML private ToggleButton dashboardButton;
    @FXML private Label usernameLabel;
    @FXML private StackPane content;

    public MainController(Session session, BackupService backups, Consumer<String> onLogout) {
        this.session = session;
        this.backups = backups;
        this.onLogout = onLogout;
    }

    @FXML
    private void initialize() {
        usernameLabel.setText(session.username());
        // A second click on the open page must not switch its button off.
        menu.selectedToggleProperty().addListener((property, before, now) -> {
            if (now == null) {
                before.setSelected(true);
            }
        });
        dashboardButton.setSelected(true);
        showDashboard();
    }

    @FXML
    private void showDashboard() {
        open("dashboard.fxml", new DashboardController(session));
    }

    @FXML
    private void showOwners() {
        open("owners.fxml", new OwnersController(session));
    }

    @FXML
    private void showPets() {
        open("pets.fxml", new PetsController(session));
    }

    @FXML
    private void showVisits() {
        open("visits.fxml", new VisitsController(session));
    }

    @FXML
    private void showReport() {
        open("report.fxml", new ReportController(session));
    }

    @FXML
    private void showBackup() {
        open("backup.fxml", new BackupController(backups, onLogout));
    }

    @FXML
    private void logout() {
        onLogout.accept("");
    }

    /** Every page is created again when opened, so it always shows fresh data. */
    private void open(String fxml, Page newPage) {
        clear();
        content.getChildren().setAll(Views.load(fxml, newPage));
        page = newPage;
    }

    /** Called at logout to remove decrypted data from the screen. */
    public void clear() {
        if (page != null) {
            page.clear();
        }
        content.getChildren().clear();
        page = null;
    }
}
