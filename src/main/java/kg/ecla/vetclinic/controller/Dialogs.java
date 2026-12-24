package kg.ecla.vetclinic.controller;

import java.util.List;
import java.util.function.Supplier;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.stage.Window;
import kg.ecla.vetclinic.Views;
import kg.ecla.vetclinic.db.DataException;

/** The dialogs used by all screens, with one common look. */
public final class Dialogs {

    private Dialogs() {
    }

    public static void info(String header, String text) {
        show(AlertType.INFORMATION, header, text, ButtonType.OK);
    }

    /** Shows a short message. The user never sees a stack trace. */
    public static void error(Throwable error) {
        String text = error instanceof DataException
                ? error.getMessage()
                : "Something went wrong. Please try again or restart the app.";
        show(AlertType.ERROR, "Error", text, ButtonType.OK);
    }

    /** Asks before a dangerous action. Cancel is the default button. */
    static boolean confirm(String header, String text, String action) {
        ButtonType yes = new ButtonType(action, ButtonData.OK_DONE);
        return show(AlertType.CONFIRMATION, header, text, yes, ButtonType.CANCEL) == yes;
    }

    /**
     * Opens a form. Save closes it only when the check returns no errors.
     * Returns true if the user saved the form.
     */
    static boolean form(Window owner, String title, Parent content, Label errorLabel,
                        Supplier<List<String>> check) {
        ButtonType save = new ButtonType("Save", ButtonData.OK_DONE);
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(owner);
        dialog.setTitle(title);
        DialogPane pane = dialog.getDialogPane();
        pane.setContent(content);
        pane.getButtonTypes().addAll(save, ButtonType.CANCEL);
        style(pane);

        Node saveButton = pane.lookupButton(save);
        saveButton.getStyleClass().add("primary");
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            List<String> errors = check.get();
            if (!errors.isEmpty()) {
                showErrors(errorLabel, errors);
                pane.getScene().getWindow().sizeToScene();
                event.consume();
            }
        });
        return dialog.showAndWait().orElse(ButtonType.CANCEL) == save;
    }

    static void showErrors(Label label, List<String> errors) {
        label.setText(String.join("\n", errors));
        label.setVisible(!errors.isEmpty());
        label.setManaged(!errors.isEmpty());
    }

    private static ButtonType show(AlertType type, String header, String text, ButtonType... buttons) {
        Alert alert = new Alert(type, text, buttons);
        alert.setTitle("Vet Clinic");
        alert.setHeaderText(header);
        style(alert.getDialogPane());
        if (type == AlertType.CONFIRMATION) {
            alert.getDialogPane().lookupButton(buttons[0]).getStyleClass().add("danger");
            makeDefault(alert.getDialogPane(), buttons);
        }
        return alert.showAndWait().orElse(ButtonType.CANCEL);
    }

    private static void makeDefault(DialogPane pane, ButtonType... buttons) {
        for (ButtonType type : buttons) {
            ((Button) pane.lookupButton(type)).setDefaultButton(type == ButtonType.CANCEL);
        }
    }

    private static void style(DialogPane pane) {
        pane.getStylesheets().add(Views.stylesheet());
        pane.setMinHeight(DialogPane.USE_PREF_SIZE);
    }
}
