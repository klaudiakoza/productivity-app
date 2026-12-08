/** Represents one task and stores its title, description, category, priority, due date, and completion status. */

package com.productivity.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

// define what a task stores
public class Task implements Serializable {
    private static final long serialVersionUID = 1;
    // Identify this task even when its title matches another task's title
    private final UUID id = UUID.randomUUID();

    // Task information
    private String title;
    private String description;
    private String category;
    private String priority;
    private LocalDate dueDate;
    private boolean completed;

    // define a constructor storing incoming values in the task object
    public Task(String title, String description, String category, String priority, LocalDate dueDate) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.dueDate = dueDate;
        this.completed = false;
    }

    // define getters so other classes can read private fields
    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }
    public String getDescription() {
        return description;
    }
    public String getCategory() {
        return category;
    }
    public String getPriority() {
        return priority;
    }
    public LocalDate getDueDate() {
        return dueDate;
    }
    public boolean isCompleted() {
        return completed;
    }


    // make these editable by other classes
    public void setTitle(String title) {
        this.title = title;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public void setCategory(String category) {
        this.category = category;
    }
    public void setPriority(String priority) {
        this.priority = priority;
    }
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
