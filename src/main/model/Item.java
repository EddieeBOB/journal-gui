package model;

import org.json.JSONObject;

import persistence.JsonReader;

public class Item {

    private String name;
    private String description;
    private int rating;

    // REQUIRES: name != null && 0 <= rating <= 5
    // MODIFIES: this
    // EFFECTS: creates a new item with given name, rating and description
    public Item(String name, String description, int rating) {
        this.name = name;
        this.rating = rating;
        this.description = description;
    }

    // REQUIRES: name != null && 0 <= rating <= 5
    // MODIFIES: this
    // EFFECTS: creates a new item with given name, rating
    public Item(String name, int rating) {
        this.name = name;
        this.rating = rating;
        this.description = "";
    }

    // REQUIRES: rating <= 5
    // MODIFIES: this
    // EFFECTS: increase rating by 1, if rating is at max, do nothing
    public void increaseRating() {
        if (rating < 5) {
            this.rating++;
        }
    }

    // REQUIRES: rating >= 0
    // MODIFIES: this
    // EFFECTS: decrease rating by 1, if rating is at min, do nothing
    public void decreaseRating() {
        if (rating > 0) {
            this.rating--;
        }
    }

    // MODIFIES: this
    // EFFECTS: resets rating to 0
    public void resetRating() {
        this.rating = 0;
    }

    // Setters and Getters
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

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public JSONObject toJson(){
        JSONObject json = new JSONObject();
        json.put("name", name);
        json.put("description", description);
        json.put("rating", rating);

        return json;
    }
}
