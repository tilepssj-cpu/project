package kg.ecla.vetclinic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import kg.ecla.vetclinic.model.Owner;
import kg.ecla.vetclinic.model.Pet;
import kg.ecla.vetclinic.model.Validator;
import kg.ecla.vetclinic.model.VisitStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ValidatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 24);
    private static final Owner OWNER = new Owner(1, "John", "", "");
    private static final Pet PET = new Pet(1, 1, "John", "Rex", "Dog", "", LocalDate.of(2024, 1, 1));

    @Test
    void accountRules() {
        assertTrue(Validator.account("admin", "password", "password", 8).isEmpty());
        assertEquals(2, Validator.account(" ", "short", "short", 8).size());
        assertEquals(List.of("Passwords do not match."),
                Validator.account("admin", "password", "Password", 8));
    }

    @ParameterizedTest
    @ValueSource(strings = {"+996 555 123 456", "0555123456", "(0555) 12-34-56"})
    void goodPhones(String phone) {
        assertTrue(Validator.owner("John", phone, "").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "123", "phone", "+996 555 abc 456", "1234567890123456"})
    void badPhones(String phone) {
        assertEquals(1, Validator.owner("John", phone, "").size());
    }

    @Test
    void petRules() {
        assertTrue(Validator.pet(OWNER, "Rex", "Dog", "", "", TODAY).isEmpty());
        assertEquals(3, Validator.pet(null, "", null, "", "", TODAY).size());
        assertEquals(1, Validator.pet(OWNER, "Rex", "Dog", "", "2026-02-30", TODAY).size());
        assertEquals(1, Validator.pet(OWNER, "Rex", "Dog", "", "2026-12-25", TODAY).size());
        assertEquals(1, Validator.pet(OWNER, "x".repeat(81), "Dog", "", "", TODAY).size());
    }

    @Test
    void visitRules() {
        assertTrue(visit("2026-12-24", "Otitis", "500", VisitStatus.DONE).isEmpty());
        assertTrue(visit("2026-12-30", "", "0", VisitStatus.PLANNED).isEmpty());
        assertEquals(List.of("Diagnosis is required."), visit("2026-12-24", "", "500", VisitStatus.DONE));
        assertEquals(List.of("A visit in the future cannot be Done yet."),
                visit("2026-12-25", "Otitis", "500", VisitStatus.DONE));
        assertEquals(List.of("Visit date is before the pet was born."),
                visit("2023-12-31", "Otitis", "500", VisitStatus.DONE));
        assertEquals(1, visit("31.12.2026", "", "500", VisitStatus.PLANNED).size());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "-1", "12.5", "abc", "1000001", "99999999999"})
    void badCosts(String cost) {
        assertEquals(1, visit("2026-12-24", "Otitis", cost, VisitStatus.DONE).size());
    }

    private static List<String> visit(String date, String diagnosis, String cost, VisitStatus status) {
        return Validator.visit(PET, date, "Checkup", diagnosis, "", cost, status, TODAY);
    }
}
