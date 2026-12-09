
/** Displays the shared form for adding or editing a task through TaskService. */

package com.productivity.ui;

import com.productivity.model.Category;
import com.productivity.model.Task;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.DateCell;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import com.productivity.service.TaskService;

import java.io.IOException;
import java.time.LocalDate;
import javafx.scene.control.TextArea;

public class AddNewTaskPanel extends VBox {
    private static final String BUTTON_STYLE = "-fx-text-fill: white;"
            + "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 8px;"
            + "-fx-cursor: hand;";
    private static final String PRIMARY_BUTTON_STYLE = "-fx-background-color: #1E73BE;" + BUTTON_STYLE;
    private static final String CANCEL_BUTTON_STYLE = "-fx-background-color: #B93838;" + BUTTON_STYLE;

    // Task input
    private TextField taskNameField;

    // Category dropdown
    private ComboBox<Category> categoryBox;

    // Due date
    private DatePicker dueDatePicker;

    private TextArea descriptionField;
    private ComboBox<String> priorityBox;
    private final TaskService taskService;
    private final Task taskToEdit;
    private final Label errorLabel = new Label();

    // Constructor
    public AddNewTaskPanel(TaskService taskService) {
        this(taskService, null);
    }

    // A null task opens a blank form; an existing task opens the same form for editing
    public AddNewTaskPanel(TaskService taskService, Task taskToEdit) {
        this.taskService = taskService;
        this.taskToEdit = taskToEdit;

        setSpacing(15);
        setPadding(new Insets(25));

        // PANEL TITLE
        Label title = new Label(taskToEdit == null ? "Add New Task" : "Edit Task");
        title.setStyle(
                "-fx-font-size: 24px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #222222;"
        );

        // TASK NAME
        Label taskNameLabel = new Label("Task Name");

        taskNameField = new TextField();
        taskNameField.setPromptText("Enter task name...");
        taskNameField.setPrefHeight(40);

        // DESCRIPTION
        Label descriptionLabel = new Label("Description");

        descriptionField = new TextArea();
        descriptionField.setPromptText("Describe your task...");
        descriptionField.setPrefRowCount(3);
        descriptionField.setWrapText(true);
        descriptionField.setMaxWidth(Double.MAX_VALUE);

        // PRIORITY
        Label priorityLabel = new Label("Priority");

        priorityBox = new ComboBox<>();
        priorityBox.getItems().addAll("Low", "Medium", "High");
        priorityBox.setPromptText("Select priority");
        priorityBox.setMaxWidth(Double.MAX_VALUE);
        priorityBox.setPrefHeight(40);

        // CATEGORY
        Label categoryLabel = new Label("Category");

        categoryBox = new ComboBox<>();

        categoryBox.getItems().addAll(
                new Category(1, "School", "#ADD8E6"),
                new Category(2, "Work", "#90EE90"),
                new Category(3, "Personal", "#FFB6C1")
        );

        categoryBox.setPromptText("Select category");
        categoryBox.setMaxWidth(Double.MAX_VALUE);
        categoryBox.setPrefHeight(40);

        // DUE DATE
        Label dueDateLabel = new Label("Due Date");
        dueDatePicker = new DatePicker();

        // disable dates the form will reject
        dueDatePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || !isAllowedDueDate(date));
            }
        });
        dueDatePicker.setPromptText("Choose due date");
        dueDatePicker.setMaxWidth(Double.MAX_VALUE);
        dueDatePicker.setPrefHeight(40);

        // ADD TASK BUTTON
        Button addTaskButton = new Button(taskToEdit == null ? "Add Task" : "Save");

        addTaskButton.setPrefWidth(150);
        addTaskButton.setPrefHeight(40);

        addTaskButton.setStyle(PRIMARY_BUTTON_STYLE);

        // BUTTON ACTION
        addTaskButton.setOnAction(event -> addTask());

        Button cancelButton = new Button("Cancel");
        cancelButton.setPrefHeight(40);
        cancelButton.setStyle(CANCEL_BUTTON_STYLE);
        cancelButton.setOnAction(event -> getScene().getWindow().hide());
        HBox buttons = new HBox(10, cancelButton, addTaskButton);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        // keep the error message out of the layout until it is needed
        errorLabel.setStyle("-fx-text-fill: #B93838;");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        // Fill the shared form when editing an existing task
        if (taskToEdit != null) {
            taskNameField.setText(taskToEdit.getTitle());
            descriptionField.setText(taskToEdit.getDescription());
            priorityBox.setValue(taskToEdit.getPriority());
            dueDatePicker.setValue(taskToEdit.getDueDate());
            // match the saved category name to an option in the dropdown
            for (Category category : categoryBox.getItems()) {
                if (category.getName().equals(taskToEdit.getCategory())) {
                    categoryBox.setValue(category);
                    break;
                }
            }
        }

        // ADD EVERYTHING TO PANEL
        getChildren().addAll(
                title,
                taskNameLabel,
                taskNameField,
                descriptionLabel,
                descriptionField,
                categoryLabel,
                categoryBox,
                priorityLabel,
                priorityBox,
                dueDateLabel,
                dueDatePicker,
                errorLabel,
                buttons
        );

        setStyle("-fx-background-color: #EAF5FF;");
    }

    private boolean isAllowedDueDate(LocalDate date) {
        // An overdue task can keep its original due date when edited.
        return date != null && (!date.isBefore(LocalDate.now())
                || (taskToEdit != null && date.equals(taskToEdit.getDueDate())));
    }

    // ADD TASK METHOD
    private void addTask() {

        String taskName = taskNameField.getText();
        String description = descriptionField.getText();

        Category selectedCategory = categoryBox.getValue();
        String priority = priorityBox.getValue();

        LocalDate dueDate = dueDatePicker.getValue();

        // VALIDATION
        if (taskName == null || taskName.trim().isEmpty()) {
            showError("Please enter a task name.");
            return;
        }

        if (taskName.trim().length() > 50) {
            showError("Task name must be 50 characters or fewer.");
            return;
        }

        if (description != null && description.length() > 250) {
            showError("Description must be 500 characters or fewer.");
            return;
        }

        if (selectedCategory == null) {
            showError("Please select a category.");
            return;
        }

        if (priority == null) {
            showError("Please select a priority.");
            return;
        }

        if (dueDate == null) {
            showError("Please select a due date.");
            return;
        }

        // check the date again in case it was typed into the field
        if (!isAllowedDueDate(dueDate)) {
            showError("Please choose today or a future date.");
            return;
        }

        // save edits to the existing task or add a new one
        try {
            if (taskToEdit != null) {
                taskService.updateTask(
                        taskToEdit.getId(),
                        taskName.trim(),
                        description,
                        selectedCategory.getName(),
                        priority,
                        dueDate
                );

                getScene().getWindow().hide();
                return;
            }

            taskService.addTask(
                    taskName.trim(),
                    description,
                    selectedCategory.getName(),
                    priority,
                    dueDate
            );

            System.out.println("Task successfully added!");
            System.out.println("Title: " + taskName.trim());
            System.out.println("Category: " + selectedCategory.getName());
            System.out.println("Priority: " + priority);

            showSuccess(taskName.trim());

        } catch (IOException exception) {
            showError(
                    "The change is in memory, but could not be saved:\n"
                            + exception.getMessage()
            );
        }
    }

    // Use the same window dimensions and scrolling for both Add and Edit
    public static void showWindow(TaskService taskService, Task task,
                                  Window owner, Runnable onClose) {
        AddNewTaskPanel form = new AddNewTaskPanel(taskService, task);

        // keep the parent window inactive while the form is open
        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setTitle(task == null ? "Add New Task" : "Edit Task");
        Scene scene = new Scene(scrollableForm(form), 450, 650);
        scene.getStylesheets().add(
                AddNewTaskPanel.class.getResource("/task-calendar.css").toExternalForm()
        );
        stage.setScene(scene);
        // let the parent view refresh when the form closes
        stage.setOnHidden(event -> onClose.run());
        stage.show();
    }

    private static ScrollPane scrollableForm(AddNewTaskPanel form) {
        ScrollPane scrollPane = new ScrollPane(form);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #EAF5FF; -fx-background-color: #EAF5FF;");
        return scrollPane;
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    // replace the form with a confirmation and a shortcut to add another task
    private void showSuccess(String taskTitle) {
        Label message = new Label("Task successfully added!");
        message.setWrapText(true);
        message.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;"
                + "-fx-text-fill: #247044;");

        Label details = new Label(taskTitle);
        details.setWrapText(true);

        Button closeButton = new Button("Close");
        closeButton.setStyle(CANCEL_BUTTON_STYLE);
        closeButton.setOnAction(event -> getScene().getWindow().hide());

        Button addAnotherButton = new Button("+ Add Another Task");
        addAnotherButton.setStyle(PRIMARY_BUTTON_STYLE);
        // open a blank form in the same window
        addAnotherButton.setOnAction(event ->
                getScene().setRoot(scrollableForm(new AddNewTaskPanel(taskService)))
        );

        setAlignment(Pos.CENTER);
        getChildren().setAll(message, details, closeButton, addAnotherButton);
    }
}
