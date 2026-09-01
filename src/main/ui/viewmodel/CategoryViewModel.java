package ui.viewmodel;

import javafx.beans.Observable;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import model.Category;
import model.Item;

// Mirrors a Category as an observable list of ItemViewModels, with an average
// rating that stays in step with both list changes and rating changes.
public class CategoryViewModel {

    private final Category category;
    private final StringProperty name;
    private final StringProperty description;
    private final ObservableList<ItemViewModel> items;
    private final ReadOnlyDoubleWrapper averageRating = new ReadOnlyDoubleWrapper();
    private final ReadOnlyIntegerWrapper itemCount = new ReadOnlyIntegerWrapper();

    // EFFECTS: creates a view model wrapping the given category and its items
    public CategoryViewModel(Category category) {
        this.category = category;
        this.name = new SimpleStringProperty(category.getName());
        this.description = new SimpleStringProperty(category.getDescription());

        // The extractor is what makes the list fire an update when an item's rating
        // changes. Without it the average would only refresh on add/remove.
        this.items = FXCollections.observableArrayList(
                itemViewModel -> new Observable[] { itemViewModel.ratingProperty() });

        for (Item item : category.getListsOfItems()) {
            items.add(new ItemViewModel(item));
        }

        name.addListener((obs, old, value) -> category.setName(value));
        description.addListener((obs, old, value) -> category.setDescription(value));
        items.addListener((ListChangeListener<ItemViewModel>) change -> refreshStats());
        refreshStats();
    }

    // MODIFIES: this
    // EFFECTS: adds the item to the underlying category and to the observable list
    public ItemViewModel addItem(Item item) {
        category.addItem(item);
        ItemViewModel itemViewModel = new ItemViewModel(item);
        items.add(itemViewModel);
        return itemViewModel;
    }

    // MODIFIES: this
    // EFFECTS: removes the item from the underlying category and the observable list
    public void removeItem(ItemViewModel itemViewModel) {
        category.removeItem(itemViewModel.getItem());
        items.remove(itemViewModel);
    }

    // MODIFIES: this
    // EFFECTS: removes every item from the category and the observable list
    public void clearItems() {
        category.clearItems();
        items.clear();
    }

    // MODIFIES: this
    // EFFECTS: recomputes item count and average rating
    private void refreshStats() {
        itemCount.set(items.size());
        averageRating.set(computeAverage());
    }

    // EFFECTS: mean of the item ratings rounded to one decimal place, 0 when empty.
    //          Computed from the view models rather than delegating to
    //          Category.getAverageRating() for two reasons. That method divides by
    //          size and returns NaN on an empty category. More subtly, JavaFX fires
    //          invalidation listeners before change listeners: the list extractor
    //          notifies us via the former, while ItemViewModel writes a rating
    //          through to the model via the latter. When this runs, the property
    //          already holds the new rating but the model does not yet.
    private double computeAverage() {
        if (items.isEmpty()) {
            return 0.0;
        }
        double total = 0;
        for (ItemViewModel itemViewModel : items) {
            total += itemViewModel.getRating();
        }
        return Math.round(total / items.size() * 10.0) / 10.0;
    }

    public Category getCategory() {
        return category;
    }

    public ObservableList<ItemViewModel> getItems() {
        return items;
    }

    public StringProperty nameProperty() {
        return name;
    }

    public String getName() {
        return name.get();
    }

    public StringProperty descriptionProperty() {
        return description;
    }

    public String getDescription() {
        return description.get();
    }

    public ReadOnlyDoubleProperty averageRatingProperty() {
        return averageRating.getReadOnlyProperty();
    }

    public double getAverageRating() {
        return averageRating.get();
    }

    public ReadOnlyIntegerProperty itemCountProperty() {
        return itemCount.getReadOnlyProperty();
    }

    @Override
    public String toString() {
        return getName();
    }
}
