package persistence;

import model.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Stream;

import org.json.*;

public class JsonReader {
    private String file;

    public JsonReader(String source){
        this.file = source;
    }

    public RatingList read() throws IOException{
        String jsonData = readFile(file);
        JSONObject jsonObject = new JSONObject(jsonData);
        return parseRatingList(jsonObject);
    }

    private String readFile(String source) throws IOException {
        StringBuilder content = new StringBuilder();

        try(Stream<String> stream = Files.lines(Paths.get(source), StandardCharsets.UTF_8)) {
            stream.forEach(s -> content.append(s));
        }

        return content.toString();
    }

    private RatingList parseRatingList(JSONObject jsonObject){
        RatingList list = new RatingList();
        addRatingList(list, jsonObject);
        return list;
    }

    private void addRatingList (RatingList list, JSONObject jsonObject){
        JSONArray jsonArray = jsonObject.getJSONArray("categories");
        for(Object json : jsonArray){
            JSONObject jsons = (JSONObject) json;
            addCateogry(list, jsons);
        }
    }

    private void addCateogry(RatingList list, JSONObject jsonObject){
        JSONArray jsonArray = jsonObject.getJSONArray("items");
        String name = jsonObject.getString("name");
        String description = jsonObject.getString("description");
        Category category = new Category(name, description);
        for(Object json : jsonArray){
            JSONObject jsons = (JSONObject) json;
            addItems(category, jsons);
        }
         list.addCategory(category);
    }

    private void addItems(Category category, JSONObject jsonObject){
        String name = jsonObject.getString("name");
        String description = jsonObject.getString("description");
        int rating = jsonObject.getInt("rating");
        Item item = new Item(name, description, rating);
        category.addItem(item);
    }
}
