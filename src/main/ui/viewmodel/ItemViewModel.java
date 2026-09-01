package ui.viewmodel;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import model.Item;

// Wraps an Item in JavaFX properties so views can bind to it.
// Exists so that javafx types stay out of the model package.
public class ItemViewModel {

    public static final int MIN_RATING = 0;
    public static final int MAX_RATING = 5;

    private final Item item;
    private final StringProperty name;
    private final StringProperty description;
    private final IntegerProperty rating;

    // EFFECTS: creates a view model reflecting the given item, writing any
    //          property change back through to it
    public ItemViewModel(Item item) {
        this.item = item;
        this.name = new SimpleStringProperty(item.getName());
        this.description = new SimpleStringProperty(item.getDescription());
        this.rating = new SimpleIntegerProperty(clamp(item.getRating()));

        name.addListener((obs, old, value) -> item.setName(value));
        description.addListener((obs, old, value) -> item.setDescription(value));
        rating.addListener((obs, old, value) -> onRatingChanged(value.intValue()));
    }

    // MODIFIES: this
    // EFFECTS: clamps an out-of-range rating back into 0..5, otherwise writes it
    //          through to the wrapped item
    private void onRatingChanged(int value) {
        int clamped = clamp(value);
        if (clamped != value) {
            // Re-enters this listener with the clamped value, which then writes through.
            rating.set(clamped);
            return;
        }
        item.setRating(clamped);
    }

    // EFFECTS: returns value constrained to 0..5
    private static int clamp(int value) {
        return Math.max(MIN_RATING, Math.min(MAX_RATING, value));
    }

    public Item getItem() {
        return item;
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

    public IntegerProperty ratingProperty() {
        return rating;
    }

    public int getRating() {
        return rating.get();
    }

    public void setRating(int value) {
        rating.set(value);
    }

    @Override
    public String toString() {
        return getName();
    }
}
