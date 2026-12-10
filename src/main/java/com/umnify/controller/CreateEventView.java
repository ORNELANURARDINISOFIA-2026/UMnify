package com.umnify.controller;

import com.umnify.model.Event;
import com.umnify.model.User;
import com.umnify.service.EventManager;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class CreateEventView {

    private VBox root;
    private User currentUser;
    private Runnable onBackToDashboard;

    private TextField eventNameField;
    private ComboBox<String> categoryBox;
    private TextArea descriptionArea;
    private DatePicker datePicker;
    private TextField startTimeField;
    private TextField endTimeField;
    private TextField venueField;

    private CheckBox participantCheckBox;
    private CheckBox committeeCheckBox;

    private TextField participantLinkField;
    private TextField committeeLinkField;

    // New registration settings
    private DatePicker registrationOpenDate;
    private TextField registrationOpenTime;

    private DatePicker registrationCloseDate;
    private TextField registrationCloseTime;

    private CheckBox participantUnlimited;
    private TextField participantCapacityField;

    private CheckBox committeeUnlimited;
    private TextField committeeCapacityField;

    private final DateTimeFormatter timeFormatter =
            DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.ENGLISH);

    public CreateEventView(User user) {
        this.currentUser = user;
        buildView();
    }

    private void buildView() {

        root = new VBox();
        root.setStyle("-fx-background-color: #F5F3FF;");

        // HEADER
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20, 30, 20, 30));
        header.setStyle("-fx-background-color: #6D28D9;");

        Button backButton = new Button("< Back");

        backButton.setStyle(
                "-fx-background-color: white;"
                + "-fx-text-fill: #6D28D9;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 8px;"
        );

        backButton.setOnAction(e -> {
            if (onBackToDashboard != null) {
                onBackToDashboard.run();
            }
        });

        Image logoImage = new Image(
        getClass().getResourceAsStream("/images/umnify-logo.jpeg")
);

ImageView logo = new ImageView(logoImage);
logo.setFitWidth(50);
logo.setFitHeight(50);
logo.setPreserveRatio(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        header.getChildren().addAll(backButton, spacer, logo);

        // FORM TITLE
        Label title = new Label("Create New Event");
        title.setFont(Font.font("Arial", 27));
        title.setStyle(
                "-fx-text-fill: #4C1D95;"
                + "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Fill in the details below to publish your event."
        );
        subtitle.setStyle("-fx-text-fill: #6B7280;");

        // FORM
        VBox form = new VBox(15);
        form.setPadding(new Insets(25));
        form.setMaxWidth(750);
        form.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 15px;"
                + "-fx-border-color: #DDD6FE;"
                + "-fx-border-radius: 15px;"
        );

        eventNameField = new TextField();
        eventNameField.setPromptText("Enter event name");

        categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll(
                "Technology & Coding",
                "Sports & Fitness",
                "Volunteering & Community",
                "Arts & Culture",
                "Academic & Career"
        );
        categoryBox.setPromptText("Select event category");
        categoryBox.setMaxWidth(Double.MAX_VALUE);

        descriptionArea = new TextArea();
        descriptionArea.setPromptText("Describe your event...");
        descriptionArea.setWrapText(true);
        descriptionArea.setPrefRowCount(4);

        datePicker = createDatePicker("Select event date");

        startTimeField = new TextField();
        startTimeField.setPromptText("Example: 09:00 AM");

        endTimeField = new TextField();
        endTimeField.setPromptText("Example: 12:00 PM");

        venueField = new TextField();
        venueField.setPromptText("Enter event venue");

        // REGISTRATION OPTIONS
        Label registrationTitle = createSectionTitle(
                "Registration Options"
        );

        Label registrationSubtitle = new Label(
                "Select at least one registration type."
        );
        registrationSubtitle.setStyle("-fx-text-fill: #6B7280;");

        participantCheckBox =
                new CheckBox("Participant Registration");

        committeeCheckBox =
                new CheckBox("Committee / AJK Registration");

        participantLinkField = new TextField();
        participantLinkField.setPromptText(
                "Paste Participant Google Form URL"
        );
        participantLinkField.setDisable(true);

        committeeLinkField = new TextField();
        committeeLinkField.setPromptText(
                "Paste Committee / AJK Google Form URL"
        );
        committeeLinkField.setDisable(true);

        participantCheckBox.selectedProperty().addListener(
                (obs, oldValue, newValue) -> {
                    participantLinkField.setDisable(!newValue);

                    if (!newValue) {
                        participantLinkField.clear();
                    }
                }
        );

        committeeCheckBox.selectedProperty().addListener(
                (obs, oldValue, newValue) -> {
                    committeeLinkField.setDisable(!newValue);

                    if (!newValue) {
                        committeeLinkField.clear();
                    }
                }
        );

        // REGISTRATION PERIOD
        Label periodTitle = createSectionTitle(
                "Registration Period"
        );

        Label periodSubtitle = new Label(
                "Choose when students can start and stop applying."
        );
        periodSubtitle.setStyle("-fx-text-fill: #6B7280;");

        registrationOpenDate =
                createDatePicker("Registration opening date");

        registrationOpenTime = new TextField();
        registrationOpenTime.setPromptText("Example: 09:00 AM");

        registrationCloseDate =
                createDatePicker("Registration closing date");

        registrationCloseTime = new TextField();
        registrationCloseTime.setPromptText("Example: 11:59 PM");

        // CAPACITY SETTINGS
        Label capacityTitle = createSectionTitle(
                "Application Capacity"
        );

        Label capacitySubtitle = new Label(
                "Set separate limits for each registration type."
        );
        capacitySubtitle.setStyle("-fx-text-fill: #6B7280;");

        participantUnlimited = new CheckBox("Unlimited capacity");
        participantCapacityField = new TextField();
        participantCapacityField.setPromptText(
                "Maximum number of participants"
        );

        participantUnlimited.setSelected(true);
        participantCapacityField.setDisable(true);

        participantUnlimited.selectedProperty().addListener(
                (obs, oldValue, newValue) -> {
                    participantCapacityField.setDisable(newValue);

                    if (newValue) {
                        participantCapacityField.clear();
                    }
                }
        );

        committeeUnlimited = new CheckBox("Unlimited capacity");
        committeeCapacityField = new TextField();
        committeeCapacityField.setPromptText(
                "Maximum number of committee members"
        );

        committeeUnlimited.setSelected(true);
        committeeCapacityField.setDisable(true);

        committeeUnlimited.selectedProperty().addListener(
                (obs, oldValue, newValue) -> {
                    committeeCapacityField.setDisable(newValue);

                    if (newValue) {
                        committeeCapacityField.clear();
                    }
                }
        );

        // PUBLISH BUTTON
        Button publishButton = new Button("Publish Event");

        publishButton.setMaxWidth(Double.MAX_VALUE);
        publishButton.setStyle(
                "-fx-background-color: #6D28D9;"
                + "-fx-text-fill: white;"
                + "-fx-font-size: 15px;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 14px;"
                + "-fx-background-radius: 8px;"
        );

        publishButton.setOnAction(e -> publishEvent());

        // FORM CONTENT
        form.getChildren().addAll(
                createLabel("Event Name"),
                eventNameField,

                createLabel("Category"),
                categoryBox,

                createLabel("Description"),
                descriptionArea,

                createLabel("Event Date"),
                datePicker,

                createLabel("Start Time"),
                startTimeField,

                createLabel("End Time"),
                endTimeField,

                createLabel("Venue"),
                venueField,

                new Separator(),

                registrationTitle,
                registrationSubtitle,
                participantCheckBox,
                participantLinkField,
                committeeCheckBox,
                committeeLinkField,

                new Separator(),

                periodTitle,
                periodSubtitle,

                createLabel("Registration Opens - Date"),
                registrationOpenDate,

                createLabel("Registration Opens - Time"),
                registrationOpenTime,

                createLabel("Registration Closes - Date"),
                registrationCloseDate,

                createLabel("Registration Closes - Time"),
                registrationCloseTime,

                new Separator(),

                capacityTitle,
                capacitySubtitle,

                createLabel("Participant Capacity"),
                participantUnlimited,
                participantCapacityField,

                createLabel("Committee / AJK Capacity"),
                committeeUnlimited,
                committeeCapacityField,

                new Separator(),

                publishButton
        );

        VBox pageContent = new VBox(20);
        pageContent.setAlignment(Pos.TOP_CENTER);
        pageContent.setPadding(new Insets(30));

        pageContent.getChildren().addAll(
                title,
                subtitle,
                form
        );

        ScrollPane scrollPane = new ScrollPane(pageContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background: #F5F3FF;"
                + "-fx-background-color: #F5F3FF;"
        );

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        root.getChildren().addAll(header, scrollPane);
    }

    private DatePicker createDatePicker(String prompt) {

        DatePicker picker = new DatePicker();
        picker.setPromptText(prompt);
        picker.setMaxWidth(Double.MAX_VALUE);

        picker.setDayCellFactory(datePicker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);

                if (date.isBefore(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #EEEEEE;");
                }
            }
        });

        return picker;
    }

    private Label createLabel(String text) {

        Label label = new Label(text);
        label.setFont(Font.font("Arial", 14));
        label.setStyle(
                "-fx-text-fill: #374151;"
                + "-fx-font-weight: bold;"
        );

        return label;
    }

    private Label createSectionTitle(String text) {

        Label label = new Label(text);
        label.setFont(Font.font("Arial", 17));
        label.setStyle(
                "-fx-text-fill: #4C1D95;"
                + "-fx-font-weight: bold;"
        );

        return label;
    }

    private boolean isValidUrl(String link) {

        try {
            URI uri = URI.create(link.trim());

            return ("http".equalsIgnoreCase(uri.getScheme())
                    || "https".equalsIgnoreCase(uri.getScheme()))
                    && uri.getHost() != null;

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private boolean isValidTime(String time) {

        try {
            LocalTime.parse(
                    time.trim().toUpperCase(),
                    timeFormatter
            );
            return true;

        } catch (Exception e) {
            return false;
        }
    }

    private void publishEvent() {

        // REQUIRED EVENT DETAILS
        if (eventNameField.getText().trim().isEmpty()
                || categoryBox.getValue() == null
                || descriptionArea.getText().trim().isEmpty()
                || datePicker.getValue() == null
                || startTimeField.getText().trim().isEmpty()
                || endTimeField.getText().trim().isEmpty()
                || venueField.getText().trim().isEmpty()) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Missing Information",
                    "Please complete all event details."
            );
            return;
        }

        // EVENT DATE
        LocalDate eventDate = datePicker.getValue();

        if (eventDate.isBefore(LocalDate.now())) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Date",
                    "Please select today or a future date."
            );
            return;
        }

        // EVENT TIME
        if (!isValidTime(startTimeField.getText())
                || !isValidTime(endTimeField.getText())) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Time Format",
                    "Use the format 09:00 AM or 02:30 PM."
            );
            return;
        }

        LocalTime eventStart = LocalTime.parse(
                startTimeField.getText().trim().toUpperCase(),
                timeFormatter
        );

        LocalTime eventEnd = LocalTime.parse(
                endTimeField.getText().trim().toUpperCase(),
                timeFormatter
        );

        if (!eventEnd.isAfter(eventStart)) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Event Time",
                    "End time must be later than start time."
            );
            return;
        }

        // REGISTRATION TYPE
        if (!participantCheckBox.isSelected()
                && !committeeCheckBox.isSelected()) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Registration Required",
                    "Select Participant or Committee/AJK registration."
            );
            return;
        }

        // GOOGLE FORM LINKS
        String participantLink = "";
        String committeeLink = "";

        if (participantCheckBox.isSelected()) {

            participantLink = participantLinkField.getText().trim();

            if (!isValidUrl(participantLink)) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Invalid Participant URL",
                        "Enter a valid Participant Google Form URL."
                );
                return;
            }
        }

        if (committeeCheckBox.isSelected()) {

            committeeLink = committeeLinkField.getText().trim();

            if (!isValidUrl(committeeLink)) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Invalid Committee URL",
                        "Enter a valid Committee/AJK Google Form URL."
                );
                return;
            }
        }

        // REGISTRATION PERIOD REQUIRED
        if (registrationOpenDate.getValue() == null
                || registrationCloseDate.getValue() == null
                || registrationOpenTime.getText().trim().isEmpty()
                || registrationCloseTime.getText().trim().isEmpty()) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Missing Registration Period",
                    "Please enter the opening and closing dates and times."
            );
            return;
        }

        if (!isValidTime(registrationOpenTime.getText())
                || !isValidTime(registrationCloseTime.getText())) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Registration Time",
                    "Use the format 09:00 AM or 02:30 PM."
            );
            return;
        }

        LocalDateTime opens = LocalDateTime.of(
                registrationOpenDate.getValue(),
                LocalTime.parse(
                        registrationOpenTime.getText().trim().toUpperCase(),
                        timeFormatter
                )
        );

        LocalDateTime closes = LocalDateTime.of(
                registrationCloseDate.getValue(),
                LocalTime.parse(
                        registrationCloseTime.getText().trim().toUpperCase(),
                        timeFormatter
                )
        );

        LocalDateTime eventStartDateTime =
                LocalDateTime.of(eventDate, eventStart);

        if (!opens.isBefore(closes)) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Registration Period",
                    "Registration closing must be later than opening."
            );
            return;
        }

        if (closes.isAfter(eventStartDateTime)) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Closing Date",
                    "Registration must close before the event starts."
            );
            return;
        }

        // CAPACITY
        int participantCapacity = 0;
        int committeeCapacity = 0;

        try {

            if (participantCheckBox.isSelected()
                    && !participantUnlimited.isSelected()) {

                participantCapacity = Integer.parseInt(
                        participantCapacityField.getText().trim()
                );

                if (participantCapacity <= 0) {
                    throw new NumberFormatException();
                }
            }

            if (committeeCheckBox.isSelected()
                    && !committeeUnlimited.isSelected()) {

                committeeCapacity = Integer.parseInt(
                        committeeCapacityField.getText().trim()
                );

                if (committeeCapacity <= 0) {
                    throw new NumberFormatException();
                }
            }

        } catch (NumberFormatException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Capacity",
                    "Enter a positive whole number for each limited capacity."
            );
            return;
        }

        // FORMAT DATES
        String formattedDate = eventDate.format(dateFormatter);

        String formattedOpenDate =
                registrationOpenDate.getValue().format(dateFormatter);

        String formattedCloseDate =
                registrationCloseDate.getValue().format(dateFormatter);

        // CREATE EVENT
        Event event = new Event(
                eventNameField.getText().trim(),
                categoryBox.getValue(),
                descriptionArea.getText().trim().replace("\n", " ").replace("\r", " "),
                formattedDate,
                startTimeField.getText().trim().toUpperCase(),
                endTimeField.getText().trim().toUpperCase(),
                venueField.getText().trim(),
                currentUser.getFullName(),
                participantLink,
                committeeLink,
                "Upcoming",
                currentUser.getMatrixNumber(),

                formattedOpenDate,
                registrationOpenTime.getText().trim().toUpperCase(),
                formattedCloseDate,
                registrationCloseTime.getText().trim().toUpperCase(),

                participantCapacity,
                committeeCapacity
        );

        // SAVE EVENT
        boolean saved = EventManager.addEvent(event);

        if (saved) {

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Event Published!",
                    "Your event has been successfully published."
            );

            if (onBackToDashboard != null) {
                onBackToDashboard.run();
            }

        } else {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Publish Failed",
                    "Unable to save the event. Please try again."
            );
        }
    }

    private void showAlert(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void setOnBackToDashboard(Runnable action) {
        this.onBackToDashboard = action;
    }

    public Parent getView() {
        return root;
    }
}