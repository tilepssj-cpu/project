package kg.ecla.vetclinic.model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

/** Checks what the user typed. Every method returns messages; an empty list means "all good". */
public final class Validator {

    public static final int MAX_NAME = 80;
    public static final int MAX_TEXT = 500;
    public static final int MAX_COST = 1_000_000;

    private Validator() {
    }

    public static List<String> account(String username, String password, String confirmation, int minLength) {
        List<String> errors = new ArrayList<>();
        checkText(errors, "Username", username, MAX_NAME, true);
        if (password.length() < minLength) {
            errors.add("Password must have at least " + minLength + " characters.");
        } else if (!password.equals(confirmation)) {
            errors.add("Passwords do not match.");
        }
        return errors;
    }

    public static List<String> owner(String fullName, String phone, String address) {
        List<String> errors = new ArrayList<>();
        checkText(errors, "Full name", fullName, MAX_NAME, true);
        if (phone.isBlank()) {
            errors.add("Phone is required.");
        } else if (!phone.strip().matches("\\+?[0-9 ()-]+") || !hasPhoneLength(phone)) {
            errors.add("Phone must have 9 to 15 digits, for example +996 555 123 456.");
        }
        checkText(errors, "Address", address, MAX_TEXT, false);
        return errors;
    }

    public static List<String> pet(Owner owner, String name, String species, String breed,
                                   String birthDate, LocalDate today) {
        List<String> errors = new ArrayList<>();
        if (owner == null) {
            errors.add("Choose an owner.");
        }
        checkText(errors, "Name", name, MAX_NAME, true);
        if (species == null) {
            errors.add("Choose a species.");
        }
        checkText(errors, "Breed", breed, MAX_NAME, false);
        if (!birthDate.isBlank()) {
            Optional<LocalDate> date = parseDate(birthDate);
            if (date.isEmpty()) {
                errors.add("Birth date must look like 2024-05-31.");
            } else if (date.get().isAfter(today) || date.get().isBefore(today.minusYears(100))) {
                errors.add("Birth date must be in the last 100 years.");
            }
        }
        return errors;
    }

    public static List<String> visit(Pet pet, String visitDate, String reason, String diagnosis,
                                     String treatment, String cost, VisitStatus status, LocalDate today) {
        List<String> errors = new ArrayList<>();
        if (pet == null) {
            errors.add("Choose a pet.");
        }
        checkVisitDate(errors, pet, visitDate, status, today);
        checkText(errors, "Reason", reason, MAX_NAME, true);
        checkText(errors, "Diagnosis", diagnosis, MAX_TEXT, status == VisitStatus.DONE);
        checkText(errors, "Treatment", treatment, MAX_TEXT, false);
        if (parseCost(cost).isEmpty()) {
            errors.add("Cost must be a whole number from 0 to 1000000.");
        }
        return errors;
    }

    /** Empty when the text is not a real date in the form YYYY-MM-DD. */
    public static Optional<LocalDate> parseDate(String text) {
        try {
            return Optional.of(LocalDate.parse(text.strip()));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    /** Empty when the text is not a whole number in the allowed range. */
    public static OptionalInt parseCost(String text) {
        if (!text.strip().matches("[0-9]{1,7}")) {
            return OptionalInt.empty();
        }
        int cost = Integer.parseInt(text.strip());
        return cost <= MAX_COST ? OptionalInt.of(cost) : OptionalInt.empty();
    }

    private static void checkVisitDate(List<String> errors, Pet pet, String text,
                                       VisitStatus status, LocalDate today) {
        Optional<LocalDate> parsed = parseDate(text);
        if (parsed.isEmpty()) {
            errors.add("Visit date must look like 2024-05-31.");
            return;
        }
        LocalDate date = parsed.get();
        if (date.getYear() < 2000 || date.isAfter(today.plusYears(2))) {
            errors.add("Visit date is out of range.");
        } else if (status == VisitStatus.DONE && date.isAfter(today)) {
            errors.add("A visit in the future cannot be Done yet.");
        } else if (pet != null && pet.birthDate() != null && date.isBefore(pet.birthDate())) {
            errors.add("Visit date is before the pet was born.");
        }
    }

    private static void checkText(List<String> errors, String field, String text, int max, boolean required) {
        if (required && text.isBlank()) {
            errors.add(field + " is required.");
        } else if (text.strip().length() > max) {
            errors.add(field + " must be at most " + max + " characters.");
        }
    }

    private static boolean hasPhoneLength(String phone) {
        int digits = phone.replaceAll("\\D", "").length();
        return digits >= 9 && digits <= 15;
    }
}
