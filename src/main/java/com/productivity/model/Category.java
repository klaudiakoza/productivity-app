/** Represents one category and stores its ID, name, and color. */

package com.productivity.model;

// define what a category stores
public class Category {
    private int id;
    private String name;
    private String color;

    // define the constructor giving a new category its starting values
    public Category(int id, String name, String color) {
        this.id = id; // store the ID passed to the constructor in this object's ID field
        this.name = name;
        this.color = color;
    }

    // define getters so other classes can read private fields
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getColor() {
        return color;
    }

    // make name editable by other classes
    public void setName(String name) {
        this.name = name;
    }

    // make color editable by other classes
    public void setColor(String color) {
        this.color = color;
    }

    @Override
    public String toString() {
        return name; // use the category's name as its text representation
    }
}
