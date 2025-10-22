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
    void testReaderFileNotFound() {
        JsonReader reader = new JsonReader("./data/NoSuchFile.json");
        try{
            ArrayList<Category> list = reader.read();
            fail("IOException expected");
        } catch (IOException e){
            //pass
        }
    }

    @Test
    void testReaderEmptyList(){
        JsonReader reader = new JsonReader("./data/testEmptyList.json");
        try{
            ArrayList<Category> list = reader.read();
            assertTrue(list.isEmpty());
        } catch (IOException e){
            fail("Couldn't read from file");
        }
    }

    @Test
    void testReaderNormal(){
        JsonReader reader = new JsonReader("./data/testReaderNormal");
        try{
            ArrayList<Category> categories = reader.read();
            assertEquals(2, categories.size());

            //check categories by getting it
            //check items by getting it
        } catch (IOException e){
            fail("Couldn't read from file");
        }
    }
}
