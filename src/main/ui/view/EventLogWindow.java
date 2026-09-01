package ui.view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import model.Event;
import model.EventLog;

// Shows the model's event log.
//
// The Swing version had two defects this replaces: its Clear button was created
// with no label, and clearing the log left the displayed text untouched.
public class EventLogWindow {

    private final ObservableList<String> entries = FXCollections.observableArrayList();
    private final Stage stage = new Stage();

    // EFFECTS: builds a modal log window owned by the given window
    public EventLogWindow(Window owner) {
        ListView<String> list = new ListView<>(entries);
        list.getStyleClass().add("log-list");
        list.setPlaceholder(new Label("No events logged yet"));

        Button clear = new Button("Clear log");
        clear.getStyleClass().add("ghost-button");
        clear.setOnAction(event -> {
            EventLog.getInstance().clear();
            refresh();
        });

        Button close = new Button("Close");
        close.getStyleClass().add("primary-button");
        close.setOnAction(event -> stage.close());

        HBox actions = new HBox(8, clear, close);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.setPadding(new Insets(12, 0, 0, 0));

        BorderPane root = new BorderPane(list);
        root.setBottom(actions);
        root.setPadding(new Insets(16));
        root.getStyleClass().add("log-root");

        Scene scene = new Scene(root, 520, 460);
        scene.getStylesheets().add(
                EventLogWindow.class.getResource("/ui/app.css").toExternalForm());

        stage.setTitle("Event log");
        stage.initOwner(owner);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setScene(scene);
    }

    // MODIFIES: this
    // EFFECTS: reloads entries from the log and shows the window
    public void show() {
        refresh();
        stage.show();
        stage.toFront();
    }

    // MODIFIES: this
    // EFFECTS: replaces the displayed entries with the log's current contents
    private void refresh() {
        entries.clear();
        for (Event event : EventLog.getInstance()) {
            entries.add(event.toString());
        }
    }
}
