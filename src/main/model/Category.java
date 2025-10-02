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

    //Constructs a Category with a given name and description
    //REQUIRES: name != null
    //MODIFIES: this
    //EFFECTS: category is created with name and description
    public Category(String name, String description) {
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
    //EFFECTS: removes the item if it is present in the list
    public void removeItem(Item item) {
        //stub
    }

//Getters and Setters
    public String getName(){
        return "";//stub
    }

    public String getDescription(){
        return "";//stub
    }

    //Returns the list of tiems in this category
    public ArrayList<Item> getItems(){
        return items;//stub
    }
}
