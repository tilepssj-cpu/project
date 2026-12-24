package kg.ecla.vetclinic.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import kg.ecla.vetclinic.Session;
import kg.ecla.vetclinic.model.Owner;

/** The list of owners with search, add, edit and delete. */
public final class OwnersController implements Page {

    private final Session session;

    @FXML private TextField searchField;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private TableView<Owner> table;
    @FXML private TableColumn<Owner, String> nameColumn;
    @FXML private TableColumn<Owner, String> phoneColumn;
    @FXML private TableColumn<Owner, String> addressColumn;

    public OwnersController(Session session) {
        this.session = session;
    }

    @FXML
    private void initialize() {
        Tables.column(nameColumn, Owner::fullName);
        Tables.column(phoneColumn, Owner::phone);
        Tables.column(addressColumn, Owner::address);
        Tables.actions(table, this::openForm, editButton, deleteButton);
        searchField.textProperty().addListener((property, before, now) -> refresh());
        refresh();
    }

    @FXML
    private void add() {
        openForm(null);
    }

    @FXML
    private void edit() {
        openForm(table.getSelectionModel().getSelectedItem());
    }

    @FXML
    private void delete() {
        Owner owner = table.getSelectionModel().getSelectedItem();
        String text = "This also deletes pets: %d, visits: %d. It cannot be undone.".formatted(
                session.pets().countByOwner(owner.id()), session.visits().countByOwner(owner.id()));
        if (Dialogs.confirm("Delete " + owner.fullName() + "?", text, "Delete")) {
            session.owners().delete(owner.id());
            refresh();
        }
    }

    private void openForm(Owner owner) {
        new OwnerFormController(owner).show(table.getScene().getWindow()).ifPresent(saved -> {
            if (saved.id() == 0) {
                session.owners().insert(saved);
            } else {
                session.owners().update(saved);
            }
            refresh();
        });
    }

    private void refresh() {
        table.getItems().setAll(session.owners().search(searchField.getText()));
    }

    @Override
    public void clear() {
        table.getItems().clear();
    }
}
