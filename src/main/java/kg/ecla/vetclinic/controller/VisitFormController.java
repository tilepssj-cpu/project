package kg.ecla.vetclinic.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Window;
import kg.ecla.vetclinic.Views;
import kg.ecla.vetclinic.model.Pet;
import kg.ecla.vetclinic.model.Validator;
import kg.ecla.vetclinic.model.Visit;
import kg.ecla.vetclinic.model.VisitStatus;

/** The form for a new or existing visit. */
final class VisitFormController {

    private final Visit visit;
    private final List<Pet> pets;

    @FXML private ComboBox<Pet> petBox;
    @FXML private DatePicker datePicker;
    @FXML private ComboBox<VisitStatus> statusBox;
    @FXML private TextField reasonField;
    @FXML private TextArea diagnosisArea;
    @FXML private TextArea treatmentArea;
    @FXML private TextField costField;
    @FXML private Label errorLabel;

    /** The visit is null when a new one is added. */
    VisitFormController(Visit visit, List<Pet> pets) {
        this.visit = visit;
        this.pets = pets;
    }

    Optional<Visit> show(Window window) {
        Parent content = Views.load("visit-form.fxml", this);
        boolean saved = Dialogs.form(window, visit == null ? "New visit" : "Edit visit", content, errorLabel,
                () -> Validator.visit(petBox.getValue(), DateFields.text(datePicker), reasonField.getText(),
                        diagnosisArea.getText(), treatmentArea.getText(), costField.getText(),
                        statusBox.getValue(), LocalDate.now()));
        return saved ? Optional.of(read()) : Optional.empty();
    }

    @FXML
    private void initialize() {
        petBox.getItems().setAll(pets);
        statusBox.getItems().setAll(VisitStatus.values());
        if (visit == null) {
            DateFields.setUp(datePicker, LocalDate.now());
            statusBox.setValue(VisitStatus.PLANNED);
            costField.setText("0");
            return;
        }
        DateFields.setUp(datePicker, visit.date());
        pets.stream().filter(pet -> pet.id() == visit.petId()).findFirst().ifPresent(petBox::setValue);
        statusBox.setValue(visit.status());
        reasonField.setText(visit.reason());
        diagnosisArea.setText(visit.diagnosis());
        treatmentArea.setText(visit.treatment());
        costField.setText(String.valueOf(visit.cost()));
    }

    private Visit read() {
        Pet pet = petBox.getValue();
        return new Visit(visit == null ? 0 : visit.id(), pet.id(), pet.name(), pet.ownerName(),
                Validator.parseDate(DateFields.text(datePicker)).orElseThrow(),
                reasonField.getText().strip(), diagnosisArea.getText().strip(), treatmentArea.getText().strip(),
                Validator.parseCost(costField.getText()).orElseThrow(), statusBox.getValue());
    }
}
