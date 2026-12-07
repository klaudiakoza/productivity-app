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
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Dialog;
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
import java.util.List;
import java.util.Optional;

public class MainFrame extends Application {
    private static final String APP_STYLESHEET =
            MainFrame.class.getResource("/style.css").toExternalForm();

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
        Optional<User> selectedUser;

        try {
            userRepository.loadUsers();
            selectedUser = showProfileMenu(stage, userRepository);
        } catch (IOException | IllegalArgumentException exception) {
            new Alert(
                    Alert.AlertType.ERROR,
                    exception.getMessage()
            ).showAndWait();
            javafx.application.Platform.exit();
            return;
        }

        if (selectedUser.isEmpty()) {
            javafx.application.Platform.exit();
            return;
        }

        try {
            showWorkspace(stage, dataDirectory, userRepository, selectedUser.get());
        } catch (IOException exception) {
            new Alert(
                    Alert.AlertType.ERROR,
                    "Unable to load tasks:\n" + exception.getMessage()
            ).showAndWait();
            javafx.application.Platform.exit();
        }
    }

    private Optional<User> showProfileMenu(Stage stage, UserRepository userRepository) throws IOException {
        String createProfile = "Create a new profile";
        String removeProfile = "Remove a profile";
        List<String> choices = List.of(createProfile, "Open an existing profile", removeProfile);

        while (true) {
            ChoiceDialog<String> actionDialog = new ChoiceDialog<>(createProfile, choices);
            configureProfileDialog(stage, actionDialog, "Close");
            actionDialog.setTitle("User Profiles");
            actionDialog.setHeaderText("Welcome to AllDone");
            actionDialog.setContentText("Choose an action:");

            Optional<String> action = actionDialog.showAndWait();
            if (action.isEmpty()) {
                return Optional.empty();
            }

            if (createProfile.equals(action.get())) {
                Optional<User> createdUser = showCreateProfile(stage, userRepository);
                if (createdUser.isPresent()) {
                    return createdUser;
                }
            } else if (removeProfile.equals(action.get())) {
                showRemoveProfile(stage, userRepository);
            } else {
                Optional<User> selection = chooseSavedProfile(stage, userRepository,
                        "Open Profile", "Select your profile");
                if (selection.isPresent()) {
                    return selection;
                }
            }
        }
    }

    private Optional<User> showCreateProfile(Stage stage, UserRepository userRepository) throws IOException {
        while (true) {
            TextInputDialog usernameDialog = new TextInputDialog();
            configureProfileDialog(stage, usernameDialog, "Back");
            usernameDialog.setTitle("Create Profile");
            usernameDialog.setHeaderText("Enter your username");

            Optional<String> username = usernameDialog.showAndWait();
            if (username.isEmpty()) {
                return Optional.empty();
            }

            try {
                return Optional.of(userRepository.createUser(username.get()));
            } catch (IllegalArgumentException exception) {
                Alert retry = new Alert(Alert.AlertType.WARNING, exception.getMessage());
                styleProfileDialog(stage, retry);
                retry.setTitle("Create Profile");
                retry.setHeaderText("Try a different username");
                retry.showAndWait();
            }
        }
    }

    private void configureProfileDialog(Stage stage, Dialog<?> dialog, String cancelLabel) {
        styleProfileDialog(stage, dialog);
        Button cancelButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL);
        cancelButton.setText(cancelLabel);
    }

    private void styleProfileDialog(Stage stage, Dialog<?> dialog) {
        if (stage.isShowing()) {
            dialog.initOwner(stage);
        } else {
            dialog.getDialogPane().getStylesheets().add(APP_STYLESHEET);
        }
    }

    private Optional<User> chooseSavedProfile(Stage stage, UserRepository userRepository,
                                              String title, String header) {
        ArrayList<User> users = userRepository.getAllUsers();

        if (users.isEmpty()) {
            new Alert(
                    Alert.AlertType.INFORMATION,
                    "No profiles exist yet. Choose \"Create a new profile\" to get started."
            ).showAndWait();
            return Optional.empty();
        }

        ChoiceDialog<User> userDialog = new ChoiceDialog<>(users.getFirst(), users);
        configureProfileDialog(stage, userDialog, "Back");
        userDialog.setTitle(title);
        userDialog.setHeaderText(header);
        userDialog.setContentText("User:");

        return userDialog.showAndWait();
    }

    private void showRemoveProfile(Stage stage, UserRepository userRepository) {
        Optional<User> selection = chooseSavedProfile(stage, userRepository,
                "Remove Profile", "Select a profile to remove");
        if (selection.isEmpty()) {
            return;
        }

        User user = selection.get();
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "This will permanently delete the profile and its saved tasks.");
        configureProfileDialog(stage, confirmation, "Cancel");
        confirmation.setTitle("Remove Profile");
        confirmation.setHeaderText("Remove " + user.getUsername() + "?");

        Button removeButton = (Button) confirmation.getDialogPane().lookupButton(ButtonType.OK);
        removeButton.setText("Remove");
        removeButton.setDefaultButton(false);
        Button cancelButton = (Button) confirmation.getDialogPane().lookupButton(ButtonType.CANCEL);
        cancelButton.setDefaultButton(true);

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            userRepository.removeUser(user.getId());
        } catch (IOException exception) {
            new Alert(Alert.AlertType.ERROR,
                    "Could not remove profile:\n" + exception.getMessage()).showAndWait();
            return;
        }

        Alert deleted = new Alert(Alert.AlertType.INFORMATION,
                user.getUsername() + " and their saved tasks have been deleted.");
        styleProfileDialog(stage, deleted);
        deleted.setTitle("Profile Deleted");
        deleted.setHeaderText("Profile deleted");
        deleted.showAndWait();
    }

    private void showWorkspace(Stage stage, Path dataDirectory,
                               UserRepository userRepository, User selectedUser) throws IOException {
        BorderPane root = new BorderPane();

        // Load the selected profile before replacing the current workspace.
        TaskRepository taskRepository = new TaskRepository(selectedUser, dataDirectory);
        taskRepository.loadTasks();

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
                selectedUser.getUsername(),
                () -> {
                    root.setCenter(new TaskPanel(taskService));
                },
                () -> {
                    dashboard.updateCounters();
                    root.setCenter(dashboard);
                },
                () -> {
                    root.setCenter(new CalendarPanel(taskService));
                },
                () -> {
                    try {
                        Optional<User> selection = showProfileMenu(stage, userRepository);
                        if (selection.isEmpty() || selection.get().getId().equals(selectedUser.getId())) {
                            return;
                        }

                        if (userRepository.getAllUsers().contains(selectedUser)) {
                            taskRepository.saveTasks();
                        }
                        showWorkspace(stage, dataDirectory, userRepository, selection.get());
                    } catch (IOException | IllegalArgumentException exception) {
                        new Alert(Alert.AlertType.ERROR,
                                "Could not switch profiles:\n" + exception.getMessage()).showAndWait();
                    } finally {
                        // A removed profile can no longer remain open after leaving the menu.
                        if (stage.getScene().getRoot() == root
                                && !userRepository.getAllUsers().contains(selectedUser)) {
                            stage.close();
                        }
                    }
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

        Scene scene = stage.getScene();
        if (scene == null) {
            scene = new Scene(root, 1200, 800);
            scene.getStylesheets().add(APP_STYLESHEET);
            scene.getStylesheets().add(
                    getClass().getResource("/task-calendar.css").toExternalForm()
            );
            stage.setScene(scene);
        } else {
            scene.setRoot(root);
        }

        stage.setTitle("All Done: Your Productivity Tool");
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
