package model;

public class Item {

    private String name;
    private String description;
    private int rating;

    public Item(String name, String description, int rating) {
        this.name = name;
        this.rating = rating;
        this.description = description;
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
    public int getRating() {
        return rating;
    }
    public void setRating(int rating) {
        this.rating = rating;
    }


}
