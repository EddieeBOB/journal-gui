package ui.view;

import java.util.function.IntConsumer;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;

// A row of five stars that displays a rating and, when editable, lets the user
// set one by clicking. Replaces the Increase/Decrease/Reset buttons and the
// average-rating progress bar of the old Swing UI.
//
// Fill is drawn as two stacked rows -- an empty row with a filled row clipped on
// top -- so a fractional value such as an average of 4.2 renders as 4.2 stars
// rather than being rounded to a whole one.
public class StarRatingControl extends StackPane {

    private static final int STAR_COUNT = 5;
    private static final double DEFAULT_SIZE = 18;
    private static final double SPACING_RATIO = 0.18;

    // A five-pointed star on a 24x24 canvas.
    private static final String STAR_SVG =
            "M12 2.5l2.9 5.88 6.49.94-4.7 4.58 1.11 6.46L12 17.31l-5.8 3.05 "
            + "1.11-6.46-4.7-4.58 6.49-.94z";

    private final DoubleProperty value = new SimpleDoubleProperty(0);
    private final BooleanProperty editable = new SimpleBooleanProperty(false);

    private final double starSize;
    private final double spacing;
    private final HBox emptyRow = new HBox();
    private final HBox filledRow = new HBox();
    private final Rectangle clip = new Rectangle();

    private IntConsumer onRate;
    private int hoverIndex = -1;

    public StarRatingControl() {
        this(DEFAULT_SIZE);
    }

    // EFFECTS: builds a star row whose glyphs are starSize pixels wide
    public StarRatingControl(double starSize) {
        this.starSize = starSize;
        this.spacing = starSize * SPACING_RATIO;

        getStyleClass().add("star-rating");
        buildRow(emptyRow, "star-empty");
        buildRow(filledRow, "star-filled");

        filledRow.setClip(clip);
        clip.setHeight(starSize * 2);
        clip.setY(-starSize / 2);

        setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        emptyRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        filledRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        getChildren().addAll(emptyRow, filledRow);
        setMaxWidth(javafx.scene.layout.Region.USE_PREF_SIZE);

        value.addListener((obs, old, val) -> refreshFill());
        editable.addListener((obs, old, val) -> refreshCursor());

        addEventHandler(MouseEvent.MOUSE_MOVED, this::handleMouseMoved);
        addEventHandler(MouseEvent.MOUSE_EXITED, event -> {
            hoverIndex = -1;
            refreshFill();
        });
        addEventHandler(MouseEvent.MOUSE_CLICKED, this::handleClick);

        refreshFill();
        refreshCursor();
    }

    // MODIFIES: row
    // EFFECTS: fills row with five star glyphs carrying the given style class
    private void buildRow(HBox row, String styleClass) {
        row.setSpacing(spacing);
        row.setMouseTransparent(true);
        for (int i = 0; i < STAR_COUNT; i++) {
            SVGPath star = new SVGPath();
            star.setContent(STAR_SVG);
            // The path is authored on a 24x24 grid; scale it to the requested size.
            star.setScaleX(starSize / 24.0);
            star.setScaleY(starSize / 24.0);
            star.getStyleClass().add(styleClass);
            // Scaling does not change layout bounds, so wrap each star in a
            // fixed-size pane to get even spacing.
            StackPane holder = new StackPane(star);
            holder.setMinSize(starSize, starSize);
            holder.setPrefSize(starSize, starSize);
            holder.setMaxSize(starSize, starSize);
            row.getChildren().add(holder);
        }
    }

    // MODIFIES: this
    // EFFECTS: previews the rating under the cursor while the control is editable
    private void handleMouseMoved(MouseEvent event) {
        if (!isEditable()) {
            return;
        }
        int index = indexAt(event.getX());
        if (index != hoverIndex) {
            hoverIndex = index;
            refreshFill();
        }
    }

    // MODIFIES: this
    // EFFECTS: sets the rating to the clicked star, or clears it to zero when the
    //          clicked star already is the current rating
    private void handleClick(MouseEvent event) {
        if (!isEditable()) {
            return;
        }
        int clicked = indexAt(event.getX()) + 1;
        int next = (int) Math.round(getValue()) == clicked ? 0 : clicked;
        setValue(next);
        if (onRate != null) {
            onRate.accept(next);
        }
    }

    // EFFECTS: returns the index of the star at horizontal position x
    private int indexAt(double x) {
        int index = (int) (x / (starSize + spacing));
        return Math.max(0, Math.min(STAR_COUNT - 1, index));
    }

    // MODIFIES: this
    // EFFECTS: sizes the clip so the filled row shows the current (or hovered) value
    private void refreshFill() {
        double shown = isEditable() && hoverIndex >= 0 ? hoverIndex + 1 : getValue();
        double fraction = Math.max(0, Math.min(1, shown / STAR_COUNT));
        clip.setWidth(fraction * totalWidth());
    }

    // EFFECTS: total pixel width of the five stars including the gaps between them
    private double totalWidth() {
        return STAR_COUNT * starSize + (STAR_COUNT - 1) * spacing;
    }

    // MODIFIES: this
    // EFFECTS: shows a hand cursor only while the control accepts clicks
    private void refreshCursor() {
        setCursor(isEditable() ? javafx.scene.Cursor.HAND : javafx.scene.Cursor.DEFAULT);
    }

    // EFFECTS: sets the callback invoked with the new rating when a star is clicked
    public void setOnRate(IntConsumer onRate) {
        this.onRate = onRate;
    }

    public DoubleProperty valueProperty() {
        return value;
    }

    public double getValue() {
        return value.get();
    }

    public void setValue(double newValue) {
        value.set(newValue);
    }

    public BooleanProperty editableProperty() {
        return editable;
    }

    public boolean isEditable() {
        return editable.get();
    }

    public void setEditable(boolean value) {
        editable.set(value);
    }
}
