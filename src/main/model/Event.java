package model;

import java.util.Calendar;
import java.util.Date;

//Represents an system event.
//Inspried by https://github.students.cs.ubc.ca/CPSC210/AlarmSystem.git

public class Event {
    private Date dateLogged;
    private String description;
	
	//Creates an event with the given description and the current date/time stamp.
    public Event(String description) {
        dateLogged = Calendar.getInstance().getTime();
        this.description = description;
    }
	
    public String toString() {
        return dateLogged.toString() + ":   " + description;
    }
}
