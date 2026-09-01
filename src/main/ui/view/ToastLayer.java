package ui.view;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

// A non-blocking notification strip that sits over the application content.
//
// Replaces the modal JOptionPane confirmations the Swing UI showed after every
// rating change. Those blocked until dismissed, which is unworkable now that a
// rating is set by a single click.
public class ToastLayer extends VBox {

    private static final int MAX_VISIBLE = 3;
    private static final Duration FADE = Duration.millis(180);
    private static final Duration LINGER = Duration.millis(2500);
    private static final double RISE = 12;

    public ToastLayer() {
        setSpacing(8);
        setAlignment(Pos.BOTTOM_CENTER);
        setPadding(new Insets(0, 0, 24, 0));
        setPickOnBounds(false);
        // Without this the layer is an invisible sheet over the bottom of the
        // window that silently swallows clicks on the content underneath.
        setMouseTransparent(true);
        getStyleClass().add("toast-layer");
    }

    // MODIFIES: this
    // EFFECTS: shows a message that fades itself out and removes itself
    public void show(String message) {
        Label toast = new Label(message);
        toast.getStyleClass().add("toast");
        toast.setOpacity(0);
        toast.setTranslateY(RISE);

        getChildren().add(toast);
        while (getChildren().size() > MAX_VISIBLE) {
            getChildren().remove(0);
        }

        FadeTransition fadeIn = new FadeTransition(FADE, toast);
        fadeIn.setToValue(1);

        TranslateTransition rise = new TranslateTransition(FADE, toast);
        rise.setToY(0);

        PauseTransition linger = new PauseTransition(LINGER);

        FadeTransition fadeOut = new FadeTransition(FADE, toast);
        fadeOut.setToValue(0);

        javafx.animation.ParallelTransition entrance =
                new javafx.animation.ParallelTransition(fadeIn, rise);
        SequentialTransition sequence = new SequentialTransition(entrance, linger, fadeOut);
        sequence.setOnFinished(event -> getChildren().remove(toast));
        sequence.play();
    }
}
