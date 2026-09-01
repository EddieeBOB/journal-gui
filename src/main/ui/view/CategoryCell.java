package ui.view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import ui.viewmodel.CategoryViewModel;

// Renders a category in the sidebar as a name with its item count.
public class CategoryCell extends ListCell<CategoryViewModel> {

    private final Label name = new Label();
    private final Label count = new Label();
    private final HBox root = new HBox();

    public CategoryCell() {
        name.getStyleClass().add("category-name");
        count.getStyleClass().add("count-badge");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        root.getStyleClass().add("category-cell");
        root.setAlignment(Pos.CENTER_LEFT);
        root.setSpacing(8);
        root.getChildren().addAll(new VBox(name), spacer, count);
    }

    // MODIFIES: this
    // EFFECTS: shows the category's name and item count, or nothing when empty.
    //          Called again whenever the list fires an update, which is why
    //          RatingListViewModel puts an extractor on the categories list.
    @Override
    protected void updateItem(CategoryViewModel category, boolean empty) {
        super.updateItem(category, empty);
        if (empty || category == null) {
            setText(null);
            setGraphic(null);
            return;
        }
        name.setText(category.getName());
        count.setText(String.valueOf(category.itemCountProperty().get()));
        setText(null);
        setGraphic(root);
    }
}
