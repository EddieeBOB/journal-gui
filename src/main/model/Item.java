package model;

import org.json.JSONObject;

public class Item extends Observable {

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
        addObserver(EventLog.getInstance());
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
            notifyObservers("Rating increased for item " + name + " to " + rating);
        }
    }

    // REQUIRES: rating >= 0
    // MODIFIES: this
    // EFFECTS: decrease rating by 1, if rating is at min, do nothing
    public void decreaseRating() {
        if (rating > 0) {
            this.rating--;
            notifyObservers("Rating decreased for item " + name + " to " + rating);
        }
    }

    // MODIFIES: this
    // EFFECTS: resets rating to 0
    public void resetRating() {
        this.rating = 0;
        notifyObservers("Rating reset for item " + name);
    }

    // Setters and Getters
    public String getName() {
        return name;
    }

    // REQUIRE: name != null
    // EFFECTS: Set name
    public void setName(String name) {
        this.name = name;
        notifyObservers("Item renamed to " + name);
    }

    // EFFECTS: return description
    public String getDescription() {
        return description;
    }

    // REQUIRE: name != null
    // EFFECTS: Set description
    public void setDescription(String description) {
        this.description = description;
        notifyObservers("Description updated for item " + name);
    }

    // EFFECTS: get Rating
    public int getRating() {
        return rating;
    }

    // REQUIRE: rating != null
    // EFFECTS: Set rating
    public void setRating(int rating) {
        this.rating = rating;
        notifyObservers("Rating set for item " + name + " to " + rating);
    }

    // EFFECTS: returns item as jsonObject
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("name", name);
        json.put("description", description);
        json.put("rating", rating);

        return json;
    }

    // EFFECTS: overrides toString to return name instead of address
    @Override
    public String toString() {
        return name;
    }
}
