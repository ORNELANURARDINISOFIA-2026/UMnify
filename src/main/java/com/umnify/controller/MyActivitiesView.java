package com.umnify.controller;

import com.umnify.model.Application;
import com.umnify.model.Event;
import com.umnify.model.User;
import com.umnify.service.ApplicationManager;
import com.umnify.service.EventManager;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class MyActivitiesView {

    private VBox root;
    private User currentUser;
    private Runnable onBackToDashboard;

    private VBox applicationList;

    private Application[] allApplications = new Application[0];
    private Event[] allEvents = new Event[0];

    private String selectedFilter = "All";

    private final String PURPLE = "#6D28D9";
    private final String DARK_PURPLE = "#4C1D95";
    private final String LIGHT_PURPLE = "#F5F3FF";

    public MyActivitiesView(User user) {
        this.currentUser = user;
        buildView();
    }

    private void buildView() {

        root = new VBox();
        root.setStyle("-fx-background-color: " + LIGHT_PURPLE + ";");

        VBox content = new VBox(22);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: " + LIGHT_PURPLE + ";");

        // UMnify Branding
        Image logoImage = new Image(
                getClass().getResourceAsStream(
                        "/images/umnify-logo.jpeg"
                )
        );

        ImageView logo = new ImageView(logoImage);
        logo.setFitWidth(50);
        logo.setFitHeight(50);
        logo.setPreserveRatio(true);

        Label brandName = new Label("UMnify");
        brandName.setFont(Font.font("Arial", 24));
        brandName.setStyle(
                "-fx-text-fill: #49358F;"
                + "-fx-font-weight: bold;"
        );

        HBox brandHeader = new HBox(12, logo, brandName);
        brandHeader.setAlignment(Pos.CENTER_LEFT);

        // Back button
        Button backButton = new Button("← Back to Dashboard");

        backButton.setStyle(
                "-fx-background-color: " + PURPLE + ";"
                + "-fx-text-fill: white;"
                + "-fx-padding: 10 18 10 18;"
                + "-fx-background-radius: 8;"
                + "-fx-cursor: hand;"
        );

        backButton.setOnAction(e -> {
            if (onBackToDashboard != null) {
                onBackToDashboard.run();
            }
        });

        // Heading
        Label title = new Label("My Activities");
        title.setFont(Font.font("Arial", 28));
        title.setStyle(
                "-fx-text-fill: " + DARK_PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Keep track of the events you have joined."
        );
        subtitle.setStyle("-fx-text-fill: #6B7280;");

        // Student information
        Label studentName = new Label(
                "Welcome, " + currentUser.getFullName()
        );

        studentName.setFont(Font.font("Arial", 16));
        studentName.setStyle(
                "-fx-text-fill: " + DARK_PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        // Application list heading
        Label sectionTitle = new Label("Your Registered Events");
        sectionTitle.setFont(Font.font("Arial", 20));
        sectionTitle.setStyle(
                "-fx-text-fill: " + DARK_PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        // Filter buttons
        HBox filterBar = new HBox(10);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        String[] filters = {
            "All", "Pending", "Selected",
            "Not Selected", "Completed", "Cancelled"
        };

        for (int i = 0; i < filters.length; i++) {

            String filter = filters[i];

            Button filterButton = new Button(filter);

            updateFilterButtonStyle(filterButton, filter);

            filterButton.setOnAction(e -> {
                selectedFilter = filter;

                for (javafx.scene.Node node :
                        filterBar.getChildren()) {

                    if (node instanceof Button) {
                        Button button = (Button) node;

                        updateFilterButtonStyle(
                                button, button.getText()
                        );
                    }
                }

                displayApplications();
            });

            filterBar.getChildren().add(filterButton);
        }

        // Application list
        applicationList = new VBox(15);

        loadApplications();

        content.getChildren().addAll(
                brandHeader,
                backButton,
                title,
                subtitle,
                new Separator(),
                studentName,
                sectionTitle,
                filterBar,
                applicationList
        );

        // Scrolling
        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);
        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );
        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scrollPane.setStyle(
                "-fx-background: " + LIGHT_PURPLE + ";"
                + "-fx-background-color: " + LIGHT_PURPLE + ";"
        );

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        root.getChildren().add(scrollPane);
    }

    // Style filter buttons
    private void updateFilterButtonStyle(
            Button button, String filter) {

        if (selectedFilter.equals(filter)) {

            button.setStyle(
                    "-fx-background-color: " + PURPLE + ";"
                    + "-fx-text-fill: white;"
                    + "-fx-font-weight: bold;"
                    + "-fx-background-radius: 20;"
                    + "-fx-padding: 9 17 9 17;"
                    + "-fx-cursor: hand;"
            );

        } else {

            button.setStyle(
                    "-fx-background-color: white;"
                    + "-fx-text-fill: " + DARK_PURPLE + ";"
                    + "-fx-border-color: #DDD6FE;"
                    + "-fx-border-radius: 20;"
                    + "-fx-background-radius: 20;"
                    + "-fx-padding: 9 17 9 17;"
                    + "-fx-cursor: hand;"
            );
        }
    }

    // Load applications and events using arrays
    private void loadApplications() {

        allApplications =
                ApplicationManager.getApplicationsByStudentArray(
                        currentUser.getMatrixNumber()
                );

        allEvents = EventManager.getAllEventsArray();

        displayApplications();
    }

    // Check whether the event itself is cancelled
    private boolean isEventCancelled(Application application) {

        for (int i = 0; i < allEvents.length; i++) {

            Event event = allEvents[i];

            if (event.getEventName().equalsIgnoreCase(
                    application.getEventName())
                    && event.getDate().equalsIgnoreCase(
                    application.getEventDate())) {

                return event.getStatus() != null
                        && event.getStatus().equalsIgnoreCase("Cancelled");
            }
        }

        return false;
    }

    // Check whether an application belongs in the selected filter
    private boolean matchesFilter(Application application) {

        if (selectedFilter.equals("All")) {
            return true;
        }

        // Cancelled means the EVENT is cancelled
        if (selectedFilter.equals("Cancelled")) {
            return isEventCancelled(application);
        }

        // Other filters refer to APPLICATION status
        return application.getStatus().equalsIgnoreCase(
                selectedFilter
        );
    }

    // Display applications according to selected filter
    private void displayApplications() {

        applicationList.getChildren().clear();

        // Temporary array for filtered applications
        Application[] filteredApplications =
                new Application[allApplications.length];

        int filteredCount = 0;

        for (int i = 0; i < allApplications.length; i++) {

            Application application = allApplications[i];

            if (matchesFilter(application)) {
                filteredApplications[filteredCount++] = application;
            }
        }

        if (filteredCount == 0) {

            VBox emptyCard = new VBox(12);
            emptyCard.setAlignment(Pos.CENTER);
            emptyCard.setPadding(new Insets(35));

            emptyCard.setStyle(
                    "-fx-background-color: white;"
                    + "-fx-background-radius: 12;"
                    + "-fx-border-color: #DDD6FE;"
                    + "-fx-border-radius: 12;"
            );

            Label emptyTitle = new Label(
                    allApplications.length == 0
                    ? "No Activities Yet"
                    : "No " + selectedFilter + " Activities"
            );

            emptyTitle.setFont(Font.font("Arial", 20));
            emptyTitle.setStyle(
                    "-fx-text-fill: " + DARK_PURPLE + ";"
                    + "-fx-font-weight: bold;"
            );

            Label emptyMessage = new Label(
                    allApplications.length == 0
                    ? "You haven't registered for any events yet."
                    : "There are no activities with this status."
            );

            emptyMessage.setStyle(
                    "-fx-text-fill: #6B7280;"
            );

            emptyCard.getChildren().addAll(
                    emptyTitle,
                    emptyMessage
            );

            applicationList.getChildren().add(emptyCard);
            return;
        }

        for (int i = 0; i < filteredCount; i++) {

            applicationList.getChildren().add(
                    createApplicationCard(filteredApplications[i])
            );
        }
    }

    // Create an individual application card
    private VBox createApplicationCard(
            Application application) {

        VBox card = new VBox(12);
        card.setPadding(new Insets(20));

        card.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 12;"
                + "-fx-border-color: #DDD6FE;"
                + "-fx-border-radius: 12;"
        );

        Label eventName = new Label(
                application.getEventName()
        );

        eventName.setFont(Font.font("Arial", 18));
        eventName.setStyle(
                "-fx-text-fill: " + DARK_PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        Label eventDate = new Label(
                "Date: " + application.getEventDate()
        );

        eventDate.setStyle("-fx-text-fill: #6B7280;");

        Label applicationType = new Label(
                "Application Type: "
                + application.getApplicationType()
        );

        applicationType.setStyle(
                "-fx-text-fill: " + PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        boolean eventCancelled = isEventCancelled(application);

        String displayedStatus = eventCancelled
                ? "Event Status: Cancelled"
                : "Application Status: " + application.getStatus();

        Label status = new Label(displayedStatus);

        status.setStyle(
                "-fx-font-weight: bold;"
                + "-fx-text-fill: "
                + getStatusColor(
                        eventCancelled
                        ? "Cancelled"
                        : application.getStatus()
                ) + ";"
        );

        card.getChildren().addAll(
                eventName,
                eventDate,
                applicationType,
                status
        );

        return card;
    }

    // Status colours
    private String getStatusColor(String status) {

        switch (status.toLowerCase()) {

            case "selected":
            case "completed":
                return "#15803D";

            case "pending":
            case "registered":
                return "#D97706";

            case "not selected":
            case "cancelled":
                return "#DC2626";

            default:
                return "#6B7280";
        }
    }

    public Parent getView() {
        return root;
    }

    public void setOnBackToDashboard(Runnable action) {
        this.onBackToDashboard = action;
    }
}