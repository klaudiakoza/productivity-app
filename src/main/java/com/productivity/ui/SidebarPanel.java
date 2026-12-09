
/** Displays the app's logo, name, and navigation buttons, with actions to open the dashboard and task list. */

package com.productivity.ui;


import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.css.PseudoClass;
import java.util.ArrayList;

public class SidebarPanel extends VBox {
    private static final PseudoClass ACTIVE_PAGE = PseudoClass.getPseudoClass("active-page");
    private final ArrayList<Button> navigationButtons = new ArrayList<>();

    public SidebarPanel(String username, Runnable openTaskPanel, Runnable openDashboard,
                        Runnable openCalendar, Runnable changeUser) {

        // sidebar layout
        setSpacing(15);
        setPadding(new Insets(25));
        setStyle("-fx-background-color: #2B2D31;");
        setAlignment(Pos.TOP_LEFT);

        // application name
        Label allText = new Label("All");
        allText.setStyle(
                "-fx-font-size: 24px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #3B8FD6;"
        );

        Label doneText = new Label("Done");
        doneText.setStyle(
                "-fx-font-size: 24px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        //zero spacing displays the name as AllDone
        HBox appName = new HBox(0, allText, doneText);
        appName.setAlignment(Pos.CENTER_LEFT);
        appName.setPadding(new Insets(0, 0, 25, 5));

        // add logo
        Image logoImage = new Image(
                getClass().getResourceAsStream("/images/tasks.png")
        );

        ImageView logo = new ImageView(logoImage);
        logo.setFitWidth(65);
        logo.setFitHeight(65);
        logo.setPreserveRatio(true);
        HBox branding = new HBox(10);
        branding.setAlignment(Pos.CENTER_LEFT);
        branding.getChildren().addAll(logo, appName);

        // navigation buttons
        Button dashboardButton = new Button("Dashboard");
        dashboardButton.setOnAction(e -> openDashboard.run());
        Button tasksButton = new Button("My Tasks");
        tasksButton.setOnAction(e -> openTaskPanel.run());
        Button calendarButton = new Button("Calendar");
        calendarButton.setOnAction(event -> openCalendar.run());
        Button changeUserButton = new Button("Change User");
        changeUserButton.setOnAction(event -> changeUser.run());

        // CSS handles hover and keeps the current page highlighted
        for (Button button : new Button[]{dashboardButton, tasksButton, calendarButton, changeUserButton}) {
            button.getStyleClass().add("sidebar-navigation");
            navigationButtons.add(button);
        }

        // make buttons fill the sidebar width
        dashboardButton.setMaxWidth(Double.MAX_VALUE);
        tasksButton.setMaxWidth(Double.MAX_VALUE);
        calendarButton.setMaxWidth(Double.MAX_VALUE);
        changeUserButton.setMaxWidth(Double.MAX_VALUE);

        // push the profile controls to the bottom of the sidebar
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label activeProfile = new Label("Active profile: " + username);
        activeProfile.getStyleClass().add("active-profile");
        activeProfile.setMinWidth(0);
        activeProfile.setMaxWidth(175);
        // show the full username if the label is cut off
        activeProfile.setTooltip(new Tooltip(activeProfile.getText()));

        // add components to sidebar
        getChildren().addAll(
                branding,
                dashboardButton,
                tasksButton,
                calendarButton,
                spacer,
                activeProfile,
                changeUserButton
        );
    }

    // mark only the button corresponding to the displayed page as active
    public void setActivePage(String pageName) {
        // toggle the css highlight on each button based on its label
        for (Button button : navigationButtons) {
            button.pseudoClassStateChanged(ACTIVE_PAGE, button.getText().equals(pageName));
        }
    }
}
