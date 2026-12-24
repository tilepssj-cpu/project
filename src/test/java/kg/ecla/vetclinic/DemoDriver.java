package kg.ecla.vetclinic;

import static kg.ecla.vetclinic.UiTour.buttons;
import static kg.ecla.vetclinic.UiTour.exists;
import static kg.ecla.vetclinic.UiTour.find;
import static kg.ecla.vetclinic.UiTour.labelHas;
import static kg.ecla.vetclinic.UiTour.nodes;
import static kg.ecla.vetclinic.UiTour.onFx;
import static kg.ecla.vetclinic.UiTour.pause;
import static kg.ecla.vetclinic.UiTour.waitFor;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Callable;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.IndexedCell;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.MouseButton;
import javafx.scene.robot.Robot;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Shows the installed app for the screencast: moves the real mouse and types slowly.
 * packaging/demo/record.ps1 starts it on Windows and records the screen.
 * Every step writes a line "step;time" to marks.txt, so the voice can be matched later.
 */
public final class DemoDriver {

    private static final Path FOLDER = Path.of(System.getProperty("demo.folder", "target/demo"));
    private static final String PASSWORD = "clinic2026";
    private static Robot robot;

    private DemoDriver() {
    }

    public static void main(String[] args) throws Exception {
        Files.createDirectories(FOLDER);
        Thread.ofPlatform().daemon().start(() -> {
            try {
                run();
            } catch (Throwable e) {
                e.printStackTrace();
                write("error.txt", String.valueOf(e) + List.of(e.getStackTrace()));
            }
            mark("end");
            Platform.exit();
        });
        Application.launch(App.class);
    }

    private static void run() throws Exception {
        waitFor(() -> exists("#confirmationField"));
        onFx(() -> {
            robot = new Robot();
            ((Stage) Window.getWindows().getFirst()).setMaximized(true);
            return null;
        });
        pause(3000);
        account();
        ownersAndPets();
        visits();
        report();
        lockout();
        mark("cut");
        ask("viewer");
        backup();
    }

    private static void account() throws Exception {
        mark("3.1");
        pause(2000);
        type("#usernameField", "admin");
        type("#passwordField", "short");
        type("#confirmationField", "short");
        press("Create account");
        pause(2500);
        mark("3.2");
        type("#passwordField", PASSWORD);
        type("#confirmationField", PASSWORD);
        press("Create account");
        waitFor(() -> exists("#ownersLabel"));
        pause(2500);
    }

    private static void ownersAndPets() throws Exception {
        mark("4.1");
        press("Owners");
        press("Add owner");
        type("#nameField", "Aigul Osmonova");
        type("#phoneField", "12345");
        press("Save");
        pause(2500);
        mark("4.2");
        type("#phoneField", "+996 555 123 456");
        type("#addressField", "Bishkek, Chuy Avenue 125");
        press("Save");
        pause(2000);
        mark("4.3");
        press("Pets");
        press("Add pet");
        pick("#ownerBox", "Aigul");
        type("#nameField", "Rex");
        pick("#speciesBox", "Dog");
        type("#breedField", "Labrador");
        type("#birthDatePicker .text-field", "2021-04-12");
        press("Save");
        pause(2000);
        mark("cut");
        fillData();
        mark("4.4");
        press("Owners");
        pause(800);
        type("#searchField", "asan");
        pause(1800);
        type("#searchField", "550 98");
        pause(1800);
        type("#searchField", "");
        pause(1000);
    }

    private static void fillData() throws Exception {
        LocalDate today = LocalDate.now();
        UiTour.click("Owners");
        UiTour.owner("Bakyt Asanov", "+996 700 456 789", "Bishkek, Manas Street 40");
        UiTour.owner("Nurlan Toktogulov", "+996 777 222 333", "Kant, Lenin Street 8");
        UiTour.owner("Elena Petrova", "+996 550 987 654", "Bishkek, Jal District 21");
        UiTour.click("Pets");
        UiTour.pet("Aigul", "Murka", "Cat", "", "2022-03-08");
        UiTour.pet("Bakyt", "Aktan", "Horse", "Kyrgyz horse", "2018-06-01");
        UiTour.pet("Nurlan", "Barsik", "Cat", "Siamese", "2023-02-20");
        UiTour.pet("Elena", "Kesha", "Bird", "Budgerigar", "2024-09-05");
        UiTour.click("Visits");
        UiTour.visit("Barsik", today.minusDays(40), "Done", "Vaccination", "Healthy", "Rabies vaccine", "900");
        UiTour.visit("Rex", today.minusDays(10), "Done", "Ear pain", "Otitis", "Ear drops for 7 days", "1500");
        UiTour.visit("Murka", today.minusDays(7), "Done", "Vaccination", "Healthy", "Rabies vaccine", "900");
        UiTour.visit("Aktan", today.minusDays(5), "Done", "Limping", "Hoof abscess", "Antibiotics", "4200");
        UiTour.visit("Barsik", today.minusDays(2), "Done", "Checkup", "Healthy", "", "700");
        UiTour.visit("Murka", today.minusDays(1), "Cancelled", "Nail trim", "", "", "0");
        UiTour.visit("Rex", today.plusDays(3), "Planned", "Ear re-check", "", "", "500");
        UiTour.click("Dashboard");
        pause(500);
    }

    private static void visits() throws Exception {
        mark("5.1");
        press("Visits");
        pause(4000);
        mark("5.2");
        press("Add visit");
        pick("#petBox", "Kesha");
        pick("#statusBox", "Done");
        type("#reasonField", "Loss of feathers");
        type("#diagnosisArea", "Vitamin deficiency");
        type("#treatmentArea", "Vitamins for two weeks");
        type("#costField", "800");
        press("Save");
        pause(2000);
        mark("5.3");
        type("#searchField", "rex");
        pause(1500);
        type("#searchField", "");
        pick("#statusBox", "Planned");
        pause(1500);
        press("Reset");
        type("#fromPicker .text-field", LocalDate.now().minusDays(5).toString());
        onFx(() -> {
            find("#searchField").requestFocus();
            return null;
        });
        pause(1800);
        press("Reset");
        mark("5.4");
        clickRow("Limping");
        press("Edit");
        type("#costField", "4500");
        press("Save");
        pause(1500);
        mark("5.5");
        clickRow("Nail trim");
        press("Delete");
        pause(2500);
        pressLast("Delete");
        pause(1500);
    }

    private static void report() throws Exception {
        mark("6.1");
        press("Dashboard");
        pause(4000);
        mark("6.2");
        press("Report");
        pause(4000);
        mark("6.3");
        type("#fromPicker .text-field", LocalDate.now().minusDays(60).toString());
        onFx(() -> {
            find("#toPicker").requestFocus();
            return null;
        });
        pause(3500);
    }

    private static void lockout() throws Exception {
        mark("7.1");
        press("Log out");
        pause(2500);
        mark("7.2");
        login("wrong password");
        pause(3000);
        mark("7.3");
        for (int i = 0; i < 4; i++) {
            login("wrong " + i);
        }
        waitFor(() -> labelHas("#errorLabel", "Too many attempts"));
        pause(8000);
        mark("cut");
        for (int i = 0; i < 30 && onFx(() -> find("#loginButton").isDisabled()); i++) {
            pause(1000);
        }
        mark("7.4");
        login(PASSWORD);
        waitFor(() -> exists("#ownersLabel"));
        pause(1500);
    }

    private static void backup() throws Exception {
        mark("9.1");
        press("Backup");
        pause(1000);
        press("Save backup...");
        ask("save");
        waitFor(() -> has("OK"));
        pause(2000);
        press("OK");
        mark("9.2");
        press("Owners");
        clickRow("Aigul Osmonova");
        press("Delete");
        pause(3500);
        pressLast("Delete");
        pause(2500);
        mark("9.3");
        press("Backup");
        press("Restore backup...");
        ask("open");
        waitFor(() -> has("Restore"));
        pause(3000);
        press("Restore");
        waitFor(() -> exists("#loginButton"));
        pause(2500);
        mark("9.4");
        login(PASSWORD);
        waitFor(() -> exists("#ownersLabel"));
        pause(800);
        press("Owners");
        pause(2000);
        press("Visits");
        pause(3000);
    }

    // ---- slow, visible actions ----

    private static void login(String password) throws Exception {
        waitFor(() -> exists("#loginButton") && !find("#loginButton").isDisabled());
        type("#usernameField", "admin");
        type("#passwordField", password);
        press("Log in");
        waitFor(() -> !exists("#loginButton") || !find("#loginButton").isDisabled()
                || labelHas("#errorLabel", "Too many"));
    }

    private static boolean has(String button) {
        return buttons().stream().anyMatch(node -> node.getText().equals(button));
    }

    private static void press(String text) throws Exception {
        waitFor(() -> buttons().stream().anyMatch(node -> node.getText().equals(text) && !node.isDisabled()));
        clickOn(() -> buttons().stream().filter(node -> node.getText().equals(text)).findFirst().orElseThrow(), 1);
        pause(500);
    }

    /** The confirmation dialog has a button with the same text as the page behind it. */
    private static void pressLast(String text) throws Exception {
        waitFor(() -> has("Cancel"));
        press(text);
    }

    private static void clickRow(String text) throws Exception {
        clickOn(() -> cell(".table-cell", text), 1);
        pause(400);
    }

    private static void pick(String box, String start) throws Exception {
        clickOn(() -> find(box), 1);
        pause(600);
        clickOn(() -> cell(".list-cell", start), 1);
        pause(400);
    }

    private static Node cell(String selector, String start) {
        return nodes(selector).stream().filter(node -> {
            String text = ((IndexedCell<?>) node).getText();
            return text != null && text.startsWith(start);
        }).findFirst().orElseThrow();
    }

    private static void type(String selector, String text) throws Exception {
        clickOn(() -> find(selector), 1);
        TextInputControl field = (TextInputControl) onFx(() -> find(selector));
        for (int i = 0; i <= text.length(); i++) {
            String part = text.substring(0, i);
            onFx(() -> {
                field.setText(part);
                field.end();
                return null;
            });
            pause(55);
        }
        pause(250);
    }

    private static void clickOn(Callable<Node> target, int clicks) throws Exception {
        Bounds place = onFx(() -> {
            Node node = target.call();
            return node.localToScreen(node.getBoundsInLocal());
        });
        double toX = place.getMinX() + Math.min(place.getWidth() / 2, 120);
        double toY = place.getCenterY();
        double fromX = onFx(robot::getMouseX);
        double fromY = onFx(robot::getMouseY);
        int steps = 24;
        for (int i = 1; i <= steps; i++) {
            double part = (1 - Math.cos(Math.PI * i / steps)) / 2;
            onFx(() -> {
                robot.mouseMove(fromX + (toX - fromX) * part, fromY + (toY - fromY) * part);
                return null;
            });
            pause(14);
        }
        pause(150);
        // Not onFx: a click may open a dialog, which returns only after it is closed.
        Platform.runLater(() -> robot.mouseClick(MouseButton.PRIMARY));
        pause(200);
    }

    /** Asks record.ps1 to do something outside the app and waits until it is done. */
    private static void ask(String name) throws Exception {
        Path request = FOLDER.resolve(name + ".request");
        Files.createFile(request);
        while (Files.exists(request)) {
            pause(200);
        }
    }

    private static void mark(String step) {
        write("marks.txt", step + ";" + System.currentTimeMillis() + "\n");
    }

    private static void write(String file, String text) {
        try {
            Files.writeString(FOLDER.resolve(file), text, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }
}
