package ui;

import model.*;
import persistence.JsonReader;
import persistence.JsonWriter;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.*;

public class RatingApp {
    private static final String JSON_ADDRESS = "./data/RatingList.json";
    private RatingList list;
    private Scanner input;
    private JsonWriter jsonWriter;
    private JsonReader jsonReader;

    public RatingApp() {
        runRatingApp();
    }

    @SuppressWarnings("methodlength")
    public void runRatingApp() {
        boolean end = false;
        int user;

        initalize();

        while (!end) {
            displayCategoryMenu();
            System.out.print("\n Choose the number correpsponding:  ");
            user = input.nextInt();
            input.nextLine();
            switch (user) {
                case 1:
                    addCategory();
                    break;
                case 2:
                    openCategory();
                    break;
                case 3:
                    removeCategory();
                    break;
                case 4:
                    end = true;
                    break;
                case 5:
                    saveToFile();
                    break;
                case 6:
                    loadFromFile();
                    break;
                default:
                    println("Selection is not valid");
                    break;
            }
        }
    }

    public void initalize() {
        input = new Scanner(System.in);
        list = new RatingList();
        jsonWriter = new JsonWriter(JSON_ADDRESS);
        jsonReader = new JsonReader(JSON_ADDRESS);

    }

    public void displayCategoryMenu() {
        println("\n 1. Add Category");
        println("\n 2. Choose category");
        println("\n 3. Remove category");
        println("\n 4.Quit the App");
        println("\n 5. Save to File");
        println("\n 6. Load from File");
    }

    public void addCategory() {
        println("-----ADD CATEGORY----");
        print("Enter category name: ");
        String name = input.nextLine();

        print("Enter cateogry description (Press ENTER to leave it empty): ");
        String desc = input.nextLine();

        Category c;

        if (desc == "") {
            c = new Category(name);
        } else {
            c = new Category(name, desc);
        }

        list.addCategory(c);
        println("Category \"" + c.getName() + "\" is sucesfully added.");
    }

    public void openCategory() {
        println("-------CHOOSING CATEGORY-------");
        if (list.getCategories().isEmpty()) {
            println("No categories available. Add one first.");
            return;
        }

        System.out.println("Avaliable categories:");
        printCategories();

        print("\nEnter Category NAME to open: ");
        String name = input.nextLine();

        Category choosen = list.findCategoryByName(name);
        if (choosen != null) {
            println("Opened category: " + name + "\n");
            openCategoryMenu(choosen);
        } else {
            println("Category not found.");
        }
    }

    public void removeCategory() {
        if (list.getCategories().isEmpty()) {
            println("No categories to remove.");
            return;
        }
        println("Enter cateogories to remove: ");
        String name = input.nextLine();

        boolean removed = list.removeCategory(name);

        if (removed) {
            println("Category " + name + " is removed.");
        } else {
            println("Category not found.");
        }
    }

    public void displayItemMenu(Category c) {
        println("\n Category: " + c.getName());
        println("\n1. Add item");
        println("\n2. View items");
        println("\n3. Rate item");
        println("\n4. Remove item");
        println("\n5. Show stats");
        println("\n6. Back");
    }

    @SuppressWarnings("methodlength")
    public void openCategoryMenu(Category category) {
        boolean end = false;
        while (!end) {
            displayItemMenu(category);
            print("Enter a number: ");
            int choice = input.nextInt();
            input.nextLine();

            switch (choice) {
                case 1:
                    addItem(category);
                    break;
                case 2:
                    viewItem(category);
                    break;
                case 3:
                    getItemToRate(category);
                    break;
                case 4:
                    removeItem(category);
                    break;
                case 5:
                    showStats(category);
                    break;
                case 6:
                    end = true;
                    break;
                default:
                    println("Invalid choice. Try again");
            }
        }
    }

    public void printCategories() {
        int i = 1;
        for (Category c : list.getCategories()) {
            System.out.println(i + ". " + c.getName());
        }
    }

    public void addItem(Category c) {
        print("Enter Item name:");
        String name = input.nextLine();

        print("Enter Item description (Press ENTER to leave it empty): ");
        String desc = input.nextLine();

        print("Enter the rating for the item: ");
        int rating = input.nextInt();
        input.nextLine();

        if (rating < 0 || rating > 5) {
            println("Invalid rating. Must be within 0 and 5");
            return;
        }

        Item item;

        if (desc.isEmpty()) {
            item = new Item(name, rating);
        } else {
            item = new Item(name, desc, rating);
        }

        c.addItem(item);
        println("Category " + item.getName() + " is sucesfully added.");
    }

    public void viewItem(Category c) {
        ArrayList<Item> items = c.getListsOfItems();
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + items.get(i).getName() + "(Rating: " + items.get(i).getRating() + ")");
        }
    }

    public void getItemToRate(Category c) {
        if (c.getListsOfItems().isEmpty()) {
            println("No items to rate");
            return;
        }

        print("Enter item name to rate: ");
        String name = input.nextLine();

        Item item = c.findItemByName(name);
        if (item == null) {
            println("Item not found.");
            return;
        } else {
            rateItem(item);
        }
    }

    @SuppressWarnings("methodlength")
    public void rateItem(Item item) {
        println("\n1. Increase rating");
        println("\n2. Decrease rating");
        println("\n3. Reset rating");
        println("\n4. Cancel");

        print("Choose the number: ");
        int choice = input.nextInt();
        input.nextLine();

        switch (choice) {
            case 1:
                item.increaseRating();
                println("Rating increased to " + item.getRating());
                break;
            case 2:
                item.decreaseRating();
                println("Rating decreased to " + item.getRating());
                break;
            case 3:
                item.resetRating();
                println("Rating reset to " + item.getRating());
                break;
            case 4:
                println("Cancelled.");
                break;
            default:
                println("Invalid selection.");
        }
    }

    public void removeItem(Category c) {
        if (c.getListsOfItems().isEmpty()) {
            println("No items to remove");
            return;
        }

        println("Enter iten name to remove:");
        String name = input.nextLine();

        Item item = c.findItemByName(name);
        if (item == null) {
            println("Item not found");
        } else {
            c.removeItem(item);
            println("Item " + item.getName() + " has been removed.");
        }
    }

    public void saveToFile() {
        try {
            jsonWriter.open();
            jsonWriter.write(list);
            jsonWriter.close();
            println("Saved RatingList to " + JSON_ADDRESS);
        } catch (FileNotFoundException e) {
            println("Unable to write to file " + JSON_ADDRESS);
        }
    }

    public void loadFromFile() {
        try {
            list = jsonReader.read();
            println("Loaded ratinglist from " + JSON_ADDRESS);
        } catch (IOException e) {
            println("UNable to read from file " + JSON_ADDRESS);
        }
    }

    public void showStats(Category c) {
        println("Average Rating in Category" + c.getAverageRating());
    }

    public void println(Object o) {
        System.out.println(o);
    }

    public void print(Object o) {
        System.out.print(o);
    }
}
