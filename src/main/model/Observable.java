package model;

import java.util.*;

//Represents an observable in the Observer Design Pattern
//Inspried by https://github.students.cs.ubc.ca/CPSC210/AlarmSystem.git

public abstract class Observable {
    protected List<Observer> observers;

	//Constructor creates an empty list of observers
    public Observable() {
        observers = new ArrayList<Observer>();
    }

	//Adds an observer to the list of observers
    public void addObserver(Observer o) {
        observers.add(o);
    }

    //Notifies all observers with a message describing what changed
    public void notifyObservers(String event) {
        for (Observer observer : observers) {
            observer.update(event);
        }
    }
}
