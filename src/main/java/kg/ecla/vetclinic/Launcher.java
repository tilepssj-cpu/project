package kg.ecla.vetclinic;

import javafx.application.Application;

/**
 * Entry point of the installed app. Java refuses to start a class that extends
 * Application when JavaFX is on the classpath, so this plain class starts it.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
