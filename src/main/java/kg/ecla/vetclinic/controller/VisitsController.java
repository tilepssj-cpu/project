package kg.ecla.vetclinic.controller;

import java.time.LocalDate;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import kg.ecla.vetclinic.Session;
import kg.ecla.vetclinic.model.Pet;
import kg.ecla.vetclinic.model.Visit;
import kg.ecla.vetclinic.model.VisitStatus;

/** The list of visits with filters, add, edit and delete. */
public final class VisitsController implements Page {

    private final Session session;

    @FXML private TextField searchField;
    @FXML private ComboBox<VisitStatus> statusBox;
    @FXML private DatePicker fromPicker;
    @FXML private DatePicker toPicker;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private TableView<Visit> table;
    @FXML private TableColumn<Visit, LocalDate> dateColumn;
    @FXML private TableColumn<Visit, String> petColumn;
    @FXML private TableColumn<Visit, String> ownerColumn;
    @FXML private TableColumn<Visit, String> reasonColumn;
    @FXML private TableColumn<Visit, String> diagnosisColumn;
    @FXML private TableColumn<Visit, String> costColumn;
    @FXML private TableColumn<Visit, VisitStatus> statusColumn;

    public VisitsController(Session session) {
        this.session = session;
    }

    @FXML
    private void initialize() {
        Tables.column(dateColumn, Visit::date);
        Tables.column(petColumn, Visit::petName);
        Tables.column(ownerColumn, Visit::ownerName);
        Tables.column(reasonColumn, Visit::reason);
        Tables.column(diagnosisColumn, Visit::diagnosis);
        Tables.column(costColumn, visit -> Money.format(visit.cost()));
        Tables.column(statusColumn, Visit::status);
        statusColumn.setCellFactory(column -> new StatusCell<>());
        Tables.actions(table, this::openForm, editButton, deleteButton);

        statusBox.getItems().setAll(VisitStatus.values());
        statusBox.setButtonCell(new AnyStatusCell());
        DateFields.setUp(fromPicker, null);
        DateFields.setUp(toPicker, null);
        searchField.textProperty().addListener((property, before, now) -> refresh());
        statusBox.valueProperty().addListener((property, before, now) -> refresh());
        fromPicker.valueProperty().addListener((property, before, now) -> refresh());
        toPicker.valueProperty().addListener((property, before, now) -> refresh());
        refresh();
    }

    @FXML
    private void resetFilters() {
        searchField.clear();
        statusBox.setValue(null);
        fromPicker.setValue(null);
        toPicker.setValue(null);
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
        Visit visit = table.getSelectionModel().getSelectedItem();
        String header = "Delete the visit of " + visit.petName() + " on " + visit.date() + "?";
        if (Dialogs.confirm(header, "It cannot be undone.", "Delete")) {
            session.visits().delete(visit.id());
            refresh();
        }
    }

    private void openForm(Visit visit) {
        List<Pet> pets = session.pets().findAll();
        if (pets.isEmpty()) {
            Dialogs.info("No pets yet", "Add a pet first, then add its visit.");
            return;
        }
        new VisitFormController(visit, pets).show(table.getScene().getWindow()).ifPresent(saved -> {
            if (saved.id() == 0) {
                session.visits().insert(saved);
            } else {
                session.visits().update(saved);
            }
            refresh();
        });
    }

    private void refresh() {
        table.getItems().setAll(session.visits().search(searchField.getText(), statusBox.getValue(),
                fromPicker.getValue(), toPicker.getValue()));
    }

    @Override
    public void clear() {
        table.getItems().clear();
    }

    /** JavaFX does not show the prompt again after a reset, so an empty choice is written here. */
    private static final class AnyStatusCell extends ListCell<VisitStatus> {

        @Override
        protected void updateItem(VisitStatus status, boolean empty) {
            super.updateItem(status, empty);
            setText(empty || status == null ? "Any status" : status.toString());
        }
    }
}
