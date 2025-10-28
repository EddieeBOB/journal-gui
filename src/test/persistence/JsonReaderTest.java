package persistence;

import model.*;
import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import org.junit.Test;
import org.junit.experimental.categories.Categories;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.io.IOException;

//Inspired from https://github.students.cs.ubc.ca/CPSC210/JsonSerializationDemo.git
public class JsonReaderTest {

    @Test
    public void testReaderFileNotFound() {
        JsonReader reader = new JsonReader("./data/NoSuchFile.json");
        try {
            RatingList list = reader.read();
            fail("IOException expected");
        } catch (IOException e) {
            // pass
        }
    }

    @Test
    public void testReaderEmptyList() {
        JsonReader reader = new JsonReader("./data/testReaderEmptyRatingList.json");
        try {
            RatingList list = reader.read();
            assertTrue(list.getCategories().isEmpty());
        } catch (IOException e) {
            fail("Couldn't read from file");
        }
    }

    @Test
    public void testReaderNormal() {
        JsonReader reader = new JsonReader("./data/testReaderNormal.json");
        try {
            RatingList list = reader.read();
            assertEquals(2, list.getCategories().size());

            // Test first category
            Category books = list.getCategories().get(0);
            assertEquals("Books", books.getName());
            assertEquals("this is books", books.getDescription());
            assertEquals(2, books.getListsOfItems().size());

            // Test items in first category
            Item book1 = books.getListsOfItems().get(0);
            assertEquals("Book 1", book1.getName());
            assertEquals("this is book1", book1.getDescription());
            assertEquals(1, book1.getRating());

            Item book2 = books.getListsOfItems().get(1);
            assertEquals("Book 2", book2.getName());
            assertEquals("this is book2", book2.getDescription());
            assertEquals(2, book2.getRating());

            // Test second category
            Category movies = list.getCategories().get(1);
            assertEquals("Movies", movies.getName());
            assertEquals("this is movies", movies.getDescription());
            assertEquals(2, movies.getListsOfItems().size());
        } catch (IOException e) {
            fail("Couldn't read from file");
        }
    }
}
