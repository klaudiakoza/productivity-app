/** Uses TaskService to display sorted tasks, filter by category,
 * and handle completion, editing, and removal. */

package com.productivity.ui;

import com.productivity.model.Task;
import com.productivity.service.TaskService;

import java.util.ArrayList;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;

public class TaskPanel extends VBox {

    private final TaskService taskService;

    private final ComboBox<String> categoryFilter = new ComboBox<>();

    private final TextField searchField = new TextField();

    public TaskPanel(TaskService taskService) {
        this.taskService = taskService;

        setSpacing(15);
        setPadding(new Insets(25));

        categoryFilter.getItems().addAll(
                "All categories", "School", "Work", "Personal"
        );
        categoryFilter.setValue("All categories");

        // refresh the displayed tasks when the selection changes
        categoryFilter.setOnAction(event -> refreshTasks());

        // keep the search text when the list refreshes
        searchField.setPromptText("Enter the exact task title...");

        // search when Enter is pressed
        searchField.setOnAction(event -> refreshTasks());

        refreshTasks();

    }
    // rebuild the displayed list using the current task data
    private void refreshTasks() {
        taskService.sortTasksByDueDateAndPriority(); // Sort by date, then priority
        getChildren().clear();

        // display the heading
        Label heading = new Label("My Tasks");
        getChildren().add(heading);

        // display the search and clear buttons
        Button searchButton = new Button("Search");
        searchButton.setStyle(
                "-fx-background-color: #1E73BE;" +
                        "-fx-text-fill: white;"
        );
        searchButton.setOnAction(event -> refreshTasks());

        Button clearButton = new Button("Clear");
        clearButton.setStyle(
                "-fx-background-color: #E5E7EB;" +
                        "-fx-text-fill: #374151;"
        );
        clearButton.setOnAction(event -> {
            searchField.clear();
            refreshTasks();
        });

        // arrange the text field and buttons horizontally
        HBox searchBar = new HBox(
                10, searchField, searchButton, clearButton
        );
        getChildren().add(searchBar);

        // display the category filter above the task cards
        getChildren().addAll(
                new Label("Filter by category"),
                categoryFilter
        );

        // copy the already-sorted list of tasks
        ArrayList<Task> displayedTasks =
                new ArrayList<>(taskService.getAllTasks());

        String selectedCategory = categoryFilter.getValue();

        if (!"All categories".equals(selectedCategory)) {
            // Ask the repository's HashMap for this category's tasks
            ArrayList<Task> categoryTasks =
                    taskService.getTasksByCategory(selectedCategory);

            if (categoryTasks == null) {
                displayedTasks.clear();
            } else {
                // Keep only tasks belonging to the selected category
                displayedTasks.retainAll(categoryTasks);
            }
        }

        // aearch within the selected category's results
        String searchTitle = searchField.getText().trim();

        if (!searchTitle.isEmpty()) {
            Task found = taskService.findTaskByTitle(searchTitle);

            if (found != null && displayedTasks.contains(found)) {
                displayedTasks.clear();
                displayedTasks.add(found);
            } else {
                displayedTasks.clear();
            }
        }
        if (displayedTasks.isEmpty()) {
            getChildren().add(
                    new Label("No tasks to display for this selection.")
            );
        }

        for (Task task : displayedTasks) {
            CheckBox completedBox = new CheckBox(task.getTitle());
            completedBox.setSelected(task.isCompleted());

            // use the service to update the task's completion status
            completedBox.setOnAction(event ->
                    taskService.markTaskCompleted(
                            task.getTitle(),
                            completedBox.isSelected()
                    )
            );

            Label details = new Label(
                    task.getCategory() + " | "
                            + task.getPriority() + " | Due: "
                            + task.getDueDate()
            );

            // create a Remove button for this task
            Button removeButton = new Button("Remove");
            removeButton.setStyle(
                    "-fx-background-color: #B93838;" +
                            "-fx-text-fill: white;"
            );

            // run these instructions when the button is clicked
            removeButton.setOnAction(event -> {
                taskService.deleteTask(task.getTitle());
                refreshTasks();
            });

            // create an edit button for the task's title
            Button editButton = new Button("Edit");
            editButton.setStyle(
                    "-fx-background-color: #326C95;" +
                            "-fx-text-fill: white;"
            );
            editButton.setOnAction(event -> editTask(task));

            // include the button in the task card
            VBox taskCard = new VBox(
                    5, completedBox, details, removeButton, editButton);

            taskCard.setPadding(new Insets(12));
            taskCard.getStyleClass().add("content-card");

            getChildren().add(taskCard);
        }
    }

    // open a form to edit the task's title, priority, date, and category
    private void editTask(Task task) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(getScene().getWindow());
        dialog.setTitle("Edit Task");

        // fill each input with the task's current value
        TextField titleField = new TextField(task.getTitle());

        ComboBox<String> priorityBox = new ComboBox<>();
        priorityBox.getItems().addAll("Low", "Medium", "High");
        priorityBox.setValue(task.getPriority());

        DatePicker dueDatePicker = new DatePicker(task.getDueDate());

        ComboBox<String> categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll("School", "Work", "Personal");
        categoryBox.setValue(task.getCategory());

        // arrange the labels and inputs vertically
        VBox form = new VBox(
                10,
                new Label("Title"),
                titleField,
                new Label("Priority"),
                priorityBox,
                new Label("Due Date"),
                dueDatePicker,
                new Label("Category"),
                categoryBox
        );
        form.setPadding(new Insets(20));

        dialog.getDialogPane().setContent(form);

        // Add Save and Cancel buttons
        ButtonType saveButtonType = new ButtonType(
                "Save", ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButtonType, ButtonType.CANCEL
        );

        // keep the form open if required information is missing
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #B93838;");
        errorLabel.setWrapText(true);
        form.getChildren().add(errorLabel);

        Button saveButton = (Button) dialog.getDialogPane()
                .lookupButton(saveButtonType);

        saveButton.addEventFilter(
                javafx.event.ActionEvent.ACTION,
                event -> {
                    if (titleField.getText().trim().isEmpty()
                            || priorityBox.getValue() == null
                            || dueDatePicker.getValue() == null
                            || categoryBox.getValue() == null) {
                        errorLabel.setText(
                                "Enter a title and select a priority, date, and category."
                        );
                        event.consume();
                    }
                }
        );

        // update the task only when Save is selected
        dialog.showAndWait().ifPresent(result -> {
            if (result == saveButtonType) {
                taskService.updateTask(
                        task.getTitle(),
                        titleField.getText().trim(),
                        task.getDescription(),
                        categoryBox.getValue(),
                        priorityBox.getValue(),
                        dueDatePicker.getValue()
                );

                refreshTasks();
            }
        });
    }
}
