/** Stores a group of tasks and retrieves them by looping through tasks to find a matching title. */

package com.productivity.repository;
import com.productivity.model.Task;
import com.productivity.model.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.UUID;
import java.io.IOException;
import java.nio.file.Path;

public class TaskRepository {
    private ArrayList<Task> tasks = new ArrayList<>(); //  create the list of all tasks
    private HashMap<String, ArrayList<Task>> tasksByCategory = new HashMap<>(); // create the map that groups tasks
    private final Path taskFile;
    private final TaskFileStorage fileStorage = new TaskFileStorage();

    public TaskRepository(User user, Path dataDirectory) {
        taskFile = taskFileFor(dataDirectory, user.getId());
    }

    static Path taskFileFor(Path dataDirectory, UUID userId) {
        return dataDirectory.resolve("tasks").resolve(userId + ".dat");
    }

    // Adds a task to the ArrayList and its category in the HashMap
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

    // Returns tasks belonging to a category
    public ArrayList<Task> getTasksByCategory(String category) {
        return tasksByCategory.get(category);
    }

    // Use linear search to find the specific task with this unique ID
    public Task findTaskById(UUID id) {
        for (Task task : tasks) {
            if (task.getId().equals(id)) {
                return task;
            }
        }
        return null;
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

    // Use linear search to find tasks containing every keyword in their title or description
    public ArrayList<Task> searchTasks(String query) {
        ArrayList<Task> matches = new ArrayList<>();

        if (query == null || query.trim().isEmpty()) {
            matches.addAll(tasks);
            return matches;
        }

        String[] keywords = query.trim().toLowerCase(Locale.ROOT).split("\\s+");

        for (Task task : tasks) {
            String title = task.getTitle() == null ? "" : task.getTitle();
            String description = task.getDescription() == null ? "" : task.getDescription();
            String text = (title + " " + description).toLowerCase(Locale.ROOT);
            boolean matchesAll = true;

            for (String keyword : keywords) {
                if (!text.contains(keyword)) {
                    matchesAll = false;
                    break;
                }
            }

            if (matchesAll) {
                matches.add(task);
            }
        }

        return matches;
    }

    // Moves a task to its new category when its category changes.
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

    // Removes a task from storage and its category.
    public void deleteTask(Task task){
        tasks.remove(task);

        String category = task.getCategory();
        tasksByCategory.get(category).remove(task);

        if(tasksByCategory.get(category).isEmpty()){
            tasksByCategory.remove(category);
        }
    }

    // loads the current user's saved tasks. Once loaded, remakes task list and category groups
    public void loadTasks() throws IOException {
        ArrayList<Task> loadedTasks = fileStorage.loadTasks(taskFile);

        // Only replace existing data after loading succeeds.
        tasks.clear();
        tasksByCategory.clear();

        for (Task task : loadedTasks) {
            addTask(task);
        }
    }

    // saves current user's task list to their task file
    public void saveTasks() throws IOException {
        fileStorage.saveTasks(taskFile, tasks);
    }
}
