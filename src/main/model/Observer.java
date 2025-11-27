package model;


//Represents an observer in the Observer Design Pattern
//Inspried by https://github.students.cs.ubc.ca/CPSC210/AlarmSystem.git

public interface Observer {

    void update(String event);

}