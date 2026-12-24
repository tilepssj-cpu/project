package kg.ecla.vetclinic.controller;

import java.util.Optional;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Window;
import kg.ecla.vetclinic.Views;
import kg.ecla.vetclinic.model.Owner;
import kg.ecla.vetclinic.model.Validator;

/** The form for a new or existing owner. */
final class OwnerFormController {

    private final Owner owner;

    @FXML private TextField nameField;
    @FXML private TextField phoneField;
    @FXML private TextField addressField;
    @FXML private Label errorLabel;

    /** The owner is null when a new one is added. */
    OwnerFormController(Owner owner) {
        this.owner = owner;
    }

    Optional<Owner> show(Window window) {
        Parent content = Views.load("owner-form.fxml", this);
        boolean saved = Dialogs.form(window, owner == null ? "New owner" : "Edit owner", content, errorLabel,
                () -> Validator.owner(nameField.getText(), phoneField.getText(), addressField.getText()));
        return saved ? Optional.of(read()) : Optional.empty();
    }

    @FXML
    private void initialize() {
        if (owner != null) {
            nameField.setText(owner.fullName());
            phoneField.setText(owner.phone());
            addressField.setText(owner.address());
        }
    }

    private Owner read() {
        return new Owner(owner == null ? 0 : owner.id(), nameField.getText().strip(),
                phoneField.getText().strip(), addressField.getText().strip());
    }
}
