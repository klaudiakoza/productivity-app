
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
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

public class SidebarPanel extends VBox {
    public SidebarPanel(Runnable openTaskPanel, Runnable openDashboard, Runnable openCalendar) {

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
                        "-fx-text-fill: #2B80CA;"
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
        calendarButton.setOnAction(event -> openCalendar.run());
        Button settingsButton = new Button("Settings");

        // style for regular navigation buttons
        String buttonStyle =
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #E5E7EB;" +
                        "-fx-font-size: 13px;" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-padding: 10 12;" +
                        "-fx-background-radius: 6;" +
                        "-fx-cursor: hand;";

        // apply regular style
        dashboardButton.setStyle(buttonStyle);
        tasksButton.setStyle(buttonStyle);
        calendarButton.setStyle(buttonStyle);
        settingsButton.setStyle(buttonStyle);

        // apply hover colors and restore each button's original style on exit
        for (Button button : new Button[]{dashboardButton, tasksButton, calendarButton, settingsButton}) {
            String normalStyle = button.getStyle();
            button.setOnMouseEntered(e -> button.setStyle(normalStyle
                    + "-fx-background-color: #1E73BE;"
                    + "-fx-text-fill: white;"));
            button.setOnMouseExited(e -> button.setStyle(normalStyle));
        }

        // make buttons fill the sidebar width
        dashboardButton.setMaxWidth(Double.MAX_VALUE);
        tasksButton.setMaxWidth(Double.MAX_VALUE);
        calendarButton.setMaxWidth(Double.MAX_VALUE);
        settingsButton.setMaxWidth(Double.MAX_VALUE);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // add components to sidebar
        getChildren().addAll(
                branding,
                dashboardButton,
                tasksButton,
                calendarButton,
                spacer,
                settingsButton
        );
    }
}
