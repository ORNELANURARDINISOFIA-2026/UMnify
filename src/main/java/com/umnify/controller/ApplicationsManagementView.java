package com.umnify.controller;

import com.umnify.model.Application;
import com.umnify.model.Event;
import com.umnify.model.User;
import com.umnify.service.ApplicationManager;
import com.umnify.service.EventManager;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ApplicationsManagementView {

    private VBox root;
    private User currentUser;
    private Event selectedEvent;

    private TextField searchField;
    private VBox itemList;
    private Label countLabel;

    private final String PURPLE = "#6D28D9";
    private final String DARK_PURPLE = "#4C1D95";
    private final String LIGHT_PURPLE = "#F5F3FF";

    private Runnable onBackToDashboard;

    private HBox createBrandHeader() {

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

        return brandHeader;
    }

    public ApplicationsManagementView(User user) {

        this.currentUser = user;

        root = new VBox();
        root.setStyle(
                "-fx-background-color: " + LIGHT_PURPLE + ";"
        );

        showEventsPage();
    }

    // =========================================
    // PAGE 1: ORGANISER'S EVENTS
    // =========================================

    private void showEventsPage() {

        VBox content = new VBox(20);
        content.setPadding(new Insets(30));

        Button backButton = createButton("← Back to Dashboard");

        backButton.setOnAction(e -> {
            if (onBackToDashboard != null) {
                onBackToDashboard.run();
            }
        });

        Label title = new Label("Manage Applications");
        title.setFont(Font.font("Arial", 28));
        title.setStyle(
                "-fx-text-fill: " + DARK_PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Select one of your events to view its applicants."
        );

        subtitle.setStyle("-fx-text-fill: #6B7280;");

        Event[] organiserEvents = getOrganiserEvents();

        countLabel = new Label(
                "My Events (" + organiserEvents.length + ")"
        );

        countLabel.setFont(Font.font("Arial", 19));
        countLabel.setStyle(
                "-fx-text-fill: " + DARK_PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        itemList = new VBox(15);

        if (organiserEvents.length == 0) {

            Label emptyLabel = new Label(
                    "You haven't created any events yet."
            );

            emptyLabel.setStyle("-fx-text-fill: #6B7280;");

            VBox emptyCard = createCard();
            emptyCard.setAlignment(Pos.CENTER);
            emptyCard.getChildren().add(emptyLabel);

            itemList.getChildren().add(emptyCard);

        } else {

            for (int i = 0; i < organiserEvents.length; i++) {

                itemList.getChildren().add(
                        createEventCard(organiserEvents[i])
                );
            }
        }

        content.getChildren().addAll(
                createBrandHeader(),
                backButton,
                title,
                subtitle,
                new Separator(),
                countLabel,
                itemList
        );

        showContent(content);
    }

    private VBox createEventCard(Event event) {

        VBox card = createCard();

        Label nameLabel = new Label(event.getEventName());
        nameLabel.setFont(Font.font("Arial", 18));
        nameLabel.setStyle(
                "-fx-text-fill: " + DARK_PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        Label dateLabel = new Label(
                "Date: " + event.getDate()
        );

        dateLabel.setStyle("-fx-text-fill: #6B7280;");

        int applicantCount = 0;

        Application[] applications =
                ApplicationManager.getAllApplicationsArray();

        for (int i = 0; i < applications.length; i++) {

            Application application = applications[i];

            if (application.getEventName().equalsIgnoreCase(
                    event.getEventName())
                    && application.getEventDate().equalsIgnoreCase(
                            event.getDate())) {

                applicantCount++;
            }
        }

        Label applicantLabel = new Label(
                "Applications received: " + applicantCount
        );

        applicantLabel.setStyle(
                "-fx-text-fill: " + PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        Button viewButton = createButton("View Applicants →");

        viewButton.setOnAction(e -> {
            selectedEvent = event;
            showApplicantsPage();
        });

        card.getChildren().addAll(
                nameLabel,
                dateLabel,
                applicantLabel,
                viewButton
        );

        return card;
    }

    // =========================================
    // PAGE 2: APPLICANTS FOR SELECTED EVENT
    // =========================================

    private void showApplicantsPage() {

        VBox content = new VBox(18);
        content.setPadding(new Insets(30));

        Button backButton = createButton("← Back to My Events");

        backButton.setOnAction(e -> showEventsPage());

        Label title = new Label("Event Applicants");
        title.setFont(Font.font("Arial", 28));
        title.setStyle(
                "-fx-text-fill: " + DARK_PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        Label eventNameLabel = new Label(
                selectedEvent.getEventName()
        );

        eventNameLabel.setFont(Font.font("Arial", 19));
        eventNameLabel.setStyle(
                "-fx-text-fill: " + PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        Label dateLabel = new Label(
                "Event Date: " + selectedEvent.getDate()
        );

        dateLabel.setStyle("-fx-text-fill: #6B7280;");

        Label searchLabel = new Label(
                "Search by Matrix Number"
        );

        searchLabel.setStyle(
                "-fx-text-fill: " + DARK_PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        searchField = new TextField();
        searchField.setPromptText("Enter Matrix Number...");
        searchField.setMaxWidth(Double.MAX_VALUE);

        countLabel = new Label("Applicants (0)");
        countLabel.setFont(Font.font("Arial", 18));
        countLabel.setStyle(
                "-fx-text-fill: " + DARK_PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        itemList = new VBox(12);

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) ->
                        loadApplicants()
        );

        content.getChildren().addAll(
                createBrandHeader(),
                backButton,
                title,
                eventNameLabel,
                dateLabel,
                new Separator(),
                searchLabel,
                searchField,
                countLabel,
                itemList
        );

        showContent(content);
        loadApplicants();
    }

    // =========================================
    // LOAD APPLICANTS USING ARRAYS
    // =========================================

    private void loadApplicants() {

        itemList.getChildren().clear();

        Application[] allApplications =
                ApplicationManager.getAllApplicationsArray();

        Application[] matchingApplications =
                new Application[allApplications.length];

        int matchingCount = 0;

        String searchText = searchField.getText()
                .trim()
                .toLowerCase();

        for (int i = 0; i < allApplications.length; i++) {

            Application application = allApplications[i];

            boolean matchesEvent =
                    application.getEventName().equalsIgnoreCase(
                            selectedEvent.getEventName())
                    && application.getEventDate().equalsIgnoreCase(
                            selectedEvent.getDate());

            boolean matchesSearch =
                    application.getMatrixNumber()
                            .toLowerCase()
                            .contains(searchText);

            if (matchesEvent && matchesSearch) {
                matchingApplications[matchingCount++] = application;
            }
        }

        countLabel.setText(
                "Applicants (" + matchingCount + ")"
        );

        if (matchingCount == 0) {

            Label emptyLabel = new Label(
                    searchText.isEmpty()
                    ? "No applications received for this event yet."
                    : "No applicants found for this Matrix Number."
            );

            emptyLabel.setStyle(
                    "-fx-text-fill: #6B7280;"
                    + "-fx-font-size: 14px;"
            );

            VBox emptyCard = createCard();
            emptyCard.setAlignment(Pos.CENTER);
            emptyCard.getChildren().add(emptyLabel);

            itemList.getChildren().add(emptyCard);
            return;
        }

        for (int i = 0; i < matchingCount; i++) {

            itemList.getChildren().add(
                    createApplicantRow(matchingApplications[i])
            );
        }
    }

    // =========================================
    // APPLICANT ROW
    // =========================================

    private VBox createApplicantRow(Application application) {

        VBox card = createCard();

        Label matrixLabel = new Label(
                "Matrix Number: " + application.getMatrixNumber()
        );

        matrixLabel.setStyle(
                "-fx-text-fill: " + DARK_PURPLE + ";"
                + "-fx-font-weight: bold;"
                + "-fx-font-size: 14px;"
        );

        Label typeLabel = new Label(
                "Application Type: "
                + application.getApplicationType()
        );

        typeLabel.setStyle(
                "-fx-text-fill: " + PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        Label statusLabel = new Label(
                "Current Status: " + application.getStatus()
        );

        statusLabel.setStyle(
                "-fx-font-weight: bold;"
                + "-fx-text-fill: "
                + getStatusColor(application.getStatus()) + ";"
        );

        ComboBox<String> statusChoice = new ComboBox<>(
                FXCollections.observableArrayList(
                        "Pending",
                        "Selected",
                        "Not Selected"
                )
        );

        statusChoice.setValue(application.getStatus());
        statusChoice.setMaxWidth(Double.MAX_VALUE);

        Button updateButton = createButton("Update Status");

        updateButton.setOnAction(e -> {

            String newStatus = statusChoice.getValue();

            boolean updated = ApplicationManager.updateStatus(
                    application.getMatrixNumber(),
                    application.getEventName(),
                    application.getApplicationType(),
                    newStatus
            );

            if (updated) {

                Alert success = new Alert(
                        Alert.AlertType.INFORMATION
                );

                success.setTitle("UMnify");
                success.setHeaderText("Status Updated!");
                success.setContentText(
                        "Application status changed to "
                        + newStatus + "."
                );

                success.showAndWait();

                loadApplicants();

            } else {

                Alert error = new Alert(
                        Alert.AlertType.ERROR
                );

                error.setTitle("UMnify");
                error.setHeaderText("Update Failed");
                error.setContentText(
                        "Unable to update the application status."
                );

                error.showAndWait();
            }
        });

        card.getChildren().addAll(
                matrixLabel,
                typeLabel,
                statusLabel,
                new Label("Change Status:"),
                statusChoice,
                updateButton
        );

        return card;
    }

    // =========================================
    // GET ORGANISER EVENTS USING ARRAYS
    // =========================================

    private Event[] getOrganiserEvents() {

        Event[] allEvents = EventManager.getAllEventsArray();

        Event[] temporary = new Event[allEvents.length];

        int count = 0;

        for (int i = 0; i < allEvents.length; i++) {

            Event event = allEvents[i];

            if (event.getOrganiserMatrixNumber()
                    .equalsIgnoreCase(
                            currentUser.getMatrixNumber())) {

                temporary[count++] = event;
            }
        }

        Event[] result = new Event[count];

        for (int i = 0; i < count; i++) {
            result[i] = temporary[i];
        }

        return result;
    }

    // =========================================
    // HELPER METHODS
    // =========================================

    private VBox createCard() {

        VBox card = new VBox(12);
        card.setPadding(new Insets(20));

        card.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 12;"
                + "-fx-border-color: #DDD6FE;"
                + "-fx-border-radius: 12;"
        );

        return card;
    }

    private Button createButton(String text) {

        Button button = new Button(text);

        button.setStyle(
                "-fx-background-color: " + PURPLE + ";"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 10 18 10 18;"
                + "-fx-background-radius: 8;"
                + "-fx-cursor: hand;"
        );

        return button;
    }

    private String getStatusColor(String status) {

        switch (status.toLowerCase()) {

            case "selected":
                return "#15803D";

            case "pending":
                return "#D97706";

            case "not selected":
                return "#DC2626";

            default:
                return "#6B7280";
        }
    }

    private void showContent(VBox content) {

        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);
        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setStyle(
                "-fx-background: " + LIGHT_PURPLE + ";"
                + "-fx-background-color: " + LIGHT_PURPLE + ";"
        );

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        root.getChildren().clear();
        root.getChildren().add(scrollPane);
    }

    public void setOnBackToDashboard(Runnable action) {
        this.onBackToDashboard = action;
    }

    public Parent getView() {
        return root;
    }
}