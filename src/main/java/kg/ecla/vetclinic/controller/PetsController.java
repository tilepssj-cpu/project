package kg.ecla.vetclinic.controller;

import java.time.LocalDate;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import kg.ecla.vetclinic.Session;
import kg.ecla.vetclinic.model.Owner;
import kg.ecla.vetclinic.model.Pet;

/** The list of pets with search, add, edit and delete. */
public final class PetsController implements Page {

    private final Session session;

    @FXML private TextField searchField;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private TableView<Pet> table;
    @FXML private TableColumn<Pet, String> nameColumn;
    @FXML private TableColumn<Pet, String> speciesColumn;
    @FXML private TableColumn<Pet, String> breedColumn;
    @FXML private TableColumn<Pet, LocalDate> birthDateColumn;
    @FXML private TableColumn<Pet, String> ownerColumn;

    public PetsController(Session session) {
        this.session = session;
    }

    @FXML
    private void initialize() {
        Tables.column(nameColumn, Pet::name);
        Tables.column(speciesColumn, Pet::species);
        Tables.column(breedColumn, Pet::breed);
        Tables.column(birthDateColumn, Pet::birthDate);
        Tables.column(ownerColumn, Pet::ownerName);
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
        Pet pet = table.getSelectionModel().getSelectedItem();
        String text = "This also deletes visits: %d. It cannot be undone."
                .formatted(session.visits().countByPet(pet.id()));
        if (Dialogs.confirm("Delete " + pet.name() + "?", text, "Delete")) {
            session.pets().delete(pet.id());
            refresh();
        }
    }

    private void openForm(Pet pet) {
        List<Owner> owners = session.owners().findAll();
        if (owners.isEmpty()) {
            Dialogs.info("No owners yet", "Add an owner first, then add their pet.");
            return;
        }
        new PetFormController(pet, owners).show(table.getScene().getWindow()).ifPresent(saved -> {
            if (saved.id() == 0) {
                session.pets().insert(saved);
            } else {
                session.pets().update(saved);
            }
            refresh();
        });
    }

    private void refresh() {
        table.getItems().setAll(session.pets().search(searchField.getText()));
    }

    @Override
    public void clear() {
        table.getItems().clear();
    }
}
