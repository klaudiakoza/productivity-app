/**
 * Main entry point of the UI.
 * Initializes the JavaFX application and sets up the main window.
 */
package com.productivity.ui;

import com.productivity.model.User;
import com.productivity.repository.UserRepository;
import javafx.application.Application;
import com.productivity.repository.TaskRepository;
import com.productivity.service.TaskService;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import com.productivity.ui.DashboardPanel;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Optional;

public class MainFrame extends Application {
    public void start(Stage stage) {
        // store profiles and task files in the project's data directory
        Path dataDirectory = Path.of("data").toAbsolutePath();

        try {
            Files.createDirectories(dataDirectory.resolve("tasks"));
        } catch (IOException exception) {
            new Alert(
                    Alert.AlertType.ERROR,
                    "Could not create the data directory:\n"
                            + exception.getMessage()
            ).showAndWait();

            javafx.application.Platform.exit();
            return;
        }

        UserRepository userRepository = new UserRepository(dataDirectory);
        User selectedUser;

        try {
            // load saved profiles before asking the user to create or open one
            userRepository.loadUsers();

            ArrayList<String> choices = new ArrayList<>();
            choices.add("Create a new profile");
            choices.add("Open an existing profile");

            ChoiceDialog<String> actionDialog = new ChoiceDialog<>(choices.getFirst(), choices);

            actionDialog.setTitle("User Profiles");
            actionDialog.setHeaderText("Welcome to Better Tasks");
            actionDialog.setContentText("Choose an action:");

            Optional<String> action = actionDialog.showAndWait();

            if (action.isEmpty()) {
                javafx.application.Platform.exit();
                return;
            }

            if (action.get().equals("Create a new profile")) {
                TextInputDialog usernameDialog = new TextInputDialog();
                usernameDialog.setTitle("Create Profile");
                usernameDialog.setHeaderText("Enter your username");

                Optional<String> username = usernameDialog.showAndWait();

                if (username.isEmpty()) {
                    javafx.application.Platform.exit();
                    return;
                }

                // create and save the new profile
                selectedUser = userRepository.createUser(username.get());

            } else {
                ArrayList<User> users = userRepository.getAllUsers();

                if (users.isEmpty()) {
                    new Alert(
                            Alert.AlertType.INFORMATION,
                            "No profiles exist yet. Restart and create a profile."
                    ).showAndWait();

                    javafx.application.Platform.exit();
                    return;
                }

                ChoiceDialog<User> userDialog = new ChoiceDialog<>(users.getFirst(), users);

                userDialog.setTitle("Open Profile");
                userDialog.setHeaderText("Select your profile");
                userDialog.setContentText("User:");

                Optional<User> selection = userDialog.showAndWait();

                if (selection.isEmpty()) {
                    javafx.application.Platform.exit();
                    return;
                }
                // use the saved profile so its ID reconnects to the correct task file
                selectedUser = selection.get();
            }
        } catch (IOException | IllegalArgumentException exception) {
            new Alert(
                    Alert.AlertType.ERROR,
                    exception.getMessage()
            ).showAndWait();
            javafx.application.Platform.exit();
            return;
        }

        BorderPane root = new BorderPane();

        // create shared repository
        TaskRepository taskRepository = new TaskRepository(selectedUser, dataDirectory);
        try {
            taskRepository.loadTasks();
        } catch (IOException exception) {
            new Alert(
                    Alert.AlertType.ERROR,
                    "Unable to load tasks:\n" + exception.getMessage()
            ).showAndWait();
            javafx.application.Platform.exit();
            return;
        }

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

        // Keep navigation highlighted even when a dashboard shortcut opens a page
        sidebar.setActivePage("Dashboard");
        root.centerProperty().addListener((observable, previousPage, currentPage) -> {
            if (currentPage instanceof DashboardPanel) {
                sidebar.setActivePage("Dashboard");
            } else if (currentPage instanceof TaskPanel) {
                sidebar.setActivePage("My Tasks");
            } else if (currentPage instanceof CalendarPanel) {
                sidebar.setActivePage("Calendar");
            }
        });

        // window size
        Scene scene = new Scene(root, 1200, 800);

        scene.getStylesheets().add(
                getClass().getResource("/style.css").toExternalForm()
        );
        scene.getStylesheets().add(
                getClass().getResource("/task-calendar.css").toExternalForm()
        );

        stage.setTitle("All Done: Your Productivity Tool");
        stage.setScene(scene);
        // save tasks when closing and keep the window open if saving fails
        stage.setOnCloseRequest(event -> {
            try {
                taskRepository.saveTasks();
            } catch (IOException exception) {
                event.consume();

                new Alert(
                        Alert.AlertType.ERROR,
                        "Tasks could not be saved. The app will stay open.\n"
                                + exception.getMessage()
                ).showAndWait();
            }
        });
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
