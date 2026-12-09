
/** Displays task counts, today's tasks, upcoming deadlines, and an add-task shortcut. */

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
import java.time.temporal.ChronoUnit;
import java.util.Locale;

public class DashboardPanel extends VBox {
    private TaskService taskService;
    private Label inProgressNumber;
    private Label completedNumber;
    private final Label overdueNumber;
    private VBox todayTasksSection;
    private VBox upcomingDeadlinesSection;

    public DashboardPanel(TaskService taskService) {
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

        VBox addTaskCard = createActionCard("+", "Add New Task");
        addTaskCard.getStyleClass().add("add-task-card");
        // open New Task window when clicked
        addTaskCard.setOnMouseClicked(event ->
                AddNewTaskPanel.showWindow(
                        taskService, null, getScene().getWindow(), this::updateCounters
                )
        );

        quickActionsSection.getChildren().addAll(
                new HBox(addTaskCard)
        );

        getChildren().add(quickActionsSection);
        updateCounters();
    }
    // refresh the totals and task lists using the current tasks
    public void updateCounters() {
        LocalDate today = LocalDate.now();
        int inProgress = 0;
        int completed = 0;
        int overdue = 0;

        // count overdue tasks in the in-progress total too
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

    // show tasks due today and unfinished tasks due in the next seven days
    private void updateTaskSections(LocalDate today) {
        // reset both lists to their headings before adding fresh task rows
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
                // save the checkbox change and refresh the dashboard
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
                long daysUntilDue = ChronoUnit.DAYS.between(today, dueDate);
                String dayUnit = daysUntilDue == 1 ? "day" : "days";
                Label deadline = new Label(task.getTitle() + " — Due in " + daysUntilDue + " " + dayUnit);
                deadline.setWrapText(true);
                upcomingDeadlinesSection.getChildren().add(deadline);
            }
        }

        // a list with only its heading needs an empty message
        if (todayTasksSection.getChildren().size() == 1) {
            todayTasksSection.getChildren().add(new Label("No tasks due today."));
        }
        if (upcomingDeadlinesSection.getChildren().size() == 1) {
            upcomingDeadlinesSection.getChildren().add(new Label("No upcoming deadlines."));
        }
    }

    private VBox createActionCard(String icon, String title) {
        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("action-card-icon");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("action-card-title");

        VBox card = new VBox(8, iconLabel, titleLabel);
        card.getStyleClass().addAll("card-shadow", "action-card");
        card.setPadding(new Insets(20));
        card.setPrefWidth(220);
        return card;
    }
}
