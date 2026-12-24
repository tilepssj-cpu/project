package kg.ecla.vetclinic;

import java.time.Clock;
import java.util.Locale;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import kg.ecla.vetclinic.controller.Dialogs;
import kg.ecla.vetclinic.controller.LoginController;
import kg.ecla.vetclinic.controller.MainController;
import kg.ecla.vetclinic.controller.SetupController;
import kg.ecla.vetclinic.db.BackupService;
import kg.ecla.vetclinic.db.DataException;
import kg.ecla.vetclinic.db.Database;
import kg.ecla.vetclinic.db.UserDao;
import kg.ecla.vetclinic.security.AuthService;
import kg.ecla.vetclinic.security.Crypto;

/** Starts the app and switches between the setup, login and main screens. */
public final class App extends Application {

    private Database database;
    private AuthService auth;
    private Session session;
    private MainController main;
    private Scene scene;

    @Override
    public void start(Stage stage) {
        // Calendars and standard buttons follow this locale, the rest of the app is in English too.
        Locale.setDefault(Locale.UK);
        Thread.currentThread().setUncaughtExceptionHandler((thread, error) -> Dialogs.error(error));

        scene = new Scene(new StackPane(), 1180, 760);
        scene.getStylesheets().add(Views.stylesheet());
        stage.setTitle("Vet Clinic");
        stage.getIcons().add(new Image(App.class.getResourceAsStream("icon.png")));
        stage.setMinWidth(980);
        stage.setMinHeight(640);
        stage.setScene(scene);
        try {
            database = Database.open(Database.defaultFile());
        } catch (DataException e) {
            Dialogs.error(e);
            return;
        }
        auth = new AuthService(new UserDao(database), Clock.systemUTC());
        showStart("");
        stage.show();
    }

    /** The first run asks for a new account, every other run asks for the password. */
    private void showStart(String message) {
        if (auth.hasAccount()) {
            show(Views.load("login.fxml", new LoginController(auth, message, this::openSession)));
        } else {
            show(Views.load("setup.fxml", new SetupController(auth, this::openSession)));
        }
    }

    private void openSession(String username, Crypto crypto) {
        session = new Session(username, database, crypto);
        main = new MainController(session, new BackupService(database), this::logout);
        show(Views.load("main.fxml", main));
    }

    /** Clears the tables on the screen, wipes the key and goes back to the login screen. */
    private void logout(String message) {
        closeSession();
        showStart(message);
    }

    private void closeSession() {
        if (session != null) {
            main.clear();
            session.close();
            main = null;
            session = null;
        }
    }

    private void show(Parent root) {
        scene.setRoot(root);
    }

    @Override
    public void stop() {
        closeSession();
        if (database != null) {
            database.close();
        }
    }
}
