package kg.ecla.vetclinic.controller;

import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.util.Duration;
import kg.ecla.vetclinic.security.AuthService;
import kg.ecla.vetclinic.security.Crypto;
import kg.ecla.vetclinic.security.LoginResult;

/** The login screen. Nothing else can be opened before a successful login. */
public final class LoginController {

    private final AuthService auth;
    private final String message;
    private final BiConsumer<String, Crypto> onReady;

    @FXML private Label messageLabel;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;

    public LoginController(AuthService auth, String message, BiConsumer<String, Crypto> onReady) {
        this.auth = auth;
        this.message = message;
        this.onReady = onReady;
    }

    @FXML
    private void initialize() {
        messageLabel.setText(message);
        messageLabel.setManaged(!message.isEmpty());
    }

    @FXML
    private void login() {
        String username = usernameField.getText().strip();
        char[] password = passwordField.getText().toCharArray();
        passwordField.clear();
        loginButton.setDisable(true);
        Background.run(() -> {
            try {
                return auth.login(username, password);
            } finally {
                Arrays.fill(password, ' ');
            }
        }, result -> showResult(username, result), () -> loginButton.setDisable(false));
    }

    private void showResult(String username, LoginResult result) {
        switch (result) {
            case LoginResult.Success(Crypto crypto) -> onReady.accept(username, crypto);
            case LoginResult.WrongCredentials() -> {
                Dialogs.showErrors(errorLabel, List.of("Invalid username or password"));
                loginButton.setDisable(false);
                passwordField.requestFocus();
            }
            case LoginResult.Locked(long seconds) -> countDown((int) seconds);
        }
    }

    /** Only shows the remaining time. The real check is in AuthService. */
    private void countDown(int seconds) {
        showSecondsLeft(seconds);
        int[] left = {seconds};
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> showSecondsLeft(--left[0])));
        timeline.setCycleCount(seconds);
        timeline.setOnFinished(event -> {
            Dialogs.showErrors(errorLabel, List.of());
            loginButton.setDisable(false);
        });
        timeline.play();
    }

    private void showSecondsLeft(int seconds) {
        Dialogs.showErrors(errorLabel, List.of("Too many attempts. Try again in " + seconds + " s"));
    }
}
