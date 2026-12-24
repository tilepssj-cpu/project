package kg.ecla.vetclinic.controller;

import java.time.LocalDate;
import javafx.scene.control.DatePicker;
import javafx.util.StringConverter;
import kg.ecla.vetclinic.model.Validator;

/** Makes every DatePicker show and accept dates as YYYY-MM-DD. */
final class DateFields {

    private DateFields() {
    }

    static void setUp(DatePicker picker, LocalDate value) {
        picker.setPromptText("YYYY-MM-DD");
        picker.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate date) {
                return date == null ? "" : date.toString();
            }

            @Override
            public LocalDate fromString(String text) {
                return Validator.parseDate(text).orElse(null);
            }
        });
        picker.setValue(value);
    }

    /** The typed text, which may be a wrong date. The form checks it before saving. */
    static String text(DatePicker picker) {
        return picker.getEditor().getText();
    }
}
