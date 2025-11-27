package model;

import java.util.*;
import org.json.JSONArray;
import org.json.JSONObject;

public class Category extends Observable {

    /*
     * Represents a caterogry that can contain rated items.
     * Categories organizes item into groups.
     */

    private String name;
    private String description;
    private ArrayList<Item> items;

    // Constructs a Category with a given name and description
    // REQUIRES: name != null
    // MODIFIES: this
    // EFFECTS: category is created with name and description
    public Category(String name, String description) {
        this.name = name;
        this.description = description;
        this.items = new ArrayList<Item>();
        addObserver(EventLog.getInstance());
    }

    // Overloading constructor, consturcts a Category with given name but no
    // description
    // REQUIRES: name != null
    // MODIFIES: this
    // EFFECTS: category is created with name and description is empty
    public Category(String name) {
        this.name = name;
        this.description = "";
        this.items = new ArrayList<Item>();
    }

    // Add item to lists
    // REQURIES: item != null
    // MODIFIES: this
    // EFFECTS:
    public void addItem(Item item) {
        items.add(item);
        notifyObservers("Item is added to category " + name + ": " + item.getName());
    }

    // Remove item from lists
    // REQUIRES: item != null
    // MODIFIES: this
    // EFFECTS: removes the item if it is present in the list, else no change occurs
    public void removeItem(Item item) {
        items.remove(item);
        notifyObservers("Item removed from category " + name + ": " + item.getName());
    }

    // REQUIRES: name != null
    // EFFECTS: return the first item in category with the given name or null if
    // none exists
    public Item findItemByName(String name) {
        for (Item i : items) {
            if (i.getName().equals(name)) {
                return i;
            }
        }
        return null;
    }

    // REQURIES: name != null
    // EFFECTS: returns true if item exists, else false
    public boolean hasItem(String name) {
        for (Item i : items) {
            if (i.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    // EFFECTS: removes all item in the category
    public void clearItems() {
        items = new ArrayList<Item>();
        notifyObservers("All items cleared from category " + name);
    }

    // EFFECTS: return the number of items in this category
    public int getItemsCount() {
        return items.size();
    }

    // EFFECTS: average rating must be one decimal place
    public double getAverageRating() {
        double result = 0;
        for (Item i : items) {
            result += i.getRating();
        }
        result = result / 2.0;
        result = Math.round(result * 10.0) / 10.0;
        return result;
    }

    // Setters and Getters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        notifyObservers("Category renamed to " + name);
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        notifyObservers("Description updated for category " + name);
    }

    public ArrayList<Item> getListsOfItems() {
        return items;
    }

    //EFFECTS: returns category as a object
    public JSONObject categoryToJson() {
        JSONObject json = new JSONObject();
        json.put("name", name);
        json.put("description", description);
        json.put("items", itemsToJson());
        return json;
    }

    //EFFECTS: return items as array
    public JSONArray itemsToJson() {
        JSONArray jsonArray = new JSONArray();
        for (Item i : items) {
            jsonArray.put(i.toJson());
        }
        return jsonArray;
    }
    
   //EFFECTS: overrides toString to return name instead of address
    @Override
    public String toString() {
        return name;
    }
}
