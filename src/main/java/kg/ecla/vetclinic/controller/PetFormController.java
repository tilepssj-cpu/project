package kg.ecla.vetclinic.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Window;
import kg.ecla.vetclinic.Views;
import kg.ecla.vetclinic.model.Owner;
import kg.ecla.vetclinic.model.Pet;
import kg.ecla.vetclinic.model.Validator;

/** The form for a new or existing pet. */
final class PetFormController {

    private static final List<String> SPECIES =
            List.of("Dog", "Cat", "Bird", "Rabbit", "Hamster", "Horse", "Cow", "Sheep", "Other");

    private final Pet pet;
    private final List<Owner> owners;

    @FXML private ComboBox<Owner> ownerBox;
    @FXML private TextField nameField;
    @FXML private ComboBox<String> speciesBox;
    @FXML private TextField breedField;
    @FXML private DatePicker birthDatePicker;
    @FXML private Label errorLabel;

    /** The pet is null when a new one is added. */
    PetFormController(Pet pet, List<Owner> owners) {
        this.pet = pet;
        this.owners = owners;
    }

    Optional<Pet> show(Window window) {
        Parent content = Views.load("pet-form.fxml", this);
        boolean saved = Dialogs.form(window, pet == null ? "New pet" : "Edit pet", content, errorLabel,
                () -> Validator.pet(ownerBox.getValue(), nameField.getText(), speciesBox.getValue(),
                        breedField.getText(), DateFields.text(birthDatePicker), LocalDate.now()));
        return saved ? Optional.of(read()) : Optional.empty();
    }

    @FXML
    private void initialize() {
        ownerBox.getItems().setAll(owners);
        speciesBox.getItems().setAll(SPECIES);
        DateFields.setUp(birthDatePicker, pet == null ? null : pet.birthDate());
        if (pet != null) {
            owners.stream().filter(owner -> owner.id() == pet.ownerId()).findFirst().ifPresent(ownerBox::setValue);
            nameField.setText(pet.name());
            speciesBox.setValue(pet.species());
            breedField.setText(pet.breed());
        }
    }

    private Pet read() {
        return new Pet(pet == null ? 0 : pet.id(), ownerBox.getValue().id(), ownerBox.getValue().fullName(),
                nameField.getText().strip(), speciesBox.getValue(), breedField.getText().strip(),
                Validator.parseDate(DateFields.text(birthDatePicker)).orElse(null));
    }
}
