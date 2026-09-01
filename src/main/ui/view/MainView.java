package ui.view;

import java.io.IOException;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import model.Event;
import model.EventLog;
import ui.viewmodel.RatingListViewModel;

// The application shell: a header bar over a sidebar and detail pane, with the
// toast layer stacked on top of everything.
public class MainView extends StackPane {

    private final RatingListViewModel viewModel;
    private final ToastLayer toasts = new ToastLayer();
    private final CategorySidebar sidebar;
    private final CategoryDetailPane detail;
    private EventLogWindow logWindow;

    // EFFECTS: builds the shell over the given rating list view model
    public MainView(RatingListViewModel viewModel) {
        this.viewModel = viewModel;

        sidebar = new CategorySidebar(viewModel, toasts::show);
        detail = new CategoryDetailPane(toasts::show, sidebar::removeCategory);
        sidebar.selectedCategoryProperty().addListener((obs, old, selected) -> detail.show(selected));

        BorderPane content = new BorderPane();
        content.setTop(buildHeader());
        content.setLeft(sidebar);
        content.setCenter(detail);

        getStyleClass().add("app-root");
        getChildren().addAll(content, toasts);
    }

    // EFFECTS: returns the title bar with the save, load and log actions
    private HBox buildHeader() {
        Label title = new Label("Rating App");
        title.getStyleClass().add("app-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button save = new Button("Save");
        save.getStyleClass().add("ghost-button");
        save.setOnAction(event -> save());

        Button load = new Button("Load");
        load.getStyleClass().add("ghost-button");
        load.setOnAction(event -> load());

        Button log = new Button("Event log");
        log.getStyleClass().add("ghost-button");
        log.setOnAction(event -> showLog());

        HBox header = new HBox(8, title, spacer, save, load, log);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("header-bar");
        return header;
    }

    // MODIFIES: the save file
    // EFFECTS: writes the rating list, reporting failure in a dialog
    private void save() {
        try {
            viewModel.save();
            toasts.show("Saved to " + viewModel.getJsonPath());
        } catch (IOException e) {
            Dialogs.error(getScene().getWindow(), "Save failed",
                    "Could not write " + viewModel.getJsonPath() + "\n\n" + e.getMessage());
        }
    }

    // MODIFIES: this
    // EFFECTS: loads the saved rating list when one exists, so a returning user
    //          opens on their data rather than an empty window. Records either
    //          outcome in the event log; the load itself is logged by the view
    //          model, so only the no-file case needs an entry here.
    public void loadOnStartup() {
        if (viewModel.hasSavedData()) {
            load();
        } else {
            EventLog.getInstance().logEvent(new Event(
                    "No saved rating list at " + viewModel.getJsonPath() + ", started empty."));
        }
    }

    // MODIFIES: this
    // EFFECTS: reads the rating list from disk, reporting failure in a dialog
    private void load() {
        try {
            viewModel.load();
            sidebar.selectFirst();
            toasts.show("Loaded from " + viewModel.getJsonPath());
        } catch (IOException e) {
            Dialogs.error(getScene().getWindow(), "Load failed",
                    "Could not read " + viewModel.getJsonPath() + "\n\n" + e.getMessage());
        }
    }

    // MODIFIES: this
    // EFFECTS: opens the event log window, creating it on first use
    private void showLog() {
        if (logWindow == null) {
            logWindow = new EventLogWindow(getScene().getWindow());
        }
        logWindow.show();
    }
}
