package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class RatingListTests {

    private RatingList list;
    private Category cat1;
    private Category cat2;

    @BeforeEach
    void runBefore() {
        list = new RatingList();
        cat1 = new Category("cat1", "test of cat1");
        cat2 = new Category("cat2", "test of cat2");
    }

    @Test
    void testConstructor() {
        assertTrue(list.getCategories().isEmpty());
    }

    @Test
    void testAddCategory() {
        list.addCategory(cat1);
        assertEquals(1, list.getCategories().size());
        assertTrue(list.getCategories().contains(cat1));
    }

    @Test
    void testAddMultipleCateogries() {
        list.addCategory(cat1);
        list.addCategory(cat2);

        assertEquals(2, list.getCategories().size());
        assertTrue(list.getCategories().contains(cat1));
        assertTrue(list.getCategories().contains(cat2));
    }

    @Test
    void testFindCategorySuccess() {
        list.addCategory(cat1);
        list.addCategory(cat2);

        Category temp = list.findCategoryByName("cat1");
        assertTrue(temp != null);
        assertEquals("cat1", temp.getName());

        temp = list.findCategoryByName("cat2");
        assertTrue(temp != null);
        assertEquals("cat2", temp.getName());
    }

    @Test
    void testFindCategoryNotFound() {
        list.addCategory(cat1);
        assertNull(list.findCategoryByName("BOB"));
    }

    @Test
    void testRemoveCategory() {
        list.addCategory(cat1);
        list.addCategory(cat2);

        assertTrue(list.removeCategory("cat1"));
        assertEquals(1, list.getCategories().size());
        assertFalse(list.getCategories().contains(cat1));
        assertTrue(list.getCategories().contains(cat2));
    }

    @Test
    void testRemoveCategoryNotFound() {
        list.addCategory(cat1);
        assertFalse(list.removeCategory("BOB"));
        assertTrue(list.getCategories().contains(cat1));
    }

}
