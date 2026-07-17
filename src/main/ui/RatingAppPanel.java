package ui;

import javax.swing.*;
import javax.swing.border.Border;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.io.FileNotFoundException;
import java.io.IOException;

import model.*;
import model.Event;
import persistence.*;

//Creates RatingApp UI that is translated from RatingApp
public class RatingAppPanel extends JFrame {

    // RatingApp components
    private static final String JSON_ADDRESS = "./data/RatingList.json";
    private RatingList list;
    private JsonReader jsonReader;
    private JsonWriter jsonWriter;
    private EventLog eventLog;

    // GUI components
    private DefaultListModel categoryListModel;
    private JList<Category> categoryList;

    private DefaultListModel itemListModel;
    private JList<Item> itemList;

    private JLabel categoryTitleLabel;
    private JTextArea categoryDescriptionArea;
    private JLabel statsLabel;
    private JTextArea itemDetailsArea;
    private JProgressBar averageRatingBar;

    // GUI Buttons (needs to be global because visibilty needs to change)
    private JButton removeCategoryButton;
    private JButton addItemButton;
    private JButton removeItemButton;
    private JButton increaseRatingButton;
    private JButton decreaseRatingButton;
    private JButton resetRatingButton;
    private JButton clearItemButton;

    //MODIFIES: this
    //EFFECTS: intalizes RatingList, JSON Readers/Writers, GUI Components and builds UI
    public RatingAppPanel() {
        super("Rating List");

        // Initalize RatingApp components
        list = new RatingList();
        jsonReader = new JsonReader(JSON_ADDRESS);
        jsonWriter = new JsonWriter(JSON_ADDRESS);
        eventLog = EventLog.getInstance();

        // Initalize GUI components
        categoryListModel = new DefaultListModel<>();
        categoryList = new JList<>(categoryListModel);
        
        itemListModel = new DefaultListModel<>();
        itemList = new JList<>(itemListModel);

        categoryTitleLabel = new JLabel("Select a category");
        categoryDescriptionArea = new JTextArea();
        statsLabel = new JLabel("Average rating: N/A");
        averageRatingBar = new JProgressBar(0, 50);
        averageRatingBar.setStringPainted(true);
        averageRatingBar.setValue(0);
        averageRatingBar.setString("No ratings yet");
        averageRatingBar.setEnabled(false);
        itemDetailsArea = new JTextArea();
        initalizeButtons();

        //Build UI
        buildUI();

        //After building, make it visible
        setVisible(true);
    }

    //MODIFIES: this
    //EFFECTS: initalize all the button JComponets
    private void initalizeButtons() {
        removeCategoryButton = new JButton("Remove Category");
        addItemButton = new JButton("Add Item");
        removeItemButton = new JButton("Remove Item");
        increaseRatingButton = new JButton("Increase Rating");
        decreaseRatingButton = new JButton("Decrease Rating");
        resetRatingButton = new JButton("Reset Rating");
        clearItemButton = new JButton("Clear Items");
    }

    //MODIFIES: this
    //EFFECTS: sets close on exit, size, and content pane with createTitle() and splitPane()
    private void buildUI() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        addWindowListener(new OnWindowClose());
        setSize(1100, 720);

        // The content pane of the app
        JPanel content = new JPanel(new BorderLayout());
        content.add(createTitle(), BorderLayout.NORTH);
        content.add(createSplitPane(), BorderLayout.CENTER);
        setContentPane(content);
    }

    //EFFECTS: returns a JPanel containing title "Rating App"
    private JComponent createTitle() {
        JLabel title = new JLabel("Rating App");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22));

        JPanel panel = new JPanel();
        panel.add(title, BorderLayout.CENTER);
        return panel;
    }

    //EFFECTS: returns a JPanel with rightPanel(CATEGORIES) and leftPanel(ITEMS AND DETAILS)
    private JComponent createSplitPane() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, addRightPanel(), addLeftPanel());
        splitPane.setDividerLocation(0.32);
        return splitPane;
    }

    //MODIFIFES: this
    //EFFECTS: returns a JPanel with category list, add/remove/save/load buttons and its listeners
    private JComponent addRightPanel() {
        JPanel panel = new JPanel(new BorderLayout(500, 10));
        // Inner and Outer Border
        Border outer = BorderFactory.createTitledBorder("Categories");
        Border inner = BorderFactory.createEmptyBorder(10, 10, 10, 10); // Padding
        panel.setBorder(BorderFactory.createCompoundBorder(outer, inner));

        panel.add(new JScrollPane(categoryList), BorderLayout.CENTER);
        panel.add(addButtonsForCategories(), BorderLayout.SOUTH);
        categoryList.addListSelectionListener(new UpdateCategorySelection());

        return panel;
    }

    private JComponent addButtonsForCategories() {
        JButton addCategoryButton = new JButton("Add Category");
        JButton saveButton = new JButton("Save to File");
        JButton loadButton = new JButton("Load from File");
        JButton seeLogButton = new JButton("See Log");
        removeCategoryButton.setEnabled(false);

        // Adds ActionListner
        addCategoryButton.addActionListener(e -> addCategory());
        removeCategoryButton.addActionListener(e -> removeCategory());
        saveButton.addActionListener(e -> saveToFile());
        loadButton.addActionListener(e -> loadtoFile());
        seeLogButton.addActionListener(e -> seeLog());

        JPanel buttons = new JPanel(new GridLayout(5, 1, 10, 10));
        buttons.add(addCategoryButton);
        buttons.add(removeCategoryButton);
        buttons.add(saveButton);
        buttons.add(loadButton);
        buttons.add(seeLogButton);
        return buttons;
    }

    //MODOFIES: this
    //EFFETS: returns a Jpanel with category details at top and items panel in the center
    private JComponent addLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(addCategoryDetails(), BorderLayout.NORTH);
        panel.add(addItemsPanel(), BorderLayout.CENTER);
        return panel;
    }

    //MODIFIES: this
    //EFFECTS: returns a JPanel displaying category title, description area and stats label/panel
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
        JPanel statPanel = new JPanel(new BorderLayout(5, 5));
        statPanel.add(statsLabel, BorderLayout.NORTH);
        statPanel.add(averageRatingBar, BorderLayout.SOUTH);
        panel.add(statPanel);

        return panel;
    }

    //MODIFIES: this
    //EFFECTS: returns a JPanel with item list, item buttons and listener, and item details area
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

    //MODIFIES: this
    //EFFECTS: configures itemDetailsArea
    private void setUpItemDetailsPanel() {
        itemDetailsArea.setRows(5);
        itemDetailsArea.setEditable(false);
        itemDetailsArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        itemDetailsArea.setText("Select an item to see its details.");
    }

    //MODIFIES: this
    //EFFECTS: add all the items buttons
    private JComponent addItemButtonsPanel() {
        JPanel controls = new JPanel(new GridLayout(6, 1, 5, 5));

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
        resetRatingButton.addActionListener(e -> resetRating());
        controls.add(resetRatingButton);

        clearItemButton.setEnabled(false);
        clearItemButton.addActionListener(e -> clearItems());
        controls.add(clearItemButton);

        return controls;

    }

    //MODIFIES: this
    //EFFECTS: displays dialog to input category name and description; 
    //         if OK clicked and name is valid, creates and new Category, 
    //         updates list model, selects the new category and enable remove button
    //         show warning if empty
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

    //REQUIRES: nameField and descrpitionField are not null
    //EFFECTS: returns result of showing a dialog wit name and description 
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

    //MODIFIES: this
    //EFFECTS: if category is selected, show confirmation dialog
    //         if confirmed, removes category from list and model -> selects first category if list not empty
    //         otherwise resets display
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

    //MODIFIES: this
    //EFFECTS: if no category selected, shows info message and returns;
    //         if confirmed, removes item from category and model
    //         updates status, clear items and disable buttons
    @SuppressWarnings("methodlength")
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
        int result = itemForm(nameField, descArea, ratingSpinner);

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

    //MODIFES: none
    //EFFECTS: create a form to asks user for input
    private int itemForm(JTextField nameField, JTextArea descArea, JSpinner spinner) {
        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Description (optional):"));
        form.add(new JScrollPane(descArea));
        form.add(new JLabel("Rating (0-5):"));
        form.add(spinner);

        return JOptionPane.showConfirmDialog(this, form, "Add Item", 
                                            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

    }

    //MODIFIES: this
    //EFFECTS: if category and item are selected, show confirmation dialog;
    //         if confirmed, removes item from category and model,
    //         updates stats, clears item details, and disable item buttons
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

    //MODIFIES: this
    //EFFECTS: if category is null, resetCategory()
    //         otherwise updates title, description, stats and enable buttons, populates item list from category
    //         if item exists, selects first iteml otherwise clears item display
    @SuppressWarnings("methodlength")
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

    //MODIFIES: this
    //EFFECTS: if category and item are selected, increase item rating, updates stats and item details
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

    //MODIFIES: this
    //EFFECTS: if category and item are selected, decrease item rating, updates stats and item details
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

    //MODIFIES: this
    //EFFECTS: attempts to write list to JSON file;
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

    //MODIFIES: this
    //EFFECTS: attempts to read list to JSON file;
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

    private void seeLog() {
        JTextArea logArea = new JTextArea();
        for (Event next : eventLog) {
            logArea.append(next.toString());
            logArea.append("\n\n");
        }
        logArea.setEditable(false);
        JDialog window = new JDialog(this, "Event log", true);
        JButton clearLog = new JButton();
        clearLog.addActionListener(e -> eventLog.clear());
        window.add(clearLog, BorderLayout.SOUTH);
        window.setLayout(new BorderLayout(10, 10));
        window.add(new JScrollPane(logArea), BorderLayout.CENTER);
        window.setSize(500, 500);
        window.setVisible(true);
    }

    //MODIFIES: this
    //EFFECTS: clear and repopulates category model from list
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

    //MODIFIES: this
    //EFFECTS: if item is null display default
    //         otherwise display item name, rating and description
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

    //MODIFIES: this
    //EFFECTS: if cateogry is null, average rating n/a
    //         otherwise display average rating
    public void updateStatus(Category category) {
        if (category == null | category.getListsOfItems().isEmpty()) {
            resetAverageRating();
        } else {
            double average = category.getAverageRating();
            statsLabel.setText(String.format("Average rating: %.1f / 5", average));
            averageRatingBar.setEnabled(true);
            averageRatingBar.setValue((int) Math.round(average * 10));
            averageRatingBar.setString(String.format("%.1f / 5", average));
        }
    }

    //MODIFIES: this
    //EFFECTS: enables all button if item is not null
    //         disables it if its null
    public void updateItemButtons(Item item) {
        boolean hasItem = item != null;
        removeItemButton.setEnabled(hasItem);
        increaseRatingButton.setEnabled(hasItem);
        decreaseRatingButton.setEnabled(hasItem);
        resetRatingButton.setEnabled(hasItem);
        clearItemButton.setEnabled(hasItem);
    }

    //MODIFIES: this
    //EFFECTS: sets title to defualt, clear descrption and stats, disable buttons
    private void resetCategory() {
        categoryTitleLabel.setText("Selects a category");
        categoryDescriptionArea.setText("");
        resetAverageRating();
        addItemButton.setEnabled(false);
        removeCategoryButton.setEnabled(false);
    }

    private void resetRating() {
        Category category = categoryList.getSelectedValue();
        Item item = itemList.getSelectedValue();
        if (category == null | item == null) {
            return;
        }
        item.setRating(0);
        itemList.repaint();
        updateStatus(category);
        updateItemDetails(item);
        JOptionPane.showMessageDialog(this, "Rating is reset to 0", "Item updated", JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearItems() {
        Category category = categoryList.getSelectedValue();
        Item item = itemList.getSelectedValue();
        if (category == null | item == null) {
            return;
        }
        category.clearItems();
        itemListModel.clear();
        updateStatus(category);
        updateItemButtons(null);
        updateItemDetails(null);
        JOptionPane.showMessageDialog(this, "Category cleared", "Item updated", JOptionPane.INFORMATION_MESSAGE);
    }

    //MODIFIES: this
    //EFFECTS: resets AverageRating visuals to defaults
    private void resetAverageRating() {
        statsLabel.setText("Average Rating: N/A");
        averageRatingBar.setValue(0);
        averageRatingBar.setString("No ratings yet");
        averageRatingBar.setEnabled(false);
    }

    //Represents class that implements ListSelectionListerner to override method for valueChanged for updateCategory
    private class UpdateCategorySelection implements ListSelectionListener {
        @Override
        public void valueChanged(ListSelectionEvent e) {
            if (!e.getValueIsAdjusting()) {
                updateCategory(categoryList.getSelectedValue());
            }
        }
    }

    //Represents class that implements ListSelectionListerner to override method for valueChanged for updateItem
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

    private class OnWindowClose extends WindowAdapter {
        public void windowClosing(WindowEvent e) {
            for (Event event : eventLog) {
                System.out.println(event);
            }
        }
    }
}
