package com.productivity.service;

public class TaskValidationService {
    // Checks that the task title is not empty.
    public boolean isValidTitle(String title){
        return title != null && !title.trim().isEmpty();
    }

    // Checks that the task category is not empty.
    public boolean isValidCategory(String category) {
        return category != null && !category.trim().isEmpty();
    }

    // Checks that the priority is High, Medium, or Low.
    public boolean isValidPriority(String priority) {
        return priority != null && (priority.equals("High") ||
                                    priority.equals("Medium") ||
                                    priority.equals("Low"));
    }
}
