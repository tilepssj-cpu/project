package kg.ecla.vetclinic.controller;

import java.time.LocalDate;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import kg.ecla.vetclinic.Session;
import kg.ecla.vetclinic.model.SpeciesTotal;
import kg.ecla.vetclinic.model.Visit;
import kg.ecla.vetclinic.model.VisitStatus;

/** The first page: main numbers and the visits planned for the next seven days. */
public final class DashboardController implements Page {

    private final Session session;

    @FXML private Label ownersLabel;
    @FXML private Label petsLabel;
    @FXML private Label todayLabel;
    @FXML private Label incomeLabel;
    @FXML private TableView<Visit> table;
    @FXML private TableColumn<Visit, LocalDate> dateColumn;
    @FXML private TableColumn<Visit, String> petColumn;
    @FXML private TableColumn<Visit, String> ownerColumn;
    @FXML private TableColumn<Visit, String> reasonColumn;

    public DashboardController(Session session) {
        this.session = session;
    }

    @FXML
    private void initialize() {
        Tables.column(dateColumn, Visit::date);
        Tables.column(petColumn, Visit::petName);
        Tables.column(ownerColumn, Visit::ownerName);
        Tables.column(reasonColumn, Visit::reason);

        LocalDate today = LocalDate.now();
        ownersLabel.setText(String.valueOf(session.owners().findAll().size()));
        petsLabel.setText(String.valueOf(session.pets().findAll().size()));
        todayLabel.setText(String.valueOf(session.visits().search("", null, today, today).size()));
        incomeLabel.setText(Money.format(session.visits().totalsBySpecies(today.withDayOfMonth(1), today)
                .stream().mapToLong(SpeciesTotal::revenue).sum()));
        // The DAO returns the newest first; here the nearest visit must be on top.
        table.getItems().setAll(session.visits()
                .search("", VisitStatus.PLANNED, today, today.plusDays(7)).reversed());
    }

    @Override
    public void clear() {
        table.getItems().clear();
    }
}
