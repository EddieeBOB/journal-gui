package ui;

import javax.swing.*;
import javax.swing.border.Border;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.io.FileNotFoundException;
import java.io.IOException;

import model.*;
import persistence.*;
import java.util.*;

//Creates RatingApp UI that is translated from RatingApp
public class RatingAppPanel extends JFrame {

    // RatingApp components
    private static final String JSON_ADDRESS = "./data/RatingList.json";
    private RatingList list;
    private JsonReader jsonReader;
    private JsonWriter jsonWriter;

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
        jsonReader = new JsonReader(JSON_ADDRESS);
        jsonWriter = new JsonWriter(JSON_ADDRESS);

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
        addCategoryButton.addActionListener(e -> addCategory());
        removeCategoryButton.addActionListener(e -> removeCategory());
        saveButton.addActionListener(e -> saveToFile());
        loadButton.addActionListener(e -> loadtoFile());
        
        categoryList.addListSelectionListener(new UpdateCategorySelection());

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

        itemList.addListSelectionListener(new UpdateItemSelection());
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
        addItemButton.addActionListener(e -> addItem());

        removeItemButton.setEnabled(false);
        controls.add(removeItemButton);
        removeItemButton.addActionListener(e -> removeItem());

        increaseRatingButton.setEnabled(false);
        controls.add(increaseRatingButton);
        increaseRatingButton.addActionListener(e -> increaseRating());

        decreaseRatingButton.setEnabled(false);
        controls.add(decreaseRatingButton);
        decreaseRatingButton.addActionListener(e -> decreaseRating());

        resetRatingButton.setEnabled(false);
        controls.add(resetRatingButton);

        return controls;

    }

    protected void addCategory() {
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

    private void addItem() {
        Category category = categoryList.getSelectedValue();
        if (category == null) {
            JOptionPane.showMessageDialog(this, "Select a category first.", "No Category Selected", 
                                            JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JTextField nameField = new JTextField();
        JTextArea descArea = new JTextArea(5, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JSpinner ratingSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 5, 1));

        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Description (optional):"));
        form.add(new JScrollPane(descArea));
        form.add(new JLabel("Rating (0-5):"));
        form.add(ratingSpinner);

        int result = JOptionPane.showConfirmDialog(this, form, "Add Item", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Item name cannot be empty.", "Input Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            String description = descArea.getText().trim();
            int rating = (Integer) ratingSpinner.getValue();
            
            Item item;
            if (description.isEmpty()) {
                item = new Item(name, rating);
            } else {
                item = new Item(name, description, rating);
            }
            
            category.addItem(item);
            itemListModel.addElement(item);
            itemList.setSelectedValue(item, true);
            updateStatus(category);
        }
    }

    private void removeItem() {
        Category category = categoryList.getSelectedValue();
        Item item = itemList.getSelectedValue();
        if (category == null || item == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Remove item \"" + item.getName() + "\"?", "Remove Item", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            category.removeItem(item);
            itemListModel.removeElement(item);
            updateStatus(category);
            updateItemDetails(null);
            updateItemButtons(null);
        }
    }

    private void updateCategory(Category category) {
        // Resets everything back to beginning
        if (category == null) {
            resetCategory();
            return;
        }

        // Uses category to change description areas and other stuff
        categoryTitleLabel.setText(category.getName());
        String description = category.getDescription();

        if (description.isEmpty()) {
            categoryDescriptionArea.setText("No description.");
        } else {
            categoryDescriptionArea.setText(description);
        }

        updateStatus(category);
        addItemButton.setEnabled(true);
        removeCategoryButton.setEnabled(true);

        itemListModel.clear();
        for (Item item : category.getListsOfItems()) {
            itemListModel.addElement(item);
        }

        if (!itemListModel.isEmpty()) {
            itemList.setSelectedIndex(0);
        } else {
            updateItemDetails(null);
            updateItemButtons(null);
        }
    }

    private void increaseRating() {
        Category category = categoryList.getSelectedValue();
        Item item = itemList.getSelectedValue();
        if (category == null | item == null) {
            return;
        }
        item.increaseRating();
        itemList.repaint();
        updateStatus(category);
        updateItemDetails(item);
        JOptionPane.showMessageDialog(this, "Rating increased", "Item updated", JOptionPane.INFORMATION_MESSAGE);
    }

    private void decreaseRating() {
        Category category = categoryList.getSelectedValue();
        Item item = itemList.getSelectedValue();
        if (category == null | item == null) {
            return;
        }
        item.decreaseRating();
        itemList.repaint();
        updateStatus(category);
        updateItemDetails(item);
        JOptionPane.showMessageDialog(this, "Rating decreased", "Item updated", JOptionPane.INFORMATION_MESSAGE);
    }

    public void saveToFile() {
        try {
            jsonWriter.open();
            jsonWriter.write(list);
            jsonWriter.close();
            JOptionPane.showMessageDialog(this, "Saved RatingList to " + JSON_ADDRESS, "Save successful", 
                                            JOptionPane.INFORMATION_MESSAGE);
        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Unable to write to file " + JSON_ADDRESS, "Save Failed", 
                                            JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadtoFile() {
        try {
            list = jsonReader.read();
            refreshCategoryModel(null);
            JOptionPane.showMessageDialog(this, "Loaded ratinglist from " + JSON_ADDRESS, "Load sucessful", 
                                            JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Unable to read from file " + JSON_ADDRESS, "Load Failed", 
                                            JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshCategoryModel(String preferredName) {
        String fallbackName = preferredName;
        Category currentSelection = categoryList.getSelectedValue();
        if (fallbackName == null && currentSelection != null) {
            fallbackName = currentSelection.getName();
        }

        categoryListModel.clear();
        Category match = null;
        for (Category c : list.getCategories()) {
            categoryListModel.addElement(c);
            if (fallbackName != null && c.getName().equalsIgnoreCase(fallbackName)) {
                match = c;
            }
        }

        if (match != null) {
            categoryList.setSelectedValue(match, true);
        } else if (!categoryListModel.isEmpty()) {
            categoryList.setSelectedIndex(0);
        } else {
            updateCategory(null);
        }
    }

    private void updateItemDetails(Item item) {
        if (item == null) {
            itemDetailsArea.setText("Select an item to see details.");
            return;
        }

        String description = item.getDescription();
        if (description.isEmpty()) {
            description = "No description is provided";
        }
        itemDetailsArea.setText(item.getName() + "\nRating: " + item.getRating() + "\n\n" + description);
    }

    public void updateStatus(Category category) {
        if (category == null | category.getListsOfItems().isEmpty()) {
            statsLabel.setText("Average Rating: N/A");
        } else {
            statsLabel.setText("Average Rating: " + category.getAverageRating());
        }
    }

    public void updateItemButtons(Item item) {
        boolean hasItem = item != null;
        removeItemButton.setEnabled(hasItem);
        increaseRatingButton.setEnabled(hasItem);
        decreaseRatingButton.setEnabled(hasItem);
        resetRatingButton.setEnabled(hasItem);
    }

    private void resetCategory() {
        categoryTitleLabel.setText("Selects a category");
        categoryDescriptionArea.setText("");
        statsLabel.setText("Average Rating: N/A");
        addItemButton.setEnabled(false);
        removeCategoryButton.setEnabled(false);
    }

    private class UpdateCategorySelection implements ListSelectionListener {
        @Override
        public void valueChanged(ListSelectionEvent e) {
            if (!e.getValueIsAdjusting()) {
                updateCategory(categoryList.getSelectedValue());
            }
        }
    }

    private class UpdateItemSelection implements ListSelectionListener {
        @Override
        public void valueChanged(ListSelectionEvent e) {
            if (!e.getValueIsAdjusting()) {
                Item selected = itemList.getSelectedValue();
                updateItemDetails(selected);
                updateItemButtons(selected);
            }
        }
    }
}
