package ui.viewmodel;

import java.io.FileNotFoundException;
import java.io.IOException;
import javafx.beans.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Category;
import model.RatingList;
import persistence.JsonReader;
import persistence.JsonWriter;

// Mirrors a RatingList as an observable list of CategoryViewModels and owns
// reading and writing the JSON file.
public class RatingListViewModel {

    private final String jsonPath;
    private final JsonReader jsonReader;
    private final JsonWriter jsonWriter;
    // The extractor makes the list fire an update when a category is renamed or
    // its items change, so the sidebar can redraw its name, count and average.
    private final ObservableList<CategoryViewModel> categories = FXCollections.observableArrayList(
            categoryViewModel -> new Observable[] {
                categoryViewModel.nameProperty(),
                categoryViewModel.itemCountProperty(),
                categoryViewModel.averageRatingProperty()
            });
    private RatingList ratingList;

    // EFFECTS: creates an empty view model that saves to and loads from jsonPath
    public RatingListViewModel(String jsonPath) {
        this.jsonPath = jsonPath;
        this.jsonReader = new JsonReader(jsonPath);
        this.jsonWriter = new JsonWriter(jsonPath);
        this.ratingList = new RatingList();
    }

    // MODIFIES: this
    // EFFECTS: adds the category to the underlying list and to the observable list
    public CategoryViewModel addCategory(Category category) {
        ratingList.addCategory(category);
        CategoryViewModel categoryViewModel = new CategoryViewModel(category);
        categories.add(categoryViewModel);
        return categoryViewModel;
    }

    // MODIFIES: this
    // EFFECTS: removes the category from the underlying list and the observable list
    public void removeCategory(CategoryViewModel categoryViewModel) {
        ratingList.removeCategory(categoryViewModel.getName());
        categories.remove(categoryViewModel);
    }

    // MODIFIES: the file at jsonPath
    // EFFECTS: writes the current rating list to disk
    public void save() throws FileNotFoundException {
        jsonWriter.open();
        jsonWriter.write(ratingList);
        jsonWriter.close();
    }

    // MODIFIES: this
    // EFFECTS: reads the rating list from disk, replacing the current one
    public void load() throws IOException {
        ratingList = jsonReader.read();
        rebuild();
    }

    // MODIFIES: this
    // EFFECTS: discards the existing view models and rebuilds them from the model.
    //          JsonReader.read() returns a fresh object graph, so the old wrappers
    //          point at objects that are no longer part of the list.
    private void rebuild() {
        categories.clear();
        for (Category category : ratingList.getCategories()) {
            categories.add(new CategoryViewModel(category));
        }
    }

    public RatingList getRatingList() {
        return ratingList;
    }

    public ObservableList<CategoryViewModel> getCategories() {
        return categories;
    }

    public String getJsonPath() {
        return jsonPath;
    }
}
