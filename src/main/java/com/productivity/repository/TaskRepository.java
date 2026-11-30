/** Stores a group of tasks and retrieves them by looping through tasks to find a matching title. */

package com.productivity.repository;
import com.productivity.model.Task;

import java.util.ArrayList;
import java.util.HashMap;

public class TaskRepository {
    private ArrayList<Task> tasks = new ArrayList<>(); //  create the list of all tasks
    private HashMap<String, ArrayList<Task>> tasksByCategory = new HashMap<>(); // create the map that groups tasks

    public void addTask(Task task){
        tasks.add(task); // add task to the main list

        String category = task.getCategory(); // read its category

        // if the map does not contain this category, create the category's list
        if(!tasksByCategory.containsKey(category)) {
            tasksByCategory.put(category, new ArrayList<>());
        }
        tasksByCategory.get(category).add(task); // store an entry in the map
    }

    public ArrayList<Task> getAllTasks() {
        return tasks;
    } // return all tasks

    public ArrayList<Task> getTasksByCategory(String category) {
        return tasksByCategory.get(category);
    }

    // implement a linear search algorithm to find a task with a given title
    public Task findTaskByTitle(String title){
        for (Task task : tasks){
            if(task.getTitle().equals(title)){
                return task;
            }
        }
        return null;
    }

    public void updateTaskCategory(Task task, String oldCategory){
        String newCategory = task.getCategory();

        if(!oldCategory.equals(newCategory)) {
            tasksByCategory.get(oldCategory).remove(task);

            if (!tasksByCategory.containsKey(newCategory)) {
                tasksByCategory.put(newCategory, new ArrayList<>());
            }
            tasksByCategory.get(newCategory).add(task);
        }
    }

    public void deleteTask(Task task){
        tasks.remove(task);

        String category = task.getCategory();
        tasksByCategory.get(category).remove(task);

        if(tasksByCategory.get(category).isEmpty()){
            tasksByCategory.remove(category);
        }
    }
}
