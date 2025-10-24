package persistence;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.nio.file.FileAlreadyExistsException;

import org.json.JSONObject;

import model.*;

public class JsonWriter {
    private static final int TAB = 4;
    private PrintWriter writer;
    private String destination; 

    public JsonWriter(String destination){
        this.destination = destination;
    }

    public void open() throws FileNotFoundException {
        writer = new PrintWriter(new File(destination));
    }

    public void write(RatingList rl){
        JSONObject json = rl.toJson();
        saveToFile(json.toString(TAB));
    }

    public void close(){
        writer.close();
    }

    public void saveToFile(String json){
        writer.print(json);
    }

    
}
