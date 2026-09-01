package ui.viewmodel;

import model.Item;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Tests for ItemViewModel, the JavaFX-property wrapper around Item.
public class ItemViewModelTest {

    private Item item;
    private ItemViewModel viewModel;

    @BeforeEach
    void setUp() {
        item = new Item("Hollow Knight", "Great game", 4);
        viewModel = new ItemViewModel(item);
    }

    @Test
    void propertiesExposeWrappedItemState() {
        assertEquals("Hollow Knight", viewModel.getName());
        assertEquals("Great game", viewModel.descriptionProperty().get());
        assertEquals(4, viewModel.getRating());
    }

    @Test
    void settingRatingWritesThroughToItem() {
        viewModel.setRating(2);
        assertEquals(2, item.getRating());
    }

    @Test
    void settingNameWritesThroughToItem() {
        viewModel.nameProperty().set("Silksong");
        assertEquals("Silksong", item.getName());
    }

    @Test
    void settingDescriptionWritesThroughToItem() {
        viewModel.descriptionProperty().set("Sequel");
        assertEquals("Sequel", item.getDescription());
    }

    @Test
    void ratingAboveFiveIsClampedToFive() {
        viewModel.setRating(9);
        assertEquals(5, viewModel.getRating());
        assertEquals(5, item.getRating());
    }

    @Test
    void ratingBelowZeroIsClampedToZero() {
        viewModel.setRating(-3);
        assertEquals(0, viewModel.getRating());
        assertEquals(0, item.getRating());
    }

    @Test
    void wrappedItemIsAccessible() {
        assertSame(item, viewModel.getItem());
    }
}
