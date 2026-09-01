package ui.viewmodel;

import model.Category;
import model.Item;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Tests for CategoryViewModel, which mirrors a Category as an observable list
// of ItemViewModels plus a live average-rating binding.
public class CategoryViewModelTest {

    private Category category;
    private CategoryViewModel viewModel;

    @BeforeEach
    void setUp() {
        category = new Category("Games", "Stuff I played");
        category.addItem(new Item("Hollow Knight", 2));
        category.addItem(new Item("Outer Wilds", 4));
        viewModel = new CategoryViewModel(category);
    }

    @Test
    void itemsMirrorTheCategoryAtConstruction() {
        assertEquals(2, viewModel.getItems().size());
        assertEquals("Hollow Knight", viewModel.getItems().get(0).getName());
        assertEquals("Outer Wilds", viewModel.getItems().get(1).getName());
    }

    @Test
    void namePropertyWritesThroughToCategory() {
        viewModel.nameProperty().set("Video Games");
        assertEquals("Video Games", category.getName());
    }

    @Test
    void addItemAddsToBothModelAndObservableList() {
        viewModel.addItem(new Item("Silksong", 5));

        assertEquals(3, viewModel.getItems().size());
        assertEquals(3, category.getItemsCount());
        assertTrue(category.hasItem("Silksong"));
    }

    @Test
    void removeItemRemovesFromBothModelAndObservableList() {
        ItemViewModel first = viewModel.getItems().get(0);

        viewModel.removeItem(first);

        assertEquals(1, viewModel.getItems().size());
        assertEquals(1, category.getItemsCount());
        assertFalse(category.hasItem("Hollow Knight"));
    }

    @Test
    void clearItemsEmptiesBothModelAndObservableList() {
        viewModel.clearItems();

        assertTrue(viewModel.getItems().isEmpty());
        assertEquals(0, category.getItemsCount());
    }

    @Test
    void averageRatingReflectsCurrentItems() {
        assertEquals(3.0, viewModel.getAverageRating(), 0.001);
    }

    // The reason the backing list needs an extractor: without one, mutating an
    // item's rating fires no list change and the average silently goes stale.
    @Test
    void averageRatingRecomputesWhenAnItemRatingChanges() {
        viewModel.getItems().get(0).setRating(4);

        assertEquals(4.0, viewModel.getAverageRating(), 0.001);
    }

    @Test
    void averageRatingRecomputesWhenAnItemIsAdded() {
        viewModel.addItem(new Item("Silksong", 5));

        assertEquals(3.7, viewModel.getAverageRating(), 0.001);
    }

    // Category.getAverageRating() divides by size and returns NaN when empty,
    // so the view model has to guard the empty case.
    @Test
    void averageRatingIsZeroWhenThereAreNoItems() {
        viewModel.clearItems();

        assertEquals(0.0, viewModel.getAverageRating(), 0.001);
        assertFalse(Double.isNaN(viewModel.getAverageRating()));
    }

    @Test
    void itemCountTracksTheObservableList() {
        assertEquals(2, viewModel.itemCountProperty().get());

        viewModel.addItem(new Item("Silksong", 5));

        assertEquals(3, viewModel.itemCountProperty().get());
    }
}
