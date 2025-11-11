package ui;

import javax.swing.*;
import javax.swing.border.Border;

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

    private JLabel categoryTitleLabel;
    private JTextArea categoryDescriptionArea;
    private JLabel statsLabel;
    private JTextArea itemDetailsArea;

    //GUI Buttons
    private JButton removeCategoryButton;
    private JButton addCategoryButton;
    private JButton addItemButton;
    private JButton removeItemButton;
    private JButton increaseRatingButton;
    private JButton decreaseRatingButton;
    private JButton resetRatingButton;
    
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

        categoryTitleLabel = new JLabel("Select a category");
        categoryDescriptionArea = new JTextArea();
        statsLabel = new JLabel("Average rating: N/A");
        itemDetailsArea = new JTextArea();

        removeCategoryButton = new JButton("Remove Category");
        addItemButton = new JButton("Add Item");
        removeItemButton = new JButton("Remove Item");
        increaseRatingButton = new JButton("Increase Rating");
        decreaseRatingButton = new JButton("Decrease Rating");
        resetRatingButton = new JButton("Reset Rating");

        buildUI();

        setVisible(true);
    }

    private void buildUI() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1100, 720);
        
        //The content pane of the app
        JPanel content = new JPanel(new BorderLayout());
        content.add(createTitle(), BorderLayout.NORTH);
        content.add(createSplitPane(), BorderLayout.CENTER);
        setContentPane(content);
    }

    private JComponent createTitle() {
        JLabel title = new JLabel("Rating App");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22));

        JPanel panel = new JPanel();
        panel.add(title, BorderLayout.CENTER);
        return panel;
    }

    private  JComponent createSplitPane() { 
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, addRightPanel(), addLeftPanel());
        splitPane.setDividerLocation(0.32);      
        return splitPane; 
    }

    private JComponent addRightPanel() { 
        JPanel panel = new JPanel(new BorderLayout(500, 10));
        //Inner and Outer Border
        Border outer = BorderFactory.createTitledBorder("Categories");
        Border inner = BorderFactory.createEmptyBorder(10, 10, 10, 10); //Padding
        panel.setBorder(BorderFactory.createCompoundBorder(outer, inner));

        panel.add(new JScrollPane(categoryList), BorderLayout.CENTER);

        JButton addCategoryButton = new JButton("Add Category");
        JButton saveButton = new JButton("Save to File");
        JButton loadButton = new JButton("Load from File");
        
        JPanel buttons = new JPanel(new GridLayout(0, 1, 10, 10));
        buttons.add(addCategoryButton);
        buttons.add(removeCategoryButton);
        buttons.add(saveButton);
        buttons.add(loadButton);
        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    private JComponent addLeftPanel() { 
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(addCategoryDetails(), BorderLayout.NORTH);
        //panel.add(addItemsPanel(), BorderLayout.CENTER);
        return panel;
    }

    private JComponent addCategoryDetails() { 
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Cateogory Details"));

        categoryTitleLabel.setFont(categoryTitleLabel.getFont().deriveFont(Font.BOLD, 16));
        panel.add(categoryTitleLabel, BorderLayout.NORTH);
        
        categoryDescriptionArea.setRows(5);
        categoryDescriptionArea.setEditable(false);

        panel.add(categoryDescriptionArea, BorderLayout.CENTER);

        statsLabel.setFont(statsLabel.getFont().deriveFont(Font.PLAIN, 14));
        panel.add(statsLabel, BorderLayout.SOUTH);

        return panel;
    }

    // private JComponent addItemsPanel() { 

    // }

    private JComponent addDetailsPanel() { 
        return new JPanel();
    }

    // private void addCategory() { 
    //     //stub
    // }

    // private void removeCategory() {
    //     //stub
    // }

    // private void removeItem() { 
    //     //stub
    // }

    // private void increaseRating() { 
    //     //stub
    // }

    // private void decreaseRating() { 
    //     //stub
    // }

    // private void save() {
    //     //stub
    // }

    // private void load() { 
    //     //stub
    // }
}
