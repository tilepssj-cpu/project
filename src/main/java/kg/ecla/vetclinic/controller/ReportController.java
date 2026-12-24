package kg.ecla.vetclinic.controller;

import java.time.LocalDate;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import kg.ecla.vetclinic.Session;
import kg.ecla.vetclinic.model.SpeciesTotal;

/** The report: finished visits and income by species for a chosen period. */
public final class ReportController implements Page {

    private final Session session;

    @FXML private DatePicker fromPicker;
    @FXML private DatePicker toPicker;
    @FXML private Label visitsLabel;
    @FXML private Label incomeLabel;
    @FXML private Label averageLabel;
    @FXML private TableView<SpeciesTotal> table;
    @FXML private TableColumn<SpeciesTotal, String> speciesColumn;
    @FXML private TableColumn<SpeciesTotal, Integer> visitsColumn;
    @FXML private TableColumn<SpeciesTotal, String> incomeColumn;
    @FXML private TableColumn<SpeciesTotal, String> averageColumn;
    @FXML private BarChart<String, Number> chart;

    public ReportController(Session session) {
        this.session = session;
    }

    @FXML
    private void initialize() {
        Tables.column(speciesColumn, SpeciesTotal::species);
        Tables.column(visitsColumn, SpeciesTotal::visits);
        Tables.column(incomeColumn, total -> Money.format(total.revenue()));
        Tables.column(averageColumn, total -> Money.format(total.averageCost()));

        LocalDate today = LocalDate.now();
        DateFields.setUp(fromPicker, today.withDayOfMonth(1));
        DateFields.setUp(toPicker, today);
        fromPicker.valueProperty().addListener((property, before, now) -> refresh());
        toPicker.valueProperty().addListener((property, before, now) -> refresh());
        refresh();
    }

    /** An empty date means the period has no limit on that side. */
    private void refresh() {
        List<SpeciesTotal> totals = session.visits()
                .totalsBySpecies(fromPicker.getValue(), toPicker.getValue());
        long visits = totals.stream().mapToLong(SpeciesTotal::visits).sum();
        long income = totals.stream().mapToLong(SpeciesTotal::revenue).sum();
        visitsLabel.setText(String.valueOf(visits));
        incomeLabel.setText(Money.format(income));
        averageLabel.setText(Money.format(visits == 0 ? 0 : Math.round((double) income / visits)));
        table.getItems().setAll(totals);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        totals.forEach(total -> series.getData().add(new XYChart.Data<>(total.species(), total.revenue())));
        chart.getData().setAll(List.of(series));
    }

    @Override
    public void clear() {
        table.getItems().clear();
        chart.getData().clear();
    }
}
