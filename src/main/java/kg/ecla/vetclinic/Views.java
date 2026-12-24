package kg.ecla.vetclinic;

import java.io.IOException;
import java.io.UncheckedIOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

/** Loads an FXML file and connects it to a ready controller object. */
public final class Views {

    private Views() {
    }

    public static Parent load(String fxml, Object controller) {
        FXMLLoader loader = new FXMLLoader(Views.class.getResource(fxml));
        loader.setController(controller);
        try {
            return loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load the screen " + fxml, e);
        }
    }

    public static String stylesheet() {
        return Views.class.getResource("app.css").toExternalForm();
    }
}
