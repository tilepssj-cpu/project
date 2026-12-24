package kg.ecla.vetclinic.controller;

import java.util.Locale;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import kg.ecla.vetclinic.model.VisitStatus;

/** Shows the visit status as a coloured badge. */
final class StatusCell<R> extends TableCell<R, VisitStatus> {

    @Override
    protected void updateItem(VisitStatus status, boolean empty) {
        super.updateItem(status, empty);
        if (empty || status == null) {
            setGraphic(null);
            return;
        }
        Label badge = new Label(status.toString());
        badge.getStyleClass().addAll("badge", "badge-" + status.name().toLowerCase(Locale.ROOT));
        setGraphic(badge);
    }
}
