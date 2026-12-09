/** Uses TaskService to display sorted tasks, filter by category,
 * and handle completion, editing, and removal. */

package com.productivity.ui;

import com.productivity.model.Task;
import com.productivity.service.TaskService;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;

import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;

public class TaskPanel extends ScrollPane {
    private static final PseudoClass COMPLETED = PseudoClass.getPseudoClass("completed");
    private static final PseudoClass OVERDUE = PseudoClass.getPseudoClass("overdue");
    private final VBox taskContent = new VBox(15);

    private final TaskService taskService;

    private final ComboBox<String> categoryFilter = new ComboBox<>();

    private final TextField searchField = new TextField();

    public TaskPanel(TaskService taskService) {
        this.taskService = taskService;

        // Display taskContent inside the scroll pane
        getStyleClass().add("task-panel");
        setContent(taskContent);
        setFitToWidth(true);
        setHbarPolicy(ScrollBarPolicy.NEVER);
        setVbarPolicy(ScrollBarPolicy.AS_NEEDED);
        setStyle("-fx-background: #DCEEFF; -fx-background-color: #DCEEFF;");

        taskContent.setSpacing(25);
        taskContent.setPadding(new Insets(35));
        taskContent.setAlignment(Pos.TOP_LEFT);
        taskContent.setStyle("-fx-background-color: #DCEEFF;");

        categoryFilter.getItems().addAll(
                "All categories", "School", "Work", "Personal"
        );
        categoryFilter.setValue("All categories");

        // refresh the displayed tasks when the selection changes
        categoryFilter.setOnAction(event -> refreshTasks());

        // keep the search text when the list refreshes
        searchField.setPromptText("Search keywords in titles or descriptions...");
        searchField.setPrefWidth(400);

        // search when Enter is pressed
        searchField.setOnAction(event -> refreshTasks());

        refreshTasks();

    }
    // rebuild the displayed list using the current task data
    private void refreshTasks() {
        taskService.sortTasksByDueDateAndPriority(); // Sort by date, then priority
        taskContent.getChildren().clear();

        // display the heading
        Label heading = new Label("My Tasks");

        heading.setStyle(
                "-fx-font-family: 'Plus Jakarta Sans';" +
                        "-fx-font-size: 28px; " +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #222222;");

        taskContent.getChildren().add(heading);

        // add new task
        Button addTaskButton = new Button("+ Add");
        addTaskButton.setStyle(
                "-fx-background-color: #1E73BE;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;"
        );

        // refresh the list after the add task window closes
        addTaskButton.setOnAction(event ->
                AddNewTaskPanel.showWindow(
                        taskService,
                        null,
                        getScene().getWindow(),
                        this::refreshTasks
                )
        );
        taskContent.getChildren().add(addTaskButton);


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
        taskContent.getChildren().add(searchBar);

        // display the category filter above the task cards
        taskContent.getChildren().addAll(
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

            // a missing category entry means there are no matching tasks
            if (categoryTasks == null) {
                displayedTasks.clear();
            } else {
                // Keep only tasks belonging to the selected category
                displayedTasks.retainAll(categoryTasks);
            }
        }

        // keep keyword matches within the selected category, preserving the sorted order
        String searchQuery = searchField.getText().trim();

        if (!searchQuery.isEmpty()) {
            displayedTasks.retainAll(taskService.searchTasks(searchQuery));
        }
        if (displayedTasks.isEmpty()) {
            taskContent.getChildren().add(
                    new Label("No tasks to display for this selection.")
            );
        }

        LocalDate today = LocalDate.now();
        for (Task task : displayedTasks) {
            CheckBox completedBox = new CheckBox(task.getTitle());
            completedBox.setSelected(task.isCompleted());

            // use the service to update the task's completion status
            completedBox.setOnAction(event -> {
                try {
                    taskService.markTaskCompleted(
                            task.getId(),
                            completedBox.isSelected()
                    );
                } catch (IOException exception) {
                    new Alert(
                            Alert.AlertType.ERROR,
                            "Could not save completion status:\n"
                                    + exception.getMessage()
                    ).showAndWait();
                }
            });

            Label details = new Label(
                    task.getCategory() + " | Importance: "
                            + task.getPriority() + " | Due: "
                            + task.getDueDate()
            );
            HBox detailsRow = new HBox(8, details);
            detailsRow.setAlignment(Pos.CENTER_LEFT);
            // hide the overdue label when the task is checked off
            LocalDate dueDate = task.getDueDate();
            boolean pastDue = dueDate != null && dueDate.isBefore(today);
            if (pastDue) {
                Label overdueLabel = new Label("Overdue");
                overdueLabel.getStyleClass().add("overdue-label");
                overdueLabel.visibleProperty().bind(completedBox.selectedProperty().not());
                // let the details row reclaim the label's space when it is hidden
                overdueLabel.managedProperty().bind(overdueLabel.visibleProperty());
                detailsRow.getChildren().add(overdueLabel);
            }

            // create a Remove button for this task
            Button removeButton = new Button("Remove");
            removeButton.setStyle(
                    "-fx-background-color: #B93838;" +
                            "-fx-text-fill: white;"
            );

            // run these instructions when the button is clicked
            removeButton.setOnAction(event -> {
                try {
                    taskService.deleteTask(task.getId());
                } catch (IOException exception) {
                    new Alert(
                            Alert.AlertType.ERROR,
                            "The task was removed in memory, but saving failed:\n"
                                    + exception.getMessage()
                    ).showAndWait();
                }
                // refresh even if saving fails because the task was removed from memory
                refreshTasks();
            });

            // create an edit button for the task's title
            Button editButton = new Button("Edit");
            editButton.setStyle(
                    "-fx-background-color: #1E73BE;" +
                            "-fx-text-fill: white;"
            );
            editButton.setOnAction(event -> editTask(task));

            Label descriptionLabel = new Label(task.getDescription());
            descriptionLabel.setWrapText(true);

            VBox taskCard = new VBox(
                    5, completedBox, descriptionLabel, detailsRow, removeButton, editButton);

            taskCard.setPadding(new Insets(12));
            taskCard.getStyleClass().add("content-card");
            // reuse the calendar colors for task priority
            if ("High".equals(task.getPriority())) {
                taskCard.getStyleClass().add("calendar-priority-high");
            } else if ("Medium".equals(task.getPriority())) {
                taskCard.getStyleClass().add("calendar-priority-medium");
            } else if ("Low".equals(task.getPriority())) {
                taskCard.getStyleClass().add("calendar-priority-low");
            }

            // update the card style when the checkbox changes
            taskCard.pseudoClassStateChanged(COMPLETED, task.isCompleted());
            taskCard.pseudoClassStateChanged(OVERDUE, pastDue && !task.isCompleted());
            completedBox.selectedProperty().addListener((observable, wasSelected, isSelected) -> {
                taskCard.pseudoClassStateChanged(COMPLETED, isSelected);
                taskCard.pseudoClassStateChanged(OVERDUE, pastDue && !isSelected);
            });

            taskContent.getChildren().add(taskCard);
        }
    }

    // Reuse the Add Task form with the selected task's existing values
    private void editTask(Task task) {
        AddNewTaskPanel.showWindow(
                taskService, task, getScene().getWindow(), this::refreshTasks
        );
    }
}
