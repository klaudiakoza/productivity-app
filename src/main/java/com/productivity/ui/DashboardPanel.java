
/** Displays task counts, today's tasks, upcoming deadlines, and shortcuts. */

package com.productivity.ui;

import com.productivity.service.TaskService;
import com.productivity.model.Task;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DashboardPanel extends VBox {
    private TaskService taskService;
    private Label inProgressNumber;
    private Label completedNumber;
    private final Label overdueNumber;
    private VBox todayTasksSection;
    private VBox upcomingDeadlinesSection;

    public DashboardPanel(TaskService taskService, Runnable openTaskPanel) {
        this.taskService = taskService;

        // set dashboard layout
        setSpacing(25);
        setPadding(new Insets(35));
        setAlignment(Pos.TOP_LEFT);

        Label heading = new Label("My Dashboard");
        heading.setStyle(
                "-fx-font-family: 'Plus Jakarta Sans';" +
                        "-fx-font-size: 28px; " +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #222222;"
        );

        // display today's date below the heading
        String todayDate = LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.ENGLISH)
        );
        Label dateLabel = new Label("Today is " + todayDate);
        dateLabel.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-text-fill: #888888;"
        );

        getChildren().add(heading);
        getChildren().add(dateLabel);


        //SUMMARY CARDS SECTION
        // create a horizontal layout for task summary cards
        HBox summaryBox = new HBox();
        summaryBox.setSpacing(15);

        inProgressNumber = new Label("0");
        inProgressNumber.setStyle(
                "-fx-font-family: 'Arial';" +
                "-fx-font-size: 28px; " +
                "-fx-font-weight: bold;");
        inProgressNumber.setMinWidth(60);
        Label inProgressTitle = new Label("In Progress");
        VBox inProgressCard = new VBox(inProgressNumber, inProgressTitle);
        inProgressCard.getStyleClass().add("dashboard-summary-card");
        inProgressCard.setPadding(new Insets(20));
        inProgressCard.setSpacing(8);
        inProgressCard.setPrefWidth(180);
        inProgressCard.setStyle(
                "-fx-background-color: #EAF5FF;" +
                        "-fx-background-radius: 8;"
        );

        completedNumber = new Label("0");
        completedNumber.setStyle(
                "-fx-font-family: 'Arial';" +
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;");
        completedNumber.setMinWidth(60);
        Label completedTitle = new Label("Completed");
        VBox completedCard = new VBox(completedNumber, completedTitle);
        completedCard.getStyleClass().addAll("dashboard-summary-card", "completed-summary-card");
        completedCard.setPadding(new Insets(20));
        completedCard.setSpacing(8);
        completedCard.setPrefWidth(180);

        overdueNumber = new Label("0");
        overdueNumber.setStyle(
                "-fx-font-family: 'Arial';" +
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;");
        overdueNumber.setMinWidth(60);
        Label overdueTitle = new Label("Overdue");
        VBox overdueCard = new VBox(8, overdueNumber, overdueTitle);
        overdueCard.getStyleClass().add("dashboard-summary-card");
        overdueCard.setPadding(new Insets(20));
        overdueCard.setPrefWidth(180);
        overdueCard.setStyle("-fx-background-color: #FBE4E4; -fx-background-radius: 8;");

        summaryBox.getChildren().addAll(
                inProgressCard,
                completedCard,
                overdueCard
        );

        getChildren().add(summaryBox);

        // TODAY'S TASKS SECTION
        todayTasksSection = new VBox(15);
        todayTasksSection.setPadding(new Insets(20));
        todayTasksSection.getStyleClass().add("content-card");

        // UPCOMING DEADLINES SECTION
        upcomingDeadlinesSection = new VBox(10);
        upcomingDeadlinesSection.setPadding(new Insets(20));
        upcomingDeadlinesSection.getStyleClass().add("content-card");

        getChildren().addAll(todayTasksSection, upcomingDeadlinesSection);


        // QUICK ACTIONS SECTION
        VBox quickActionsSection = new VBox(15);

        Label quickActionsHeading = new Label("Quick Actions");
        quickActionsHeading.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #222222;"
        );

        // create action cards
        HBox actionCards = new HBox(15);

        VBox addTaskCard = createActionCard(
                "+",
                "Add New Task",
                "#1E73BE",
                "#FFFFFF"
        );
        addTaskCard.getStyleClass().add("add-task-card");
        // open New Task window when clicked
        addTaskCard.setOnMouseClicked(event ->
                AddNewTaskPanel.showWindow(
                        taskService, null, getScene().getWindow(), this::updateCounters
                )
        );

        addTaskCard.setStyle(
                "-fx-background-color: #1E73BE;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
        );

        addTaskCard.setOnMouseEntered(e ->
                addTaskCard.setStyle(
                        "-fx-background-color: #185C98;" +
                                "-fx-background-radius: 8;" +
                                "-fx-cursor: hand;"
                )
        );

        addTaskCard.setOnMouseExited(e ->
                addTaskCard.setStyle(
                        "-fx-background-color: #1E73BE;" +
                                "-fx-background-radius: 8;" +
                                "-fx-cursor: hand;"
                )
        );

        VBox viewTasksCard = createActionCard(
                "☷",
                "Manage Your Tasks",
                "#EAF3FF",
                "#3976BA"
        );

        viewTasksCard.setOnMouseClicked(e -> openTaskPanel.run());
        viewTasksCard.setStyle(
                viewTasksCard.getStyle() + "-fx-cursor: hand;"
        );

        actionCards.getChildren().addAll(
                addTaskCard,
                viewTasksCard
        );

        quickActionsSection.getChildren().addAll(
                quickActionsHeading,
                actionCards
        );

        getChildren().add(quickActionsSection);
        updateCounters();
    }
    public void updateCounters() {
        LocalDate today = LocalDate.now();
        int inProgress = 0;
        int completed = 0;
        int overdue = 0;

        for (Task task : taskService.getAllTasks()) {
            if (task.isCompleted()) {
                completed++;
                continue;
            }
            inProgress++;
            LocalDate dueDate = task.getDueDate();
            if (dueDate != null && dueDate.isBefore(today)) {
                overdue++;
            }
        }

        inProgressNumber.setText(String.valueOf(inProgress));
        completedNumber.setText(String.valueOf(completed));
        overdueNumber.setText(String.valueOf(overdue));
        updateTaskSections(today);
    }

    private void updateTaskSections(LocalDate today) {
        Label todayHeading = new Label("Today's Tasks");
        todayHeading.getStyleClass().add("heading");
        todayTasksSection.getChildren().setAll(todayHeading);

        Label deadlinesHeading = new Label("Upcoming Deadlines");
        deadlinesHeading.getStyleClass().add("heading");
        upcomingDeadlinesSection.getChildren().setAll(deadlinesHeading);

        LocalDate upcomingCutoff = today.plusDays(7);

        for (Task task : taskService.getAllTasks()) {
            LocalDate dueDate = task.getDueDate();
            if (dueDate == null) {
                continue;
            }

            if (dueDate.equals(today)) {
                CheckBox taskBox = new CheckBox(task.getTitle());
                taskBox.setSelected(task.isCompleted());
                taskBox.setWrapText(true);
                taskBox.setOnAction(event -> {
                    try {
                        taskService.markTaskCompleted(
                                task.getId(),
                                taskBox.isSelected()
                        );
                    } catch (IOException exception) {
                        new Alert(
                                Alert.AlertType.ERROR,
                                "Could not save completion status:\n"
                                        + exception.getMessage()
                        ).showAndWait();
                    }

                    updateCounters();
                });
                todayTasksSection.getChildren().add(taskBox);
            } else if (dueDate.isAfter(today)
                    && !dueDate.isAfter(upcomingCutoff)
                    && !task.isCompleted()) {
                Label deadline = new Label(task.getTitle() + " — Due: " + dueDate);
                deadline.setWrapText(true);
                upcomingDeadlinesSection.getChildren().add(deadline);
            }
        }

        if (todayTasksSection.getChildren().size() == 1) {
            todayTasksSection.getChildren().add(new Label("No tasks due today."));
        }
        if (upcomingDeadlinesSection.getChildren().size() == 1) {
            upcomingDeadlinesSection.getChildren().add(new Label("No upcoming deadlines."));
        }
    }

    private VBox createActionCard(String icon, String title,
                                  String backgroundColor,
                                  String textColor) {
        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: " + textColor + ";");

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: " + textColor + ";");

        VBox card = new VBox(8, iconLabel, titleLabel);
        card.getStyleClass().addAll("card-shadow", "action-card");
        card.setPadding(new Insets(20));
        card.setPrefWidth(220);
        card.setStyle("-fx-background-color: " + backgroundColor + ";"
                + "-fx-background-radius: 8;");

        return card;
    }
}
