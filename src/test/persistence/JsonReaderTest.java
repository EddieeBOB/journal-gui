package persistence;

import model.*;
import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import org.junit.Test;
import org.junit.experimental.categories.Categories;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.io.IOException;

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

            // check categories by getting it
            // check items by getting it
        } catch (IOException e) {
            fail("Couldn't read from file");
        }
    }
}
