package com.umnify.controller;

import com.umnify.model.Event;
import com.umnify.model.User;
import com.umnify.service.EventManager;
import com.umnify.service.ApplicationManager;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.util.Locale;
import java.util.function.Consumer;

public class DiscoverEventsView {

    private VBox root;
    private Runnable onBackToDashboard;
    private Consumer<Parent> onNavigate;
    private User currentUser;

    private VBox eventList;
    private ComboBox<String> categoryFilter;
    private DatePicker dateFilter;

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern(
                    "dd MMMM yyyy",
                    Locale.ENGLISH
            );

    public DiscoverEventsView(User user) {
        this.currentUser = user;
        root = new VBox();
        buildView();
    }

    // =====================================
    // BUILD PAGE
    // =====================================

    private void buildView() {

        root.setStyle("-fx-background-color: #F5F3FF;");

        VBox pageContent = new VBox(20);
        pageContent.setPadding(new Insets(30));
        pageContent.setStyle("-fx-background-color: #F5F3FF;");
        
        // UMnify Branding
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

        // BACK BUTTON
        Button backButton =
                new Button("← Back to Dashboard");

        backButton.setStyle(
                "-fx-background-color: #6D28D9;"
                + "-fx-text-fill: white;"
                + "-fx-padding: 10 18 10 18;"
                + "-fx-background-radius: 8px;"
        );

        backButton.setOnAction(e -> {
            if (onBackToDashboard != null) {
                onBackToDashboard.run();
            }
        });

        // PAGE HEADING
        Label title = new Label("Discover Events");

        title.setFont(Font.font("Arial", 28));

        title.setStyle(
                "-fx-text-fill: #4C1D95;"
                + "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Find your next campus experience!"
        );

        subtitle.setStyle("-fx-text-fill: #6B7280;");

        // FILTERS
        HBox filters = new HBox(15);
        filters.setAlignment(Pos.CENTER_LEFT);

        categoryFilter = new ComboBox<>();

        categoryFilter.getItems().addAll(
                "All Categories",
                "Technology & Coding",
                "Sports & Fitness",
                "Volunteering & Community",
                "Arts & Culture",
                "Academic & Career"
        );

        categoryFilter.setValue("All Categories");
        categoryFilter.setPrefWidth(220);

        dateFilter = new DatePicker();
        dateFilter.setPromptText("Select Date");

        filters.getChildren().addAll(
                categoryFilter,
                dateFilter
        );

        // EVENT LIST
        eventList = new VBox(18);

        refreshEvents();

        categoryFilter.setOnAction(e -> applyFilters());
        dateFilter.setOnAction(e -> applyFilters());

        pageContent.getChildren().addAll(
                brandHeader,
                backButton,
                title,
                subtitle,
                new Separator(),
                filters,
                eventList
        );

        // SCROLL PANE
        ScrollPane scrollPane = new ScrollPane(pageContent);

        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scrollPane.setStyle(
                "-fx-background: #F5F3FF;"
                + "-fx-background-color: #F5F3FF;"
        );

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        root.getChildren().setAll(scrollPane);
    }

    // =====================================
    // LOAD EVENTS
    // =====================================

    private void refreshEvents() {

    eventList.getChildren().clear();

    Event[] events = EventManager.getAllEventsArray();

    int displayedEvents = 0;

    for (int i = 0; i < events.length; i++) {

        Event event = events[i];

        // Hide cancelled events
        if (event.getStatus() != null
                && event.getStatus().equalsIgnoreCase("Cancelled")) {
            continue;
        }

        VBox card = createEventCard(event);

        eventList.getChildren().add(card);

        displayedEvents++;
    }

    if (displayedEvents == 0) {

        Label emptyMessage = new Label(
                "No events available at the moment."
        );

        emptyMessage.setStyle(
                "-fx-text-fill: #6B7280;"
                + "-fx-font-size: 15px;"
        );

        eventList.getChildren().add(emptyMessage);
    }

    applyFilters();
}

    // =====================================
    // FILTER EVENTS
    // =====================================

    private void applyFilters() {

        if (eventList == null || categoryFilter == null) {
            return;
        }

        String selectedCategory = categoryFilter.getValue();

        LocalDate selectedDate = dateFilter.getValue();

        for (var node : eventList.getChildren()) {

            if (!(node instanceof VBox card)) {
                continue;
            }

            Event event = (Event) card.getUserData();

            if (event == null) {
                continue;
            }

            boolean matchesCategory =
                    selectedCategory == null
                    || selectedCategory.equals("All Categories")
                    || selectedCategory.equals(event.getCategory());

            boolean matchesDate = true;

            if (selectedDate != null) {

                try {
                    LocalDate eventDate = LocalDate.parse(
                            event.getDate(),
                            dateFormatter
                    );

                    matchesDate = selectedDate.equals(eventDate);

                } catch (Exception ex) {
                    matchesDate = false;
                }
            }

            boolean matches = matchesCategory && matchesDate;

            card.setVisible(matches);
            card.setManaged(matches);
        }
    }

    // =====================================
    // CREATE EVENT CARD
    // =====================================

    private VBox createEventCard(Event event) {

        VBox card = new VBox(10);

        card.setPadding(new Insets(20));

        card.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 12px;"
                + "-fx-border-color: #DDD6FE;"
                + "-fx-border-radius: 12px;"
        );

        card.setUserData(event);

        // EVENT NAME
        Label name = new Label(event.getEventName());

        name.setFont(Font.font("Arial", 18));

        name.setStyle(
                "-fx-text-fill: #4C1D95;"
                + "-fx-font-weight: bold;"
        );

        name.setWrapText(true);

        // CATEGORY
        Label categoryLabel = new Label(event.getCategory());

        categoryLabel.setStyle("-fx-text-fill: #6D28D9;");

        // DATE
        Label dateLabel =
                new Label("Date: " + event.getDate());

        // VENUE
        Label venueLabel =
                new Label("Venue: " + event.getVenue());

        // REGISTRATION STATUS
        VBox statusBox = new VBox(7);

        String participantStatus =
                getRegistrationStatus(event, "Participant");

        if (participantStatus != null) {

            Label participantLabel = new Label(
                    "Participant: " + participantStatus
            );

            styleStatusLabel(participantLabel, participantStatus);

            statusBox.getChildren().add(participantLabel);
        }

        String committeeStatus =
                getRegistrationStatus(event, "Committee / AJK");

        if (committeeStatus != null) {

            Label committeeLabel = new Label(
                    "Committee / AJK: " + committeeStatus
            );

            styleStatusLabel(committeeLabel, committeeStatus);

            statusBox.getChildren().add(committeeLabel);
        }

        // VIEW DETAILS BUTTON
        Button detailsButton = new Button("View Details");

        detailsButton.setStyle(
                "-fx-background-color: #6D28D9;"
                + "-fx-text-fill: white;"
                + "-fx-background-radius: 8px;"
                + "-fx-padding: 10 18 10 18;"
        );

        detailsButton.setOnAction(e -> {

            EventDetailsView detailsView =
                    new EventDetailsView(event, currentUser);

            detailsView.setOnBackToDiscover(() -> {

                // Refresh registration statuses
                refreshEvents();

                if (onNavigate != null) {
                    onNavigate.accept(getView());
                }
            });

            if (onNavigate != null) {
                onNavigate.accept(detailsView.getView());
            }
        });

        card.getChildren().addAll(
                name,
                categoryLabel,
                dateLabel,
                venueLabel,
                statusBox,
                detailsButton
        );

        return card;
    }

    // =====================================
    // GET REGISTRATION STATUS
    // =====================================

    private String getRegistrationStatus(
            Event event,
            String applicationType) {

        String link;

        if (applicationType.equals("Participant")) {
            link = event.getParticipantLink();
        } else {
            link = event.getCommitteeLink();
        }

        if (link == null || link.isBlank()) {
            return null;
        }

        String status =
                ApplicationManager.getRegistrationStatus(
                        currentUser.getMatrixNumber(),
                        event,
                        applicationType
                );

        switch (status) {

            case "OPEN":
                return "OPEN";

            case "NOT_OPEN":
                return "NOT OPEN";

            case "CLOSED":
                return "CLOSED";

            case "FULL":
                return "FULL";

            case "ALREADY_APPLIED":
                return "ALREADY SUBMITTED";

            case "CANCELLED":
                return "CANCELLED";

            default:
                return "UNAVAILABLE";
        }
    }

    // =====================================
    // STYLE STATUS LABELS
    // =====================================

    private void styleStatusLabel(
            Label label,
            String status) {

        String textColor;

        switch (status) {

            case "OPEN":
                textColor = "#15803D";
                break;

            case "FULL":
            case "CLOSED":
            case "CANCELLED":
            case "UNAVAILABLE":
                textColor = "#DC2626";
                break;

            case "ALREADY SUBMITTED":
                textColor = "#2563EB";
                break;

            default:
                textColor = "#D97706";
                break;
        }

        label.setStyle(
                "-fx-text-fill: " + textColor + ";"
                + "-fx-font-size: 13px;"
                + "-fx-font-weight: bold;"
        );
    }

    // =====================================
    // NAVIGATION METHODS
    // =====================================

    public void setOnBackToDashboard(Runnable action) {
        this.onBackToDashboard = action;
    }

    public void setOnNavigate(Consumer<Parent> action) {
        this.onNavigate = action;
    }

    public Parent getView() {
        return root;
    }
}