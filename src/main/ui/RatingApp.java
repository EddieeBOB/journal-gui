package ui;
import model.*;
import java.util.*;

public class RatingApp {
    ArrayList<Category> list;
    private Scanner input;

    public RatingApp() {
        runRatingApp();
    }

    public void runRatingApp(){
        boolean end = false;
        String user;

        initalize();
        
        while(!end){
            displayCategoryMenu();
            user = input.next();
            user = user.toLowerCase();

            switch (user) {
                case "1":
                    //TODO list category and print
                case "2":
                    //TODO 
                case "3":
                default:
                    p("Selection is not valid");

            }
        }
    }

    public void initalize(){
        list = new ArrayList<Category>();
        input = new Scanner(System.in);
    }

    public void displayCategoryMenu(){
        p("Choose the number correpsponding");
        p("\n 2. Choose category");
        p("\n 1. Add Category");
        p("\n 3. Remove category");
    }

    public void p(Object o){
        System.out.println(o);
    }
}
