package com.productivity.ui;
import com.productivity.service.TaskService;
import com.productivity.model.Task;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import javafx.scene.control.DatePicker;

public class CalendarPanel extends VBox {

    // store a reference to the shared task service
    private final TaskService taskService;

    // hold the tasks displayed for the selected date
    private final VBox tasksForDate = new VBox(10);

    public CalendarPanel(TaskService taskService) {
        this.taskService = taskService;

        // set calendar layout
        setSpacing(25);
        setPadding(new Insets(35));
        setAlignment(Pos.TOP_LEFT);

        Label heading = new Label("Calendar");
        heading.setStyle(
                "-fx-font-family: 'Plus Jakarta Sans';" +
                        "-fx-font-size: 28px; " +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #222222;");

        getChildren().add(heading);
        DatePicker datePicker = new DatePicker(LocalDate.now());

        // refresh the task list when the selected date changes
        datePicker.setOnAction(event ->
                showTasksForDate(datePicker.getValue())
        );

        getChildren().addAll(
                new Label("Choose a date"),
                datePicker,
                tasksForDate
        );

        // Initially display today's tasks
        showTasksForDate(datePicker.getValue());

    }

    // Display tasks whose due date matches the selected date
    private void showTasksForDate(LocalDate selectedDate) {
        tasksForDate.getChildren().clear();

        if (selectedDate == null) {
            tasksForDate.getChildren().add(
                    new Label("Please choose a date.")
            );
            return;
        }

        tasksForDate.getChildren().add(
                new Label("Tasks due: " + selectedDate)
        );

        int matchingTasks = 0;

        for (Task task : taskService.getAllTasks()) {
            if (selectedDate.equals(task.getDueDate())) {
                String status = task.isCompleted()
                        ? "Completed"
                        : "In progress";

                Label taskLabel = new Label(
                        task.getTitle() + " | "
                                + task.getCategory() + " | "
                                + task.getPriority() + " | "
                                + status
                );
                taskLabel.setWrapText(true);

                tasksForDate.getChildren().add(taskLabel);
                matchingTasks++;
            }
        }

        if (matchingTasks == 0) {
            tasksForDate.getChildren().add(
                    new Label("No tasks due on this date.")
            );
        }
    }
}