package ui.view;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

// Confirmation and error dialogs.
//
// The rule this codifies: interrupt the user when an action is destructive or
// when something failed, and use a toast for everything else. The Swing UI made
// no such distinction and showed a modal for all thirteen of its messages.
public final class Dialogs {

    private Dialogs() {
    }

    // EFFECTS: asks the user to confirm a destructive action; true if they agree
    public static boolean confirm(Window owner, String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(owner);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    // EFFECTS: reports a failure the user needs to see
    public static void error(Window owner, String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(owner);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
