package ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Event;
import model.EventLog;
import ui.view.MainView;
import ui.viewmodel.RatingListViewModel;

// JavaFX entry point for the rating app.
public class RatingApplication extends Application {

    private static final String JSON_ADDRESS = "./data/RatingList.json";
    private static final int WIDTH = 1100;
    private static final int HEIGHT = 720;

    // MODIFIES: stage
    // EFFECTS: builds the scene and shows the main window
    @Override
    public void start(Stage stage) {
        RatingListViewModel viewModel = new RatingListViewModel(JSON_ADDRESS);
        MainView mainView = new MainView(viewModel);
        Scene scene = new Scene(mainView, WIDTH, HEIGHT);
        scene.getStylesheets().add(getClass().getResource("/ui/app.css").toExternalForm());

        stage.setTitle("Rating App");
        stage.setScene(scene);
        stage.setMinWidth(880);
        stage.setMinHeight(560);
        // Preserves the Swing version's behaviour of dumping the log on exit.
        stage.setOnHidden(event -> printEventLog());

        stage.show();

        // After show() so that a failure dialog has a window to own and the
        // confirmation toast animates over a visible stage.
        mainView.loadOnStartup();
    }

    // EFFECTS: prints every logged event to the console
    private void printEventLog() {
        for (Event event : EventLog.getInstance()) {
            System.out.println(event);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
