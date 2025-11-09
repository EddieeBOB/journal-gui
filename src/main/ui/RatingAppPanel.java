package ui;

import javax.swing.*;
import java.awt.*;
import model.*;
import persistence.*;
import java.util.*;

//Creates RatingApp UI that is translated from RatingApp
public class RatingAppPanel extends JFrame {

    //RatingApp components
    private static final String JSON_ADDRESS = "./data/RatingList.json";
    private RatingList list;
    private JsonReader reader;
    private JsonWriter writer;

    //GUI components
    private JList<Category> categoryList;
    private JList<Item> itemList;
    
    public static void main(String[] args) { 
        new RatingAppPanel();
    }

    private RatingAppPanel() { 
        super("Rating List");

        //Initalize RatingApp components
        list = new RatingList();
        reader = new JsonReader(JSON_ADDRESS);
        writer = new JsonWriter(JSON_ADDRESS);

        //Initalize GUI components
        categoryList = new JList<>();
        itemList = new JList<>();

        buildUI();
    }

    private void buildUI() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1100, 720);
        
        JPanel root = new JPanel(new BorderLayout());

        addRatingListPanel();
    }

    private void addRatingListPanel() { 
        //stub
        addCategoryPanel();
    }

    private void addCategoryPanel() { 
        //stub
        addItemList();
    }

    private void addItemList() { 
        //stub
    }

    private void createDetailsPanel() { 
        //stub
    }

    private void addCategory() { 
        //stub
    }

    private void removeCategory() {
        //stub
    }

    private void addItem() { 
        //stub
    }

    private void removeItem() { 
        //stub
    }

    private void increaseRating() { 
        //stub
    }

    private void decreaseRating() { 
        //stub
    }

    private void save() {
        //stub
    }

    private void load() { 
        //stub
    }
}
