package ui;

import javax.swing.*;
import javax.swing.border.Border;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import model.*;
import persistence.*;
import java.util.*;

//Creates RatingApp UI that is translated from RatingApp
public class RatingAppPanel extends JFrame {

    // RatingApp components
    private static final String JSON_ADDRESS = "./data/RatingList.json";
    private RatingList list;
    private JsonReader reader;
    private JsonWriter writer;

    // GUI components
    private DefaultListModel categoryListModel;
    private JList<Category> categoryList;

    private DefaultListModel itemListModel;
    private JList<Item> itemList;

    private JLabel categoryTitleLabel;
    private JTextArea categoryDescriptionArea;
    private JLabel statsLabel;
    private JTextArea itemDetailsArea;

    // GUI Buttons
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

        // Initalize RatingApp components
        list = new RatingList();
        reader = new JsonReader(JSON_ADDRESS);
        writer = new JsonWriter(JSON_ADDRESS);

        // Initalize GUI components
        categoryListModel = new DefaultListModel<>();
        categoryList = new JList<>(categoryListModel);

        itemListModel = new DefaultListModel<>();
        itemList = new JList<>(itemListModel);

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

        // The content pane of the app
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

    private JComponent createSplitPane() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, addRightPanel(), addLeftPanel());
        splitPane.setDividerLocation(0.32);
        return splitPane;
    }

    private JComponent addRightPanel() {
        JPanel panel = new JPanel(new BorderLayout(500, 10));
        // Inner and Outer Border
        Border outer = BorderFactory.createTitledBorder("Categories");
        Border inner = BorderFactory.createEmptyBorder(10, 10, 10, 10); // Padding
        panel.setBorder(BorderFactory.createCompoundBorder(outer, inner));

        panel.add(new JScrollPane(categoryList), BorderLayout.CENTER);

        JButton addCategoryButton = new JButton("Add Category");
        JButton saveButton = new JButton("Save to File");
        JButton loadButton = new JButton("Load from File");
        removeCategoryButton.setEnabled(false);

        // Adds ActionListner
        addCategoryButton.addActionListener(new AddCategoryHandler());
        removeCategoryButton.addActionListener(new RemoveCategoryHandler());

        JPanel buttons = new JPanel(new GridLayout(4, 1, 10, 10));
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
        panel.add(addItemsPanel(), BorderLayout.CENTER);
        return panel;
    }

    private JComponent addCategoryDetails() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Cateogory Details"));

        categoryTitleLabel.setFont(categoryTitleLabel.getFont().deriveFont(Font.BOLD, 16));
        panel.add(categoryTitleLabel, BorderLayout.NORTH);

        categoryDescriptionArea.setRows(5);
        categoryDescriptionArea.setEditable(false);
        categoryDescriptionArea.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        panel.add(categoryDescriptionArea, BorderLayout.CENTER);

        statsLabel.setFont(statsLabel.getFont().deriveFont(Font.PLAIN, 14));
        panel.add(statsLabel, BorderLayout.SOUTH);

        return panel;
    }

    private JComponent addItemsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Items"));

        panel.add(new JScrollPane(itemList), BorderLayout.CENTER);

        panel.add(addItemButtonsPanel(), BorderLayout.EAST);
        setUpItemDetailsPanel();
        panel.add(itemDetailsArea, BorderLayout.SOUTH);

        return panel;
    }

    private void setUpItemDetailsPanel() {
        itemDetailsArea.setRows(5);
        itemDetailsArea.setEditable(false);
        itemDetailsArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        itemDetailsArea.setText("Select an item to see its details.");
    }

    private JComponent addItemButtonsPanel() {
        JPanel controls = new JPanel(new GridLayout(5, 1, 5, 5));

        addItemButton.setEnabled(false);
        controls.add(addItemButton);

        removeItemButton.setEnabled(false);
        controls.add(removeItemButton);

        increaseRatingButton.setEnabled(false);
        controls.add(increaseRatingButton);

        decreaseRatingButton.setEnabled(false);
        controls.add(decreaseRatingButton);

        resetRatingButton.setEnabled(false);
        controls.add(resetRatingButton);

        return controls;

    }

    private int buildAddCategoryPanel(JTextField nameField, JTextArea descriptionField) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.add(new JLabel("Name:"), BorderLayout.NORTH);
        panel.add(nameField, BorderLayout.CENTER);

        JPanel descriptionArea = new JPanel(new BorderLayout(10, 10));
        descriptionArea.add(new JLabel("Description"), BorderLayout.NORTH);
        descriptionArea.add(descriptionField);

        panel.add(descriptionArea, BorderLayout.SOUTH);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add Category", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        return result;
    }

    protected void addCategoryPanel() {
        JTextField nameField = new JTextField();
        JTextArea descriptionField = new JTextArea(5, 10);
        int result = buildAddCategoryPanel(nameField, descriptionField);

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Category name cannot be empty.", "Input Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            String description = descriptionField.getText().trim();

            Category c;
            if (description.isEmpty()) {
                c = new Category(name);
            } else {
                c = new Category(name, description);
            }

            list.addCategory(c);
            categoryListModel.addElement(c);
            categoryList.setSelectedValue(c, true);
            removeCategoryButton.setEnabled(true);
        }

    }

    private void removeCategory() {
        Category category = categoryList.getSelectedValue();
        if (category == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Remove category " + category.getName() + " ?",
                "Remove category", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            list.removeCategory(category.getName());
            categoryListModel.removeElement(category);
            if (!categoryListModel.isEmpty()) {
                categoryList.setSelectedIndex(0);
            } else {
                updateCategory(null);
            }
        }
    }

    private void updateCategory(Category c) {
        // Resets everything back to beginning
        if (c == null) {
            resetCategory();
        }
        
        // Uses category to change description areas and other stuff
        categoryTitleLabel.setText(c.getName());
        String description = c.getDescription();

        if (description.isEmpty()) {
            categoryDescriptionArea.setText("No description.");
        } else {
            categoryDescriptionArea.setText(description);
        }

        updateStatus(c);
        addItemButton.setEnabled(true);
        removeCategoryButton.setEnabled(true);

        itemListModel.clear();
        for (Item item : c.getListsOfItems()) {
            itemListModel.addElement(item);
        }

        if (!itemListModel.isEmpty()) {
            itemList.setSelectedIndex(0);
        } else {
            updateItem();
            updateItemButtons();
        }
    }

    private void resetCategory() {
        categoryTitleLabel.setText("Selects a category");
        categoryDescriptionArea.setText("");
        statsLabel.setText("Average Rating: N/A");
        addItemButton.setEnabled(false);
        removeCategoryButton.setEnabled(false);
    }

    // private void removeItem() {
    // //stub
    // }

    // private void increaseRating() {
    // //stub
    // }

    // private void decreaseRating() {
    // //stub
    // }

    // private void save() {
    // //stub
    // }

    // private void load() {
    // //stub
    // }

    private class AddCategoryHandler implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            addCategoryPanel();
        }
    }

    private class RemoveCategoryHandler implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            removeCategory();
        }
    }
}
