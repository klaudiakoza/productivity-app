/** Handles adding, updating, deleting, sorting, and completing tasks using a task repository. */

package com.productivity.service;
import com.productivity.model.Task;
import com.productivity.repository.TaskRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

public class TaskService {
    private final TaskRepository taskRepository;

    // store the repository provided when this service is created
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    // create a task and store it in the repository
    public void addTask(String title, String description, String category, String priority, LocalDate dueDate)
            throws IOException {
        Task newTask = new Task(title, description, category, priority, dueDate);
        taskRepository.addTask(newTask);
        taskRepository.saveTasks();
    }

    // Find a task by its unique ID and update its details
    public void updateTask(UUID id, String newTitle, String description, String category, String priority, LocalDate dueDate)
            throws IOException {
        Task task = taskRepository.findTaskById(id);

        if (task != null) {
            String oldCategory = task.getCategory();

            task.setTitle(newTitle);
            task.setDescription(description);
            task.setCategory(category);
            task.setPriority(priority);
            task.setDueDate(dueDate);

            // update the category grouping after changing the task
            taskRepository.updateTaskCategory(task, oldCategory);
            taskRepository.saveTasks();
        }
    }

    // Find a task by its unique ID and remove it from the repository
    public void deleteTask(UUID id) throws IOException {
        Task task = taskRepository.findTaskById(id);

        if(task != null){
            taskRepository.deleteTask(task);
            taskRepository.saveTasks();
        }
    }

    // use insertion sort by due date, then priority for matching dates
    public void sortTasksByDueDateAndPriority(){
        ArrayList<Task> tasks = taskRepository.getAllTasks();
        for(int i = 1; i < tasks.size(); i++){
            Task task = tasks.get(i);

            int j = i - 1;

            while(j >= 0 && moveAfter(tasks.get(j), task)){
                tasks.set(j + 1, tasks.get(j));
                j--;
            }
            tasks.set(j + 1, task);
        }
    }

    // determine whether the left task belongs after the right task
    private boolean moveAfter(Task left, Task right) {
        LocalDate leftDate = left.getDueDate();
        LocalDate rightDate = right.getDueDate();

        if (leftDate == null && rightDate != null) {
            return true;
        }
        if (leftDate != null && rightDate == null) {
            return false;
        }
        if (leftDate != null && !leftDate.equals(rightDate)) {
            return leftDate.isAfter(rightDate);
        }
        return taskPriority(left.getPriority()) > taskPriority(right.getPriority());
    }

    // convert priority text into sorting rank
    private int taskPriority(String priority) {
        if ("High".equals(priority)) {
            return 1;
        }
        if ("Medium".equals(priority)) {
            return 2;
        }
        if ("Low".equals(priority)) {
            return 3;
        }
        return 4;
    }

    // Find a task by its unique ID and change its completion status
    public void markTaskCompleted(UUID id, boolean completed) throws IOException {
        Task task = taskRepository.findTaskById(id);

        if(task != null){
            task.setCompleted(completed);
            taskRepository.saveTasks();
        }
    }

    // allow the UI to search for a task by its exact title
    public Task findTaskByTitle(String title) {
        return taskRepository.findTaskByTitle(title);
    }

    // Return all tasks matching the search keywords
    public ArrayList<Task> searchTasks(String query) {
        return taskRepository.searchTasks(query);
    }

    // return all tasks
    public ArrayList<Task> getAllTasks() {
        return taskRepository.getAllTasks();
    }

    // return the tasks in the requested category
    public ArrayList<Task> getTasksByCategory(String category) {
        return taskRepository.getTasksByCategory(category);
    }
}
