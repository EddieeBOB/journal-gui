package ui.view;

import java.util.function.Consumer;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.Category;
import ui.viewmodel.CategoryViewModel;
import ui.viewmodel.RatingListViewModel;

// The left rail: the list of categories plus an inline form for adding one.
public class CategorySidebar extends VBox {

    private final ListView<CategoryViewModel> list = new ListView<>();
    private final InlineAddForm addForm;
    private final RatingListViewModel viewModel;
    private final Consumer<String> toast;

    // EFFECTS: builds the sidebar over the given rating list view model
    public CategorySidebar(RatingListViewModel viewModel, Consumer<String> toast) {
        this.viewModel = viewModel;
        this.toast = toast;

        getStyleClass().add("sidebar");
        setSpacing(10);

        Label heading = new Label("Categories");
        heading.getStyleClass().add("sidebar-heading");

        list.setItems(viewModel.getCategories());
        list.setCellFactory(view -> new CategoryCell());
        list.getStyleClass().add("category-list");
        list.setPlaceholder(new Label("No categories yet"));
        VBox.setVgrow(list, Priority.ALWAYS);

        addForm = new InlineAddForm("Category name", "Add category", false, this::addCategory);

        Button addButton = new Button("+  New category");
        addButton.getStyleClass().add("ghost-button");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setOnAction(event -> addForm.toggle());

        getChildren().addAll(heading, list, addForm, addButton);
    }

    // MODIFIES: this
    // EFFECTS: creates a category, appends it and selects it
    private void addCategory(String name, String description, int unusedRating) {
        Category category = description.isEmpty() ? new Category(name)
                : new Category(name, description);
        CategoryViewModel added = viewModel.addCategory(category);
        list.getSelectionModel().select(added);
        toast.accept("Added " + name);
    }

    // MODIFIES: this
    // EFFECTS: removes the category and selects a neighbouring one if any remain
    public void removeCategory(CategoryViewModel category) {
        int index = viewModel.getCategories().indexOf(category);
        viewModel.removeCategory(category);
        if (viewModel.getCategories().isEmpty()) {
            list.getSelectionModel().clearSelection();
        } else {
            list.getSelectionModel().select(Math.min(index, viewModel.getCategories().size() - 1));
        }
    }

    // MODIFIES: this
    // EFFECTS: selects the first category, used after loading from file
    public void selectFirst() {
        if (viewModel.getCategories().isEmpty()) {
            list.getSelectionModel().clearSelection();
        } else {
            list.getSelectionModel().selectFirst();
        }
    }

    public ReadOnlyObjectProperty<CategoryViewModel> selectedCategoryProperty() {
        return list.getSelectionModel().selectedItemProperty();
    }
}
