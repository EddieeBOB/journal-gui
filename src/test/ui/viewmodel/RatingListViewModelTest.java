package ui.viewmodel;

import javafx.collections.ListChangeListener;
import model.Category;
import model.Event;
import model.EventLog;
import model.Item;
import model.RatingList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Tests for RatingListViewModel, which mirrors a RatingList and owns save/load.
public class RatingListViewModelTest {

    @TempDir
    Path tempDir;

    private String jsonPath;
    private RatingListViewModel viewModel;

    @BeforeEach
    void setUp() {
        jsonPath = tempDir.resolve("ratings.json").toString();
        viewModel = new RatingListViewModel(jsonPath);
    }

    @Test
    void startsEmpty() {
        assertTrue(viewModel.getCategories().isEmpty());
    }

    @Test
    void addCategoryAddsToBothModelAndObservableList() {
        viewModel.addCategory(new Category("Games", "Stuff I played"));

        assertEquals(1, viewModel.getCategories().size());
        assertEquals("Games", viewModel.getCategories().get(0).getName());
        assertNotNull(viewModel.getRatingList().findCategoryByName("Games"));
    }

    @Test
    void removeCategoryRemovesFromBothModelAndObservableList() {
        CategoryViewModel games = viewModel.addCategory(new Category("Games"));
        viewModel.addCategory(new Category("Films"));

        viewModel.removeCategory(games);

        assertEquals(1, viewModel.getCategories().size());
        assertEquals("Films", viewModel.getCategories().get(0).getName());
        assertNull(viewModel.getRatingList().findCategoryByName("Games"));
    }

    @Test
    void savedStateCanBeLoadedBack() throws IOException {
        CategoryViewModel games = viewModel.addCategory(new Category("Games", "Stuff I played"));
        games.addItem(new Item("Outer Wilds", "Space", 5));
        viewModel.save();

        RatingListViewModel reloaded = new RatingListViewModel(jsonPath);
        reloaded.load();

        assertEquals(1, reloaded.getCategories().size());
        CategoryViewModel loadedCategory = reloaded.getCategories().get(0);
        assertEquals("Games", loadedCategory.getName());
        assertEquals(1, loadedCategory.getItems().size());
        assertEquals("Outer Wilds", loadedCategory.getItems().get(0).getName());
        assertEquals(5, loadedCategory.getItems().get(0).getRating());
    }

    // JsonReader.read() returns a fresh object graph, so load() has to rebuild the
    // whole view model tree rather than reuse the existing wrappers.
    @Test
    void loadReplacesTheExistingViewModelTree() throws IOException {
        viewModel.addCategory(new Category("Games", "Stuff I played"));
        viewModel.save();

        viewModel.addCategory(new Category("Films", "Stale"));
        assertEquals(2, viewModel.getCategories().size());

        viewModel.load();

        assertEquals(1, viewModel.getCategories().size());
        assertEquals("Games", viewModel.getCategories().get(0).getName());
        assertNull(viewModel.getRatingList().findCategoryByName("Films"));
    }

    @Test
    void loadedCategoriesStayLiveForRatingChanges() throws IOException {
        CategoryViewModel games = viewModel.addCategory(new Category("Games"));
        games.addItem(new Item("Outer Wilds", 2));
        games.addItem(new Item("Hollow Knight", 4));
        viewModel.save();
        viewModel.load();

        CategoryViewModel loaded = viewModel.getCategories().get(0);
        assertEquals(3.0, loaded.getAverageRating(), 0.001);

        loaded.getItems().get(0).setRating(4);

        assertEquals(4.0, loaded.getAverageRating(), 0.001);
    }

    // The sidebar renders each category with its item count, so the list has to
    // fire an update when a category changes, not only on add and remove.
    @Test
    void categoriesListFiresUpdateWhenACategoryGainsAnItem() {
        CategoryViewModel games = viewModel.addCategory(new Category("Games"));
        int[] updates = {0};
        viewModel.getCategories().addListener((ListChangeListener<CategoryViewModel>) change -> {
            while (change.next()) {
                if (change.wasUpdated()) {
                    updates[0]++;
                }
            }
        });

        games.addItem(new Item("Outer Wilds", 3));

        // More than one extracted property changes, so the exact count is not the
        // point; what matters is that the list notified at all.
        assertTrue(updates[0] >= 1);
    }

    @Test
    void loadFromMissingFileThrows() {
        RatingListViewModel missing = new RatingListViewModel(tempDir.resolve("nope.json").toString());
        assertThrows(IOException.class, missing::load);
    }

    @Test
    void hasSavedDataIsFalseUntilSomethingIsSaved() {
        assertFalse(viewModel.hasSavedData());

        viewModel.addCategory(new Category("Games"));
        assertFalse(viewModel.hasSavedData());
    }

    @Test
    void hasSavedDataIsTrueAfterSaving() throws IOException {
        viewModel.addCategory(new Category("Games"));
        viewModel.save();

        assertTrue(viewModel.hasSavedData());
        assertTrue(new RatingListViewModel(jsonPath).hasSavedData());
    }

    @Test
    void saveIsRecordedInTheEventLog() throws IOException {
        EventLog.getInstance().clear();

        viewModel.save();

        assertTrue(loggedDescriptions().contains("Rating list saved to " + jsonPath));
    }

    @Test
    void loadIsRecordedInTheEventLog() throws IOException {
        viewModel.save();
        EventLog.getInstance().clear();

        viewModel.load();

        assertTrue(loggedDescriptions().contains("Rating list loaded from " + jsonPath));
    }

    // A load that never completed must not leave an entry claiming it did.
    @Test
    void failedLoadIsNotRecordedInTheEventLog() {
        String missingPath = tempDir.resolve("nope.json").toString();
        RatingListViewModel missing = new RatingListViewModel(missingPath);
        EventLog.getInstance().clear();

        assertThrows(IOException.class, missing::load);

        assertFalse(loggedDescriptions().contains("Rating list loaded from " + missingPath));
    }

    // EFFECTS: returns the descriptions of every event currently in the log
    private List<String> loggedDescriptions() {
        List<String> descriptions = new ArrayList<>();
        for (Event event : EventLog.getInstance()) {
            descriptions.add(event.getDescription());
        }
        return descriptions;
    }
}
