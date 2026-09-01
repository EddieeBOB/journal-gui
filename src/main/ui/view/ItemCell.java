package ui.view;

import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import ui.viewmodel.ItemViewModel;

// Renders an item as a card with its name, description and a clickable star row.
public class ItemCell extends ListCell<ItemViewModel> {

    private final Label name = new Label();
    private final Label description = new Label();
    private final StarRatingControl stars = new StarRatingControl(18);
    private final HBox root = new HBox();

    // The item this cell currently shows. JavaFX recycles cells as the list
    // scrolls, so the star callback reads this field at click time rather than
    // capturing a view model. That is what keeps a recycled cell from writing a
    // rating onto the item it used to display.
    private ItemViewModel current;

    // EFFECTS: builds a reusable item card; onRemove is called for the shown item
    public ItemCell(Consumer<ItemViewModel> onRemove) {
        name.getStyleClass().add("item-name");
        description.getStyleClass().add("item-description");
        description.setMaxWidth(360);

        stars.setEditable(true);
        stars.setOnRate(value -> {
            if (current != null) {
                current.setRating(value);
            }
        });

        MenuItem removeItem = new MenuItem("Remove item");
        removeItem.setOnAction(event -> {
            if (current != null) {
                onRemove.accept(current);
            }
        });
        MenuButton menu = new MenuButton("⋯");
        menu.getStyleClass().add("overflow-menu");
        menu.getItems().add(removeItem);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox text = new VBox(2, name, description);
        text.setAlignment(Pos.CENTER_LEFT);

        root.getStyleClass().add("item-cell");
        root.setAlignment(Pos.CENTER_LEFT);
        root.setSpacing(12);
        root.getChildren().addAll(text, spacer, stars, menu);
    }

    // MODIFIES: this
    // EFFECTS: points the cell at a new item, or blanks it when empty
    @Override
    protected void updateItem(ItemViewModel item, boolean empty) {
        super.updateItem(item, empty);
        current = empty ? null : item;

        if (empty || item == null) {
            setText(null);
            setGraphic(null);
            return;
        }

        name.setText(item.getName());
        String text = item.getDescription();
        boolean hasDescription = text != null && !text.isEmpty();
        description.setText(hasDescription ? text : "No description");
        description.setVisible(true);
        description.setManaged(true);
        stars.setValue(item.getRating());

        setText(null);
        setGraphic(root);
    }
}
