package kg.ecla.vetclinic;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputControl;
import javafx.stage.Window;

/**
 * Walks through the real app and checks it from the outside, like a user would.
 * Not a unit test: it needs a screen. Run it with -Duser.home=<empty folder>.
 * After every step it prints SHOT:<name> and waits, so that a script can take a picture.
 */
public final class UiTour {

    private static final Path SHOTS = Path.of(System.getProperty("tour.shots", "target/tour"));

    private UiTour() {
    }

    public static void main(String[] args) throws Exception {
        Files.createDirectories(SHOTS);
        Thread tour = new Thread(() -> {
            try {
                run();
                System.out.println("TOUR OK");
            } catch (Throwable e) {
                e.printStackTrace();
                System.out.println("TOUR FAILED");
            }
            Platform.exit();
        });
        tour.setDaemon(true);
        tour.start();
        Application.launch(App.class);
    }

    private static void run() throws Exception {
        waitFor(() -> exists("#confirmationField"));
        shot("01-setup-empty");
        type("#usernameField", "admin");
        type("#passwordField", "short");
        type("#confirmationField", "short");
        click("Create account");
        expect("at least 8", "#errorLabel");
        shot("02-setup-error");
        type("#passwordField", "clinic2026");
        type("#confirmationField", "clinic2026");
        click("Create account");
        waitFor(() -> exists("#ownersLabel"));

        click("Owners");
        click("Add owner");
        type("#nameField", "Aigul Osmonova");
        type("#phoneField", "12345");
        click("Save");
        expect("Phone must have", "#errorLabel");
        shot("03-owner-error");
        type("#phoneField", "+996 555 123 456");
        type("#addressField", "Bishkek, Chuy Avenue 125");
        click("Save");
        owner("Bakyt Asanov", "+996 700 456 789", "Bishkek, Manas Street 40");
        owner("Нурлан Токтогулов", "+996 777 222 333", "Kant, Lenin Street 8");
        owner("Elena Petrova", "+996 550 987 654", "Bishkek, Jal District 21");
        shot("04-owners");
        type("#searchField", "нурлан");
        rows(1);
        type("#searchField", "700 456");
        rows(1);
        shot("05-owner-search-phone");
        type("#searchField", "");

        click("Pets");
        pet("Aigul", "Rex", "Dog", "Labrador", "2021-04-12");
        pet("Aigul", "Murka", "Cat", "", "");
        pet("Bakyt", "Aktan", "Horse", "Kyrgyz horse", "2018-06-01");
        pet("Нурлан", "Барсик", "Cat", "Siamese", "2023-02-20");
        pet("Elena", "Kesha", "Bird", "Budgerigar", "2024-09-05");
        click("Add pet");
        click("Save");
        shot("06-pet-error");
        click("Cancel");
        shot("07-pets");

        click("Visits");
        java.time.LocalDate now = java.time.LocalDate.now();
        visit("Rex", now.minusDays(10), "Done", "Ear pain", "Otitis", "Ear drops for 7 days", "1500");
        visit("Murka", now.minusDays(7), "Done", "Vaccination", "Healthy", "Rabies vaccine", "900");
        visit("Aktan", now.minusDays(5), "Done", "Limping", "Hoof abscess", "Drainage, antibiotics", "4200");
        visit("Барсик", now.minusDays(2), "Done", "Checkup", "Healthy", "", "700");
        visit("Kesha", now, "Planned", "Loss of feathers", "", "", "0");
        visit("Rex", now.plusDays(3), "Planned", "Ear re-check", "", "", "500");
        visit("Murka", now.minusDays(1), "Cancelled", "Nail trim", "", "", "0");
        rows(7);
        shot("08-visits");
        choose("#statusBox", "Planned");
        rows(2);
        shot("09-visits-planned");
        click("Reset");
        rows(7);
        select(6);
        click("Edit");
        shot("10-visit-form");
        type("#costField", "12.5");
        click("Save");
        expect("Cost must be", "#errorLabel");
        type("#costField", "1600");
        click("Save");

        click("Report");
        expect("7,400 som", "#incomeLabel");
        shot("11-report");
        click("Dashboard");
        shot("12-dashboard");
        click("Backup");
        shot("13-backup");

        click("Owners");
        select(0);
        click("Delete");
        shot("14-delete-confirm");
        click("Cancel");
        rows(4);

        click("Log out");
        waitFor(() -> exists("#loginButton"));
        login("admin", "clinic2026");
        waitFor(() -> exists("#ownersLabel"));
        click("Log out");
        login("somebody", "clinic2026");
        waitFor(() -> labelHas("#errorLabel", "Invalid username or password"));
        shot("15-login-wrong");
        for (int i = 0; i < 3; i++) {
            login("admin", "wrong password");
        }
        login("admin", "wrong password");
        waitFor(() -> labelHas("#errorLabel", "Too many attempts"));
        shot("16-login-locked");
    }

    private static void owner(String name, String phone, String address) throws Exception {
        click("Add owner");
        type("#nameField", name);
        type("#phoneField", phone);
        type("#addressField", address);
        click("Save");
    }

    private static void pet(String owner, String name, String species, String breed, String born)
            throws Exception {
        click("Add pet");
        choose("#ownerBox", owner);
        type("#nameField", name);
        choose("#speciesBox", species);
        type("#breedField", breed);
        type("#birthDatePicker .text-field", born);
        click("Save");
    }

    private static void visit(String pet, java.time.LocalDate date, String status, String reason,
                              String diagnosis, String treatment, String cost) throws Exception {
        click("Add visit");
        choose("#petBox", pet);
        type("#datePicker .text-field", date.toString());
        choose("#statusBox", status);
        type("#reasonField", reason);
        type("#diagnosisArea", diagnosis);
        type("#treatmentArea", treatment);
        type("#costField", cost);
        click("Save");
    }

    private static void login(String name, String password) throws Exception {
        waitFor(() -> exists("#loginButton") && !find("#loginButton").isDisabled());
        type("#usernameField", name);
        type("#passwordField", password);
        click("Log in");
        waitFor(() -> !exists("#loginButton") || !find("#loginButton").isDisabled()
                || labelHas("#errorLabel", "Too many"));
    }

    // ---- helpers: everything touches the window on the JavaFX thread ----

    private static List<Node> nodes(String selector) {
        List<Window> windows = Window.getWindows();
        return windows.isEmpty() ? List.of()
                : windows.getLast().getScene().getRoot().lookupAll(selector).stream()
                        .filter(node -> node.isVisible()).toList();
    }

    private static List<ButtonBase> buttons() {
        return Stream.concat(nodes(".button").stream(), nodes(".toggle-button").stream())
                .map(ButtonBase.class::cast).toList();
    }

    private static Node find(String selector) {
        return nodes(selector).getFirst();
    }

    private static boolean exists(String selector) {
        return !nodes(selector).isEmpty();
    }

    private static boolean labelHas(String selector, String text) {
        return exists(selector) && ((javafx.scene.control.Label) find(selector)).getText().contains(text);
    }

    private static void click(String text) throws Exception {
        waitFor(() -> buttons().stream()
                .anyMatch(node -> node.getText().equals(text) && !node.isDisabled()));
        // runLater without waiting: a click that opens a dialog does not return until it is closed.
        Platform.runLater(() -> buttons().stream()
                .filter(button -> button.getText().equals(text)).findFirst().orElseThrow().fire());
        pause(250);
    }

    private static void type(String selector, String text) throws Exception {
        onFx(() -> {
            ((TextInputControl) find(selector)).setText(text);
            return null;
        });
    }

    @SuppressWarnings("unchecked")
    private static void choose(String selector, String start) throws Exception {
        onFx(() -> {
            var box = (javafx.scene.control.ComboBox<Object>) (ComboBoxBase<?>) find(selector);
            box.setValue(box.getItems().stream()
                    .filter(item -> item.toString().startsWith(start)).findFirst().orElseThrow());
            return null;
        });
    }

    private static void select(int row) throws Exception {
        onFx(() -> {
            ((TableView<?>) find(".table-view")).getSelectionModel().select(row);
            return null;
        });
    }

    private static void rows(int expected) throws Exception {
        waitFor(() -> ((TableView<?>) find(".table-view")).getItems().size() == expected);
    }

    private static void expect(String text, String selector) throws Exception {
        waitFor(() -> labelHas(selector, text));
    }

    private static void waitFor(BooleanSupplier condition) throws Exception {
        for (int i = 0; i < 100; i++) {
            if (onFx(condition::getAsBoolean)) {
                return;
            }
            pause(100);
        }
        shot("99-failed");
        throw new AssertionError("Timed out");
    }

    private static <T> T onFx(Callable<T> action) throws Exception {
        CompletableFuture<T> result = new CompletableFuture<>();
        try {
            Platform.runLater(() -> {
                try {
                    result.complete(action.call());
                } catch (Throwable e) {
                    result.completeExceptionally(e);
                }
            });
        } catch (IllegalStateException toolkitNotReady) {
            pause(200);
            return onFx(action);
        }
        return result.get();
    }

    private static void shot(String name) throws Exception {
        pause(500);
        Path request = SHOTS.resolve(name + ".request");
        Files.createFile(request);
        while (Files.exists(request)) {
            pause(50);
        }
    }

    private static void pause(int millis) throws InterruptedException {
        new CountDownLatch(1).await(millis, java.util.concurrent.TimeUnit.MILLISECONDS);
    }
}
