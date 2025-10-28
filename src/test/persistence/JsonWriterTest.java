package persistence;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import java.io.IOException;
import org.junit.Test;
import model.*;
import netscape.javascript.JSException;


//Inspired from https://github.students.cs.ubc.ca/CPSC210/JsonSerializationDemo.git
public class JsonWriterTest {

    @Test
    public void testWriterInvalidFile() {
        try {
            JsonWriter writer = new JsonWriter("./data/my\0illegal:filename.json");
            writer.open();
            fail("IOException");
        } catch (IOException e) {
            // pass
        }
    }

    @Test
    public void testWriterEmptyRatingList() {
        try {
            RatingList expected = new RatingList();
            JsonWriter writer = new JsonWriter("./data/testWriterEmptyRatingList.json");
            writer.open();
            writer.write(expected);
            writer.close();

            JsonReader reader = new JsonReader("./data/testWriterEmptyRatingList.json");
            RatingList rl = reader.read();
            assertEquals(0, rl.getCategories().size());
        } catch (IOException e) {
            fail("Expection should not have been thrown");
        }
    }

    @SuppressWarnings("methodlength")
    @Test
    public void testWriterNormal() {
        try {
            RatingList expected = new RatingList();
            
            // Create first category with items
            Category books = new Category("Books", "this is books");
            books.addItem(new Item("Book 1", "this is book1", 1));
            books.addItem(new Item("Book 2", "this is book2", 2));
            expected.addCategory(books);

            // Create second category with items
            Category movies = new Category("Movies", "this is movies");
            movies.addItem(new Item("Movie 1", "this is movie1", 3));
            movies.addItem(new Item("Movie 2", "this is movie2", 4));
            expected.addCategory(movies);

            // Write to file
            JsonWriter writer = new JsonWriter("./data/testWriterNormal.json");
            writer.open();
            writer.write(expected);
            writer.close();

            // Read it back and verify
            JsonReader reader = new JsonReader("./data/testWriterNormal.json");
            RatingList actual = reader.read();
            
            assertEquals(2, actual.getCategories().size());
            
            // Verify first category
            Category firstCat = actual.getCategories().get(0);
            assertEquals("Books", firstCat.getName());
            assertEquals("this is books", firstCat.getDescription());
            assertEquals(2, firstCat.getListsOfItems().size());
            
            // Verify second category
            Category secondCat = actual.getCategories().get(1);
            assertEquals("Movies", secondCat.getName());
            assertEquals("this is movies", secondCat.getDescription());
            assertEquals(2, secondCat.getListsOfItems().size());
        } catch (IOException e) {
            fail("Exception should not have been thrown");
        }
    }

}