package kg.ecla.vetclinic.controller;

import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import kg.ecla.vetclinic.model.Validator;
import kg.ecla.vetclinic.security.AuthService;
import kg.ecla.vetclinic.security.Crypto;
import kg.ecla.vetclinic.security.PasswordUtil;

/** First run: creates the only account. */
public final class SetupController {

    private final AuthService auth;
    private final BiConsumer<String, Crypto> onReady;

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmationField;
    @FXML private Label errorLabel;
    @FXML private Button createButton;

    public SetupController(AuthService auth, BiConsumer<String, Crypto> onReady) {
        this.auth = auth;
        this.onReady = onReady;
    }

    @FXML
    private void create() {
        List<String> errors = Validator.account(usernameField.getText(), passwordField.getText(),
                confirmationField.getText(), PasswordUtil.MIN_LENGTH);
        Dialogs.showErrors(errorLabel, errors);
        if (!errors.isEmpty()) {
            return;
        }
        String username = usernameField.getText().strip();
        char[] password = passwordField.getText().toCharArray();
        createButton.setDisable(true);
        Background.run(() -> {
            try {
                return auth.register(username, password);
            } finally {
                Arrays.fill(password, ' ');
            }
        }, crypto -> {
            passwordField.clear();
            confirmationField.clear();
            onReady.accept(username, crypto);
        }, () -> createButton.setDisable(false));
    }
}
