/**
 * Main entry point of the UI.
 * Initializes the JavaFX application and sets up the main window.
 */
package com.productivity.ui;

import javafx.application.Application;
import com.productivity.repository.TaskRepository;
import com.productivity.service.TaskService;

import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import com.productivity.ui.DashboardPanel;

public class MainFrame extends Application {
    public void start(Stage stage) {

        BorderPane root = new BorderPane();

        // create shared repository
        TaskRepository taskRepository = new TaskRepository();

        // create a task service that uses a shared repository
        TaskService taskService = new TaskService(taskRepository);

        // create a dashboard in the center
        DashboardPanel dashboard = new DashboardPanel(
                taskService,
                () -> root.setCenter(new TaskPanel(taskService))
        );

        root.setCenter(dashboard);

        // create calendar panel
        CalendarPanel calendar = new CalendarPanel(taskService);

        // create sidebar on the left side
        SidebarPanel sidebar = new SidebarPanel(
                () -> {
                    root.setCenter(new TaskPanel(taskService));
                },
                () -> {
                    dashboard.updateCounters();
                    root.setCenter(dashboard);
                },
                () -> {
                    root.setCenter(new CalendarPanel(taskService));
                }
        );
        root.setLeft(sidebar);

        // window size
        Scene scene = new Scene(root, 1200, 800);

        scene.getStylesheets().add(
                getClass().getResource("/style.css").toExternalForm()
        );
        scene.getStylesheets().add(
                getClass().getResource("/task-calendar.css").toExternalForm()
        );

        stage.setTitle("Better Tasks: Your Productivity Tool");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
