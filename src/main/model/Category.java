package model;

import java.util.*;

public class Category {

    /*
     * Represents a caterogry that can contain rated items.
     * Categories organizes item into groups.
     */

    private String name;
    private String description;
    private ArrayList<Item> items;
    private double averageRating;

    //Constructs a Category with a given name and description
    //REQUIRES: name != null
    //MODIFIES: this
    //EFFECTS: category is created with name and description
    public Category(String name, String description) {
        //stub
    }

    //Overloading constructor, consturcts a Category with given name but no description
    //REQUIRES: name != null
    //MODIFIES: this
    //EFFECTS: category is created with name and description is empty 
    public Category(String name){
        //stub
    }

    //Add item to lists
    //REQURIES: item != null
    //MODIFIES: this
    //EFFECTS: 
    public void addItem(Item item){
        //stub
    }

    //Remove item from lists
    //REQUIRES: item != null
    //MODIFIES: this
    //EFFECTS: removes the item if it is present in the list, else no change occurs
    public void removeItem(Item item) {
        //stub
    }

    //REQUIRES: name != null
    //EFFECTS: return the first item in category with the given name or null if none exists
    public Item findItemByName(String name) {
        return items.get(0); //stub
    }

    //REQURIES: name != null
    //EFFECTS: returns true if item exists, else false
    public boolean hasItem(String name) {
        return false; //stub
    }

    //EFFECTS: removes all item in the category
    public void clearItems() {
        //stub
    }

    //EFFECTS: return the number of items in this category
    public int getItemsCount(){ 
        return 0;
    }

    //EFFECTS: average rating must be one decimal place
    public double getAverageRating() {
        return averageRating;
    }

    //Setters and Getters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ArrayList<Item> getListsOfItems() {
        return items;
    }
}
