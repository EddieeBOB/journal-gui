package persistence;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import java.io.IOException;
import org.junit.Test;
import model.*;
import netscape.javascript.JSException;

public class JsonWriterTest {

    @Test
    public void testWriterInvalidFile(){
        try{
            JsonWriter writer = new JsonWriter("./data/my\0illegal:filename.json");
            writer.open();
            fail("IOException");
        } catch (IOException e){
            //pass
        }
    }

    @Test
    public void testWriterEmptyRatingList(){
        try{
            RatingList expected = new RatingList();
            JsonWriter writer = new JsonWriter("./data/testWriterEmptyRatingList");
            writer.open();
            writer.writer(expected);
            wrtier.close();

            JsonReader reader = new JsonReader("./data/testWriterEmptyRatingList");
            RatingList rl = reader.read();
            assertEquals(expected, rl);
            assertEquals(0, rl.getCategories().size());
        } catch (IOException e){
            fail("Expection should not have been thrown");
        }
    }

    @Test
    public void testWriterNormal(){
        try{
            RatingList expected = new RatingList();
            Category c = new Category("Books");
            Item i = new Item("Book1", 2);
            c.addItem(i);
            expected.addCategory(c);

            JsonWriter writer = new JsonWriter("./data/testWriterNormal");
            writer.open();
            writer.write(expected);
            writer.close();

            JsonReader reader = new JsonReader("./data/testWriterNromal");
            RatingList rl = reader.read();
            assertEquals(expected, rl);
            assertEquals(1, rl.getCategories().size());
            assertEquals(1, rl.getCategories().get(0).getItemsCount());
            assertEquals("Books", rl.getCategories().get(0).getName());
        } catch (IOException e) {
            fail("Expection should not have been thrown");
        }
    }

}