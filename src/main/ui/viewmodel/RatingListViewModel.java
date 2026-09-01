package ui.viewmodel;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import javafx.beans.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Category;
import model.Event;
import model.EventLog;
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

    // EFFECTS: returns true when a previously saved rating list exists at jsonPath
    public boolean hasSavedData() {
        return Files.exists(Paths.get(jsonPath));
    }

    // MODIFIES: the file at jsonPath
    // EFFECTS: writes the current rating list to disk and records it in the event
    //          log. Logged here rather than in the caller so that every route into
    //          a save is recorded exactly once.
    public void save() throws FileNotFoundException {
        jsonWriter.open();
        jsonWriter.write(ratingList);
        jsonWriter.close();
        EventLog.getInstance().logEvent(new Event("Rating list saved to " + jsonPath));
    }

    // MODIFIES: this
    // EFFECTS: reads the rating list from disk, replacing the current one, and
    //          records it in the event log. Logged after the read so a failed load
    //          leaves no entry claiming it succeeded.
    public void load() throws IOException {
        ratingList = jsonReader.read();
        rebuild();
        EventLog.getInstance().logEvent(new Event("Rating list loaded from " + jsonPath));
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
