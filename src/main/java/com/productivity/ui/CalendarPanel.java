/** Displays a month calendar and previews the tasks due on a hovered date. */

package com.productivity.ui;

import com.productivity.model.Task;
import com.productivity.service.TaskService;

import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

public class CalendarPanel extends VBox {

    private static final PseudoClass OVERDUE = PseudoClass.getPseudoClass("overdue");
    private static final PseudoClass COMPLETED = PseudoClass.getPseudoClass("completed");
    private final TaskService taskService;
    private final GridPane calendarGrid = new GridPane();
    private final Label monthLabel = new Label();
    private final VBox tasksForDate = new VBox(12);
    private final HashMap<LocalDate, ArrayList<Task>> tasksByDate = new HashMap<>();
    private YearMonth displayedMonth = YearMonth.now();

    public CalendarPanel(TaskService taskService) {
        this.taskService = taskService;

        setSpacing(20);
        setPadding(new Insets(30));

        Label heading = new Label("Calendar");
        heading.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #222222;");

        // add controls to browse months and return to today
        Button previousButton = new Button("‹");
        previousButton.setAccessibleText("Previous month");
        previousButton.setOnAction(event -> changeMonth(-1));

        Button nextButton = new Button("›");
        nextButton.setAccessibleText("Next month");
        nextButton.setOnAction(event -> changeMonth(1));

        Button todayButton = new Button("Today");
        todayButton.setOnAction(event -> {
            displayedMonth = YearMonth.now();
            renderMonth();
            showTasksForDate(LocalDate.now());
        });

        for (Button button : new Button[]{previousButton, nextButton, todayButton}) {
            button.setStyle("-fx-background-color: #1E73BE; -fx-text-fill: white;");
        }

        monthLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        monthLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(monthLabel, Priority.ALWAYS);
        HBox navigation = new HBox(10, previousButton, monthLabel, nextButton, todayButton);
        navigation.setAlignment(Pos.CENTER_LEFT);

        // give all seven weekdays equal space
        calendarGrid.setHgap(6);
        calendarGrid.setVgap(6);
        for (int column = 0; column < 7; column++) {
            ColumnConstraints constraints = new ColumnConstraints();
            constraints.setPercentWidth(100.0 / 7);
            constraints.setMinWidth(0);
            calendarGrid.getColumnConstraints().add(constraints);
        }

        VBox calendarCard = new VBox(18, navigation, calendarGrid);
        calendarCard.setPadding(new Insets(18));
        calendarCard.setMinWidth(0);
        calendarCard.setPrefWidth(600);
        calendarCard.getStyleClass().add("calendar-month-card");
        HBox.setHgrow(calendarCard, Priority.ALWAYS);

        // keep long task lists scrollable
        tasksForDate.setPadding(new Insets(12));
        ScrollPane taskScroll = new ScrollPane(tasksForDate);
        taskScroll.setFitToWidth(true);
        taskScroll.setPrefWidth(280);
        taskScroll.setMinWidth(200);
        taskScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        HBox content = new HBox(18, calendarCard, taskScroll);
        VBox.setVgrow(content, Priority.ALWAYS);
        getChildren().addAll(heading, content);

        renderMonth();
        showTasksForDate(LocalDate.now());
    }

    // move to another month and preview its first day
    private void changeMonth(int amount) {
        displayedMonth = displayedMonth.plusMonths(amount);
        renderMonth();
        showTasksForDate(displayedMonth.atDay(1));
    }

    // group current tasks by due date, then build all six possible calendar weeks
    private void renderMonth() {
        taskService.sortTasksByDueDateAndPriority();
        // rebuild the date lookup so the grid and preview use the latest tasks
        tasksByDate.clear();
        for (Task task : taskService.getAllTasks()) {
            if (task.getDueDate() != null) {
                tasksByDate.computeIfAbsent(task.getDueDate(), date -> new ArrayList<>()).add(task);
            }
        }

        monthLabel.setText(displayedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)));
        calendarGrid.getChildren().clear();
        String[] weekdays = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        for (int column = 0; column < weekdays.length; column++) {
            Label weekday = new Label(weekdays[column]);
            weekday.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E73BE;");
            weekday.setAlignment(Pos.CENTER);
            weekday.setMaxWidth(Double.MAX_VALUE);
            calendarGrid.add(weekday, column, 0);
        }

        // start the grid on the Monday of the first week
        LocalDate firstDay = displayedMonth.atDay(1);
        LocalDate gridStart = firstDay.minusDays(firstDay.getDayOfWeek().getValue() - 1);
        LocalDate today = LocalDate.now();
        for (int cell = 0; cell < 42; cell++) {
            LocalDate date = gridStart.plusDays(cell);
            ArrayList<Task> dayTasks = tasksByDate.get(date);
            int count = dayTasks == null ? 0 : dayTasks.size();

            Label dayNumber = new Label(String.valueOf(date.getDayOfMonth()));
            dayNumber.getStyleClass().add("calendar-day-number");

            // show the first task's title inside the calendar day
            String taskText = "";

            if (count > 0) {
                taskText = dayTasks.get(0).getTitle();

                if (count > 1) {
                    taskText += "\n+" + (count - 1) + " more";
                }
            }

            Label taskCount = new Label(taskText);
            taskCount.setWrapText(true);
            taskCount.setMaxWidth(Double.MAX_VALUE);
            taskCount.getStyleClass().add("calendar-task-count");
            VBox dayContent = new VBox(6, dayNumber, taskCount);
            dayContent.setMouseTransparent(true);

            Button dayButton = new Button();
            dayButton.setGraphic(dayContent);
            dayButton.setMinWidth(0);
            dayButton.setMaxWidth(Double.MAX_VALUE);
            dayButton.setPrefHeight(70);
            dayButton.setAlignment(Pos.TOP_LEFT);
            dayButton.getStyleClass().add("calendar-day");
            // dim dates from neighboring months and highlight today
            if (!YearMonth.from(date).equals(displayedMonth)) {
                dayButton.getStyleClass().add("calendar-outside-month");
            }
            if (date.equals(today)) {
                dayButton.getStyleClass().add("calendar-today");
            }
            // use overdue or completed styling before checking priority
            boolean overdue = false;
            boolean allCompleted = false;
            if (count > 0) {
                dayButton.getStyleClass().add("calendar-has-tasks");
                boolean pastDue = date.isBefore(today);
                allCompleted = true;
                // lower numbers mean higher priority among unfinished tasks
                int highestPriority = 4;
                for (Task task : dayTasks) {
                    if (task.isCompleted()) {
                        continue;
                    }
                    allCompleted = false;
                    if (pastDue) {
                        overdue = true;
                        break;
                    }
                    if ("High".equals(task.getPriority())) {
                        highestPriority = 1;
                    } else if ("Medium".equals(task.getPriority())) {
                        highestPriority = Math.min(highestPriority, 2);
                    } else if ("Low".equals(task.getPriority())) {
                        highestPriority = Math.min(highestPriority, 3);
                    }
                }
                if (overdue) {
                    dayButton.pseudoClassStateChanged(OVERDUE, true);
                } else if (allCompleted) {
                    dayButton.pseudoClassStateChanged(COMPLETED, true);
                } else if (highestPriority == 1) {
                    dayButton.getStyleClass().add("calendar-priority-high");
                } else if (highestPriority == 2) {
                    dayButton.getStyleClass().add("calendar-priority-medium");
                } else if (highestPriority == 3) {
                    dayButton.getStyleClass().add("calendar-priority-low");
                }
            }
            String taskSummary = count + (count == 1 ? " task" : " tasks");
            if (overdue) {
                taskSummary += ", overdue";
            } else if (allCompleted) {
                taskSummary += ", all complete";
            }
            // give screen readers the date and task summary together
            dayButton.setAccessibleText(date + ", " + taskSummary);

            // hover previews a day; clicking and keyboard focus work as well
            dayButton.setOnMouseEntered(event -> showTasksForDate(date));
            dayButton.setOnAction(event -> showTasksForDate(date));
            dayButton.focusedProperty().addListener((observable, wasFocused, focused) -> {
                if (focused) {
                    showTasksForDate(date);
                }
            });

            Tooltip tooltip = new Tooltip(taskSummary);
            tooltip.setShowDelay(Duration.millis(200));
            dayButton.setTooltip(tooltip);
            // use the remainder for the column and leave row zero for weekday names
            calendarGrid.add(dayButton, cell % 7, cell / 7 + 1);
        }
    }

    // preview the tasks due on the selected day
    private void showTasksForDate(LocalDate date) {
        tasksForDate.getChildren().clear();
        Label dateHeading = new Label(date.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.ENGLISH)));
        dateHeading.setWrapText(true);
        dateHeading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1E73BE;");
        tasksForDate.getChildren().add(dateHeading);

        ArrayList<Task> dayTasks = tasksByDate.get(date);
        if (dayTasks == null || dayTasks.isEmpty()) {
            tasksForDate.getChildren().add(new Label("No tasks due on this date."));
            return;
        }

        boolean pastDue = date.isBefore(LocalDate.now());
        for (Task task : dayTasks) {
            Label title = new Label(task.getTitle());
            title.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");
            Label description = new Label(task.getDescription());
            String categoryEmoji = "";
            if ("School".equals(task.getCategory())) {
                categoryEmoji = "🎓 ";
            } else if ("Work".equals(task.getCategory())) {
                categoryEmoji = "💼 ";
            } else if ("Personal".equals(task.getCategory())) {
                categoryEmoji = "🏠 ";
            }
            Label details = new Label(
                    categoryEmoji + task.getCategory() + " | Importance: " + task.getPriority()
            );
            Label status = new Label(task.isCompleted() ? "Completed" : "In progress");
            for (Label label : new Label[]{title, description, details, status}) {
                label.setWrapText(true);
            }
            VBox taskCard = new VBox(8, title, description, details, status);
            taskCard.setPadding(new Insets(16));
            taskCard.getStyleClass().add("calendar-task-card");

            // reuse the calendar tile colors for each task's priority
            if ("High".equals(task.getPriority())) {
                taskCard.getStyleClass().add("calendar-priority-high");
            } else if ("Medium".equals(task.getPriority())) {
                taskCard.getStyleClass().add("calendar-priority-medium");
                if (pastDue && !task.isCompleted()) {
                    taskCard.pseudoClassStateChanged(OVERDUE, true);
                    status.setText("Overdue");
                }
            } else if ("Low".equals(task.getPriority())) {
                taskCard.getStyleClass().add("calendar-priority-low");
            }
            tasksForDate.getChildren().add(taskCard);
        }
    }
}
