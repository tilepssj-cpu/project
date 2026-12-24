package kg.ecla.vetclinic.controller;

import java.util.function.Consumer;
import java.util.function.Function;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.Node;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;

/** Small helpers for the TableViews. */
final class Tables {

    private Tables() {
    }

    /** Tells a column which value of the row it shows. */
    static <R, V> void column(TableColumn<R, V> column, Function<R, V> value) {
        column.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(value.apply(cell.getValue())));
    }

    /** Double click opens the row; the buttons work only while a row is selected. */
    static <R> void actions(TableView<R> table, Consumer<R> onOpen, Node... buttons) {
        table.setRowFactory(view -> {
            TableRow<R> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    onOpen.accept(row.getItem());
                }
            });
            return row;
        });
        for (Node button : buttons) {
            button.disableProperty().bind(
                    Bindings.isNull(table.getSelectionModel().selectedItemProperty()));
        }
    }
}
