package kg.ecla.vetclinic;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import kg.ecla.vetclinic.db.Database;

/** Opens the database and shows the main window. */
public final class App extends Application {

    private Database database;

    @Override
    public void start(Stage stage) {
        database = Database.open(Database.defaultFile());
        Label label = new Label("Database: " + database.file());
        stage.setTitle("Vet Clinic");
        stage.setScene(new Scene(new StackPane(label), 800, 500));
        stage.show();
    }

    @Override
    public void stop() {
        if (database != null) {
            database.close();
        }
    }
}
