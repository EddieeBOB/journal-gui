package model;

import java.util.*;

import org.json.JSONArray;
import org.json.JSONObject;

public class RatingList {
    ArrayList<Category> categories;

    public RatingList() {
        categories = new ArrayList<>();
    }

    // REQUIRES: category != null
    // MODIFIES: this
    // EFFECTS: adds the given category to the app
    public void addCategory(Category category) {
        categories.add(category);
    }

    // MODIFIES: this
    // EFFECTS: remove the category with the given name, if it doesnt exist, do
    // nothing
    public boolean removeCategory(String name) {
        for (Category c : categories) {
            if (c.getName().equalsIgnoreCase(name)) {
                categories.remove(c);
                return true;
            }
        }
        return false;
    }

    // MODIFIES: this
    // EFFECTS: returns the category with given name
    public Category findCategoryByName(String name) {
        // stub
        for (Category c : categories) {
            if (c.getName().equalsIgnoreCase(name)) {
                return c;
            }
        }
        return null;
    }

    public ArrayList<Category> getCategories() {
        return categories;
    }

    //EFFECTS: return ratinglist as object
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("categories", categoryToJson());
        return json;
    }

    //EFFECTS: return categories as array
    public JSONArray categoryToJson() {
        JSONArray jsonArray = new JSONArray();
        for (Category c : categories) {
            jsonArray.put(c.categoryToJson());
        }
        return jsonArray;
    }
}
