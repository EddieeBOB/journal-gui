package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ItemTests {

    private Item item;

    @BeforeEach
    void runBefore() {
        item = new Item("test1", "this is a test1", 1);
    }

    @Test
    void testConstructorNoDescription() {
        item = new Item("test2", 1);
        assertEquals("test2", item.getName());
        assertEquals(1, item.getRating());
    }

    @Test
    void testConstructor() {
        assertEquals("test1", item.getName());
        assertEquals("this is a test1", item.getDescription());
        assertEquals(1, item.getRating());
    }

    @Test
    void testSetterAndGetters() {
        item.setName("name");
        item.setDescription("description");
        item.setRating(5);

        assertEquals("name", item.getName());
        assertEquals("description", item.getDescription());
        assertEquals(5, item.getRating());
    }

    @Test
    void testIncreaseRatingNormal() {
        item.setRating(3);
        item.increaseRating();
        assertEquals(4, item.getRating());
    }

    @Test
    void testIncreaseRatingMax() {
        item.setRating(5);
        item.increaseRating();
        assertEquals(5, item.getRating());
    }

    @Test
    void testDecreaseRatingNormal() {
        item.setRating(4);
        item.decreaseRating();
        assertEquals(3, item.getRating());
    }

    @Test
    void testDecreaseRatingAtMin() {
        item.setRating(0);
        item.decreaseRating();
        assertEquals(0, item.getRating());
    }

    @Test
    void testResetRating() {
        item.setRating(4);
        item.resetRating();
        assertEquals(0, item.getRating());
    }

    @Test
    void testToString() {
        assertEquals("test1", item.toString());
    }
}
