package com.umnify.controller;

import com.umnify.model.Event;
import com.umnify.model.User;
import com.umnify.service.EventManager;
import com.umnify.service.ApplicationManager;
import javafx.scene.control.Alert;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class MyEventsView {

    private VBox root;
    private User currentUser;
    private Runnable onBackToDashboard;

    private final String PURPLE = "#6D28D9";
    private final String DARK_PURPLE = "#4C1D95";
    private final String LIGHT_PURPLE = "#F5F3FF";
    
    // UMnify Branding
private HBox createBrandHeader() {

    Image logoImage = new Image(
            getClass().getResourceAsStream("/images/umnify-logo.jpeg")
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

    public MyEventsView(User user) {
        this.currentUser = user;

        root = new VBox();
        root.setStyle(
                "-fx-background-color: " + LIGHT_PURPLE + ";"
        );

        showEventsPage();
    }

    // =========================================
    // MY EVENTS PAGE
    // =========================================

    private void showEventsPage() {

        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle(
                "-fx-background-color: " + LIGHT_PURPLE + ";"
        );

        Button backButton = new Button(
                "← Back to Dashboard"
        );

        stylePrimaryButton(backButton);

        backButton.setOnAction(e -> {
            if (onBackToDashboard != null) {
                onBackToDashboard.run();
            }
        });

        Label title = new Label("My Events");
        title.setFont(Font.font("Arial", 28));
        title.setStyle(
                "-fx-text-fill: " + DARK_PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "View and manage events you have published."
        );

        subtitle.setStyle("-fx-text-fill: #6B7280;");

        Label sectionTitle = new Label(
                "Your Published Events"
        );

        sectionTitle.setFont(Font.font("Arial", 20));
        sectionTitle.setStyle(
                "-fx-text-fill: " + DARK_PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        VBox eventList = new VBox(15);

        loadEvents(eventList);

        content.getChildren().addAll(
                createBrandHeader(),
                backButton,
                title,
                subtitle,
                new Separator(),
                sectionTitle,
                eventList
        );

        setPage(content);
    }

    // =========================================
    // LOAD ORGANISER EVENTS
    // =========================================

    private void loadEvents(VBox eventList) {

    eventList.getChildren().clear();

    // Get all events using a plain array
    Event[] allEvents = EventManager.getAllEventsArray();

    // Count this organiser's events
    int myEventCount = 0;

    for (int i = 0; i < allEvents.length; i++) {

        Event event = allEvents[i];

        if (event.getOrganiserMatrixNumber() != null
                && event.getOrganiserMatrixNumber()
                .equalsIgnoreCase(currentUser.getMatrixNumber())) {

            myEventCount++;
        }
    }

    if (myEventCount == 0) {

        VBox emptyCard = new VBox(10);

        emptyCard.setAlignment(Pos.CENTER);
        emptyCard.setPadding(new Insets(35));

        emptyCard.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 12;"
                + "-fx-border-color: #DDD6FE;"
                + "-fx-border-radius: 12;"
        );

        Label emptyTitle = new Label(
                "No Events Created Yet"
        );

        emptyTitle.setFont(Font.font("Arial", 20));
        emptyTitle.setStyle(
                "-fx-text-fill: " + DARK_PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        Label emptyMessage = new Label(
                "Your published events will appear here."
        );

        emptyMessage.setStyle(
                "-fx-text-fill: #6B7280;"
        );

        emptyCard.getChildren().addAll(
                emptyTitle,
                emptyMessage
        );

        eventList.getChildren().add(emptyCard);

        return;
    }

    // Display organiser's events
    for (int i = 0; i < allEvents.length; i++) {

        Event event = allEvents[i];

        if (event.getOrganiserMatrixNumber() != null
                && event.getOrganiserMatrixNumber()
                .equalsIgnoreCase(currentUser.getMatrixNumber())) {

            eventList.getChildren().add(
                    createEventCard(event)
            );
        }
    }
}
    // =========================================
    // EVENT CARD
    // =========================================

    private VBox createEventCard(Event event) {

        VBox card = new VBox(12);

        card.setPadding(new Insets(20));

        card.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 12;"
                + "-fx-border-color: #DDD6FE;"
                + "-fx-border-radius: 12;"
        );

        Label eventName = new Label(
                event.getEventName()
        );

        eventName.setFont(Font.font("Arial", 19));
        eventName.setStyle(
                "-fx-text-fill: " + DARK_PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        Label category = new Label(
                "Category: " + event.getCategory()
        );

        Label date = new Label(
                "Date: " + event.getDate()
        );

        Label venue = new Label(
                "Venue: " + event.getVenue()
        );

        Label status = new Label(
                "Status: " + event.getStatus()
        );

        status.setStyle(
                "-fx-font-weight: bold;"
                + "-fx-text-fill: "
                + getStatusColor(event.getStatus()) + ";"
        );

        Button detailsButton = new Button(
                "View Details"
        );

        stylePrimaryButton(detailsButton);

        detailsButton.setOnAction(e ->
                showEventDetails(event)
        );

        card.getChildren().addAll(
                eventName,
                category,
                date,
                venue,
                status,
                detailsButton
        );

        return card;
    }

    // =========================================
    // FULL-PAGE EVENT DETAILS
    // =========================================

    private void showEventDetails(Event event) {

        VBox content = new VBox(22);

        content.setPadding(new Insets(30));

        content.setStyle(
                "-fx-background-color: " + LIGHT_PURPLE + ";"
        );

        // Back button
        Button backButton = new Button(
                "← Back to My Events"
        );

        stylePrimaryButton(backButton);

        backButton.setOnAction(e ->
                showEventsPage()
        );

        // Event heading
        Label title = new Label(
                event.getEventName()
        );

        title.setFont(Font.font("Arial", 30));

        title.setStyle(
                "-fx-text-fill: " + DARK_PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        Label status = new Label(
                "Status: " + event.getStatus()
        );

        status.setStyle(
                "-fx-font-size: 14px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: "
                + getStatusColor(event.getStatus()) + ";"
        );

        // Event information card
        VBox informationCard = new VBox(15);

        styleInformationCard(informationCard);

        Label informationTitle = new Label(
                "Event Information"
        );

        informationTitle.setFont(Font.font("Arial", 20));

        informationTitle.setStyle(
                "-fx-text-fill: " + DARK_PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        informationCard.getChildren().addAll(
                informationTitle,
                createInfoLabel(
                        "Category", event.getCategory()
                ),
                createInfoLabel(
                        "Description", event.getDescription()
                ),
                createInfoLabel(
                        "Date", event.getDate()
                ),
                createInfoLabel(
                        "Start Time", event.getStartTime()
                ),
                createInfoLabel(
                        "End Time", event.getEndTime()
                ),
                createInfoLabel(
                        "Venue", event.getVenue()
                ),
                createInfoLabel(
                        "Organiser", event.getOrganiser()
                )
        );

        // Registration information card
        VBox registrationCard = new VBox(15);

        styleInformationCard(registrationCard);

        Label registrationTitle = new Label(
                "Registration Information"
        );

        registrationTitle.setFont(Font.font("Arial", 20));

        registrationTitle.setStyle(
                "-fx-text-fill: " + DARK_PURPLE + ";"
                + "-fx-font-weight: bold;"
        );

        registrationCard.getChildren().addAll(
                registrationTitle,
                createInfoLabel(
                        "Participant Registration",
                        getLinkStatus(event.getParticipantLink())
                ),
                createInfoLabel(
                        "Committee/AJK Registration",
                        getLinkStatus(event.getCommitteeLink())
                )
        );

        // Cancel button
        Button cancelButton = new Button(
                "Cancel Event"
        );

        cancelButton.setStyle(
                "-fx-background-color: #FEE2E2;"
                + "-fx-text-fill: #B91C1C;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 12 22 12 22;"
                + "-fx-background-radius: 8;"
                + "-fx-cursor: hand;"
        );

        boolean canCancel =
                !event.getStatus().equalsIgnoreCase("Past")
                && !event.getStatus().equalsIgnoreCase("Cancelled");

        cancelButton.setDisable(!canCancel);

        cancelButton.setOnAction(e ->
                confirmCancellation(event)
        );
        
        // Mark as Completed button
// Mark as Completed button
Button completeButton = new Button("Mark as Completed");

boolean eventHasEnded = false;

try {
    DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern(
                    "dd MMMM yyyy hh:mm a",
                    Locale.ENGLISH
            );

    LocalDateTime eventEndDateTime =
            LocalDateTime.parse(
                    event.getDate() + " " + event.getEndTime(),
                    formatter
            );

    eventHasEnded =
            !LocalDateTime.now().isBefore(eventEndDateTime);

} catch (Exception e) {
    System.out.println(
            "Unable to check event end time: "
            + event.getEventName()
    );
}

completeButton.setDisable(
        !eventHasEnded
        || event.getStatus().equalsIgnoreCase("Cancelled")
        || event.getStatus().equalsIgnoreCase("Completed")
);

completeButton.setOnAction(e -> {

    boolean eventUpdated = EventManager.updateEventStatus(
            event.getEventName(),
            event.getDate(),
            currentUser.getMatrixNumber(),
            "Completed"
    );

    if (eventUpdated) {

        boolean applicationsUpdated =
                ApplicationManager.completeEventApplications(
                        event.getEventName(),
                        event.getDate()
                );

        if (applicationsUpdated) {
            showAlert(
                    "Success",
                    "Event and selected applications marked as completed."
            );
            showEventsPage();
        } else {
            showAlert(
                    "Error",
                    "Event completed, but applications could not be updated."
            );
        }

    } else {
        showAlert("Error", "Unable to update event status.");
    }
});

        content.getChildren().addAll(
                createBrandHeader(),
                backButton,
                title,
                status,
                new Separator(),
                informationCard,
                registrationCard,
                cancelButton,
                completeButton
        );

        setPage(content);
        
    }
    

    // =========================================
    // INFORMATION LABEL
    // =========================================

    private VBox createInfoLabel(
            String heading,
            String value) {

        VBox container = new VBox(5);

        Label headingLabel = new Label(heading);

        headingLabel.setStyle(
                "-fx-text-fill: #6B7280;"
                + "-fx-font-size: 12px;"
                + "-fx-font-weight: bold;"
        );

        Label valueLabel = new Label(
                value == null || value.isBlank()
                ? "Not Available" : value
        );

        valueLabel.setWrapText(true);

        valueLabel.setStyle(
                "-fx-text-fill: " + DARK_PURPLE + ";"
                + "-fx-font-size: 14px;"
        );

        container.getChildren().addAll(
                headingLabel,
                valueLabel
        );

        return container;
    }

    // =========================================
    // INFORMATION CARD STYLE
    // =========================================

    private void styleInformationCard(VBox card) {

        card.setPadding(new Insets(25));

        card.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 12;"
                + "-fx-border-color: #DDD6FE;"
                + "-fx-border-radius: 12;"
        );
    }

    // =========================================
    // REGISTRATION LINK STATUS
    // =========================================

    private String getLinkStatus(String link) {

        if (link == null || link.isBlank()) {
            return "Not Available";
        }

        return link;
    }

    // =========================================
    // CANCEL EVENT
    // =========================================

    private void confirmCancellation(Event event) {

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Cancel Event");

        confirmation.setHeaderText(
                "Cancel " + event.getEventName() + "?"
        );

        confirmation.setContentText(
                "Are you sure you want to cancel this event?\n\n"
                + "The event will no longer appear in Discover Events.\n"
                + "Existing student applications will be preserved."
        );

        ButtonType yesButton = new ButtonType(
                "Yes, Cancel Event",
                ButtonBar.ButtonData.YES
        );

        ButtonType noButton = new ButtonType(
                "Keep Event",
                ButtonBar.ButtonData.CANCEL_CLOSE
        );

        confirmation.getButtonTypes().setAll(
                yesButton,
                noButton
        );

        confirmation.showAndWait().ifPresent(response -> {

            if (response == yesButton) {

                boolean updated = EventManager.updateEventStatus(
                        event.getEventName(),
                        event.getDate(),
                        currentUser.getMatrixNumber(),
                        "Cancelled"
                );

                if (updated) {

                    Alert success = new Alert(
                            Alert.AlertType.INFORMATION
                    );

                    success.setTitle("UMnify");
                    success.setHeaderText("Event Cancelled");

                    success.setContentText(
                            "The event has been cancelled successfully."
                    );

                    success.showAndWait();

                    showEventsPage();

                } else {

                    Alert error = new Alert(
                            Alert.AlertType.ERROR
                    );

                    error.setTitle("UMnify");

                    error.setHeaderText(
                            "Cancellation Failed"
                    );

                    error.setContentText(
                            "Unable to cancel this event. Please try again."
                    );

                    error.showAndWait();
                }
            }
        });
    }

    // =========================================
    // STATUS COLOURS
    // =========================================

    private String getStatusColor(String status) {

        switch (status.toLowerCase()) {

            case "upcoming":
                return "#2563EB";

            case "active":
                return "#15803D";

            case "past":
                return "#6B7280";

            case "cancelled":
                return "#DC2626";

            default:
                return "#6B7280";
        }
    }

    // =========================================
    // BUTTON STYLE
    // =========================================

    private void stylePrimaryButton(Button button) {

        button.setStyle(
                "-fx-background-color: " + PURPLE + ";"
                + "-fx-text-fill: white;"
                + "-fx-padding: 10 18 10 18;"
                + "-fx-background-radius: 8;"
                + "-fx-cursor: hand;"
        );
    }

    // =========================================
    // PAGE DISPLAY
    // =========================================

    private void setPage(VBox content) {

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

        root.getChildren().clear();

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        root.getChildren().add(scrollPane);
    }
    
    private boolean hasEventEnded(Event event) {

    try {
        DateTimeFormatter dateFormat =
                DateTimeFormatter.ofPattern(
                        "dd MMMM yyyy", Locale.ENGLISH
                );

        DateTimeFormatter timeFormat =
                DateTimeFormatter.ofPattern(
                        "hh:mm a", Locale.ENGLISH
                );

        LocalDate eventDate = LocalDate.parse(
                event.getDate(), dateFormat
        );

        LocalTime endTime = LocalTime.parse(
                event.getEndTime(), timeFormat
        );

        LocalDateTime eventEnd = LocalDateTime.of(
                eventDate, endTime
        );

        return !LocalDateTime.now().isBefore(eventEnd);

    } catch (Exception e) {
        System.out.println(
                "Unable to check event end time: "
                + e.getMessage()
        );

        return false;
    }
}

    // =========================================
    // GET VIEW AND BACK ACTION
    // =========================================

    public Parent getView() {
        return root;
    }

    public void setOnBackToDashboard(Runnable action) {
        this.onBackToDashboard = action;
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}