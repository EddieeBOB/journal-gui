package ui.view;

import java.util.function.Consumer;
import javafx.beans.binding.Bindings;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import model.Item;
import ui.viewmodel.CategoryViewModel;
import ui.viewmodel.ItemViewModel;

// Shows the selected category: its name, description, average rating and items.
public class CategoryDetailPane extends VBox {

    private final Label title = new Label();
    private final Label description = new Label();
    private final StarRatingControl averageStars = new StarRatingControl(22);
    private final Label statsLabel = new Label();
    private final ListView<ItemViewModel> itemList = new ListView<>();
    private final InlineAddForm addItemForm;
    private final VBox content = new VBox();
    private final Label emptyState = new Label("Select a category, or create one to get started.");
    private final Consumer<String> toast;

    private CategoryViewModel current;

    // EFFECTS: builds the detail pane; onRemoveCategory is invoked when the user
    //          confirms removing the category being shown
    public CategoryDetailPane(Consumer<String> toast, Consumer<CategoryViewModel> onRemoveCategory) {
        this.toast = toast;

        getStyleClass().add("detail-pane");
        setSpacing(0);

        title.getStyleClass().add("detail-title");
        description.getStyleClass().add("detail-description");
        description.setWrapText(true);
        statsLabel.getStyleClass().add("detail-stats");
        emptyState.getStyleClass().add("empty-state");

        addItemForm = new InlineAddForm("Item name", "Add item", true, this::addItem);

        content.setSpacing(16);
        content.getChildren().addAll(
                buildHeader(onRemoveCategory),
                description,
                buildStatsRow(),
                buildItemsSection());
        VBox.setVgrow(content, Priority.ALWAYS);

        emptyState.setMaxWidth(Double.MAX_VALUE);
        emptyState.setAlignment(Pos.CENTER);
        getChildren().addAll(content, emptyState);
        VBox.setVgrow(emptyState, Priority.ALWAYS);

        show(null);
    }

    // EFFECTS: returns the title row with its overflow menu of destructive actions
    private HBox buildHeader(Consumer<CategoryViewModel> onRemoveCategory) {
        MenuItem clear = new MenuItem("Clear all items");
        clear.setOnAction(event -> clearItems());

        MenuItem remove = new MenuItem("Remove category");
        remove.setOnAction(event -> {
            if (current != null && Dialogs.confirm(getScene().getWindow(), "Remove category",
                    "Remove \"" + current.getName() + "\" and all of its items?")) {
                CategoryViewModel removed = current;
                onRemoveCategory.accept(removed);
                toast.accept("Removed " + removed.getName());
            }
        });

        MenuButton menu = new MenuButton("⋯");
        menu.getStyleClass().add("overflow-menu");
        menu.getItems().addAll(clear, remove);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(12, title, spacer, menu);
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    // EFFECTS: returns the average rating row
    private HBox buildStatsRow() {
        averageStars.setEditable(false);
        HBox row = new HBox(10, averageStars, statsLabel);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("stats-row");
        return row;
    }

    // EFFECTS: returns the item list plus its add control and inline form
    private VBox buildItemsSection() {
        itemList.setCellFactory(view -> new ItemCell(this::removeItem));
        itemList.getStyleClass().add("item-list");
        itemList.setPlaceholder(new Label("No items yet. Add the first one below."));
        VBox.setVgrow(itemList, Priority.ALWAYS);

        Button addButton = new Button("+  Add item");
        addButton.getStyleClass().add("ghost-button");
        addButton.setOnAction(event -> addItemForm.toggle());

        VBox section = new VBox(10, itemList, addItemForm, addButton);
        VBox.setVgrow(section, Priority.ALWAYS);
        return section;
    }

    // MODIFIES: this
    // EFFECTS: points the pane at a category, or shows the empty state for null
    public void show(CategoryViewModel category) {
        unbindCurrent();
        current = category;
        addItemForm.collapse();

        boolean hasCategory = category != null;
        content.setVisible(hasCategory);
        content.setManaged(hasCategory);
        emptyState.setVisible(!hasCategory);
        emptyState.setManaged(!hasCategory);

        if (!hasCategory) {
            return;
        }

        title.setText(category.getName());
        String text = category.getDescription();
        description.setText(text == null || text.isEmpty() ? "No description" : text);
        itemList.setItems(category.getItems());
        averageStars.valueProperty().bind(category.averageRatingProperty());
        statsLabel.textProperty().bind(Bindings.createStringBinding(
                () -> formatStats(category), category.averageRatingProperty(),
                category.itemCountProperty()));
    }

    // EFFECTS: returns the average and item count as display text
    private String formatStats(CategoryViewModel category) {
        int count = category.itemCountProperty().get();
        if (count == 0) {
            return "No ratings yet";
        }
        return String.format("%.1f / 5  ·  %d item%s", category.getAverageRating(), count,
                count == 1 ? "" : "s");
    }

    // MODIFIES: this
    // EFFECTS: releases bindings to the previously shown category
    private void unbindCurrent() {
        averageStars.valueProperty().unbind();
        statsLabel.textProperty().unbind();
        statsLabel.setText("");
        itemList.setItems(javafx.collections.FXCollections.observableArrayList());
    }

    // MODIFIES: this
    // EFFECTS: adds an item to the shown category
    private void addItem(String name, String descriptionText, int rating) {
        if (current == null) {
            return;
        }
        Item item = descriptionText.isEmpty() ? new Item(name, rating)
                : new Item(name, descriptionText, rating);
        current.addItem(item);
        toast.accept("Added " + name);
    }

    // MODIFIES: this
    // EFFECTS: confirms, then removes the item from the shown category
    private void removeItem(ItemViewModel item) {
        if (current == null) {
            return;
        }
        if (Dialogs.confirm(getScene().getWindow(), "Remove item",
                "Remove \"" + item.getName() + "\"?")) {
            current.removeItem(item);
            toast.accept("Removed " + item.getName());
        }
    }

    // MODIFIES: this
    // EFFECTS: confirms, then removes every item from the shown category
    private void clearItems() {
        if (current == null || current.getItems().isEmpty()) {
            return;
        }
        if (Dialogs.confirm(getScene().getWindow(), "Clear items",
                "Remove all " + current.getItems().size() + " items from \""
                        + current.getName() + "\"?")) {
            current.clearItems();
            toast.accept("Cleared all items");
        }
    }
}
