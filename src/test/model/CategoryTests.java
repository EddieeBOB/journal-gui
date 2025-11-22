package model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CategoryTests {

    private Category testCategory;
    private Item item1;
    private Item item2;

    @BeforeEach
    void runBefore() {
        testCategory = new Category("test", "this is a test category");
        item1 = new Item("item1", "this is item1", 1);
        item2 = new Item("item2", "this is item2", 5);
    }

    @Test
    void testConstructorWithDescription() {
        assertEquals("test", testCategory.getName());
        assertEquals("this is a test category", testCategory.getDescription());
        testCategory = new Category("name");
        assertEquals("name", testCategory.getName());
        assertEquals("", testCategory.getDescription());
    }

    @Test
    void testConstructorWithoutDescription() {
        testCategory = new Category("name");
        assertEquals("name", testCategory.getName());
        assertEquals("", testCategory.getDescription());
    }

    @Test
    void testAddItem() {
        testCategory.addItem(item1);
        assertEquals(1, testCategory.getItemsCount());
        assertTrue(testCategory.getListsOfItems().contains(item1));
    }

    @Test
    void testRemoveItem() {
        testCategory.addItem(item1);
        testCategory.addItem(item2);
        testCategory.removeItem(item1);

        assertEquals(1, testCategory.getItemsCount());
        assertFalse(testCategory.getListsOfItems().contains(item1));
        assertTrue(testCategory.getListsOfItems().contains(item2));
    }

    @Test
    void testFindItemByName() {
        testCategory.addItem(item1);
        testCategory.addItem(item2);

        assertEquals(item2, testCategory.findItemByName("item2"));
        assertNull(testCategory.findItemByName("bob the builder"));
    }

    @Test
    void testHasItem() {
        testCategory.addItem(item1);
        assertTrue(testCategory.hasItem("item1"));
        assertFalse(testCategory.hasItem("bob the builder"));
    }

    @Test
    void testClearItems() {
        testCategory.addItem(item1);
        testCategory.addItem(item2);

        testCategory.clearItems();
        assertEquals(0, testCategory.getItemsCount());
        assertTrue(testCategory.getListsOfItems().isEmpty());
    }

    @Test
    void testGetItemsCount() {
        assertEquals(0, testCategory.getItemsCount());
        testCategory.addItem(item1);
        assertEquals(1, testCategory.getItemsCount());
    }

    @Test
    void testAverageRating() {
        testCategory.addItem(item1);
        testCategory.addItem(item2);

        double avg = ((item1.getRating() + item2.getRating()) / 2.0);
        avg = Math.round(avg * 10.0) / 10.0;
        assertEquals(avg, testCategory.getAverageRating());
    }

    @Test
    void testSetterAndGetters() {
        testCategory.setName("testName");
        assertEquals("testName", testCategory.getName());
        testCategory.setDescription("this is test description 2");
        assertEquals("this is test description 2", testCategory.getDescription());
    }

    @Test
    void testToString() {
        assertEquals("test", testCategory.toString());
    }
}