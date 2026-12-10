package com.umnify.controller;

import com.umnify.model.Event;
import com.umnify.model.User;
import com.umnify.service.ApplicationManager;
import com.umnify.exception.ApplicationRegistrationException;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class EventDetailsView {

    private BorderPane root;
    private Runnable onBackToDiscover;

    private User currentUser;
    private Event currentEvent;

    private final String PURPLE = "#6C3FC5";
    private final String LIGHT_PURPLE = "#F3EEFF";

    public EventDetailsView(Event event, User user) {

        this.currentEvent = event;
        this.currentUser = user;

        createView();
    }

    private void createView() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #F8F7FC;");

        Button backButton =
                new Button("← Back to Discover Events");

        backButton.setStyle(
                "-fx-background-color: " + LIGHT_PURPLE + ";"
                + "-fx-text-fill: " + PURPLE + ";"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 10;"
                + "-fx-padding: 10 16;"
        );

        backButton.setOnAction(e -> {
            if (onBackToDiscover != null) {
                onBackToDiscover.run();
            }
        });

        HBox header = new HBox(backButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20, 30, 10, 30));

        root.setTop(header);

        VBox content = new VBox(22);
        content.setMaxWidth(850);
        content.setPadding(new Insets(25));

        content.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 18;"
                + "-fx-border-color: #E8E2F5;"
                + "-fx-border-radius: 18;"
        );

        Label categoryLabel =
                new Label(currentEvent.getCategory());

        categoryLabel.setStyle(
                "-fx-background-color: " + LIGHT_PURPLE + ";"
                + "-fx-text-fill: " + PURPLE + ";"
                + "-fx-padding: 7 14;"
                + "-fx-background-radius: 20;"
                + "-fx-font-weight: bold;"
        );

        Label title = new Label(currentEvent.getEventName());
        title.setWrapText(true);

        title.setStyle(
                "-fx-font-size: 28px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: " + PURPLE + ";"
        );

        // ABOUT EVENT
        VBox descriptionBox = new VBox(
                10,
                createHeading("About This Event"),
                createText(currentEvent.getDescription())
        );

        // EVENT INFORMATION
        VBox informationBox = new VBox(15);

        informationBox.getChildren().addAll(
                createInfoBox(
                        createHeading("Date"),
                        createText(currentEvent.getDate())
                ),
                createInfoBox(
                        createHeading("Time"),
                        createText(
                                currentEvent.getStartTime()
                                + " - "
                                + currentEvent.getEndTime()
                        )
                ),
                createInfoBox(
                        createHeading("Venue"),
                        createText(currentEvent.getVenue())
                ),
                createInfoBox(
                        createHeading("Organiser"),
                        createText(currentEvent.getOrganiser())
                )
        );

        // REGISTRATION PERIOD
        VBox registrationPeriodBox = new VBox(8);

        registrationPeriodBox.getChildren().addAll(
                createHeading("Registration Period"),
                createText(
                        "Opens: "
                        + currentEvent.getRegistrationOpenDate()
                        + " "
                        + currentEvent.getRegistrationOpenTime()
                ),
                createText(
                        "Closes: "
                        + currentEvent.getRegistrationCloseDate()
                        + " "
                        + currentEvent.getRegistrationCloseTime()
                )
        );

        // REGISTRATION OPTIONS
        VBox registrationBox = new VBox(15);

        registrationBox.getChildren().addAll(
                createHeading("Registration"),
                createText(
                        "Choose your preferred registration option below."
                )
        );

        String participantLink =
                currentEvent.getParticipantLink();

        String committeeLink =
                currentEvent.getCommitteeLink();

        if (participantLink != null
                && !participantLink.isBlank()) {

            registrationBox.getChildren().add(
                    createRegistrationSection(
                            "Participant",
                            "Register as Participant",
                            participantLink
                    )
            );
        }

        if (committeeLink != null
                && !committeeLink.isBlank()) {

            registrationBox.getChildren().add(
                    createRegistrationSection(
                            "Committee / AJK",
                            "Apply as Committee / AJK",
                            committeeLink
                    )
            );
        }

        if ((participantLink == null || participantLink.isBlank())
                && (committeeLink == null || committeeLink.isBlank())) {

            registrationBox.getChildren().add(
                    createText(
                            "Registration links are not available yet."
                    )
            );
        }

        content.getChildren().addAll(
                categoryLabel,
                title,
                descriptionBox,
                informationBox,
                registrationPeriodBox,
                registrationBox
        );

        VBox pageContent = new VBox(content);
        pageContent.setAlignment(Pos.TOP_CENTER);
        pageContent.setPadding(new Insets(20, 30, 40, 30));

        ScrollPane scrollPane = new ScrollPane(pageContent);

        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scrollPane.setStyle(
                "-fx-background-color: transparent;"
                + "-fx-background: #F8F7FC;"
        );

        root.setCenter(scrollPane);
    }

    // =========================================
    // REGISTRATION SECTION
    // =========================================

    private VBox createRegistrationSection(
            String applicationType,
            String buttonText,
            String registrationLink) {

        VBox section = new VBox(10);

        Label statusLabel = createText("");

        Button registerButton =
                createRegistrationButton(buttonText);

        Button submittedButton =
                createRegistrationButton("I've Submitted");

        updateRegistrationDisplay(
                applicationType,
                registerButton,
                submittedButton,
                statusLabel
        );

        registerButton.setOnAction(e -> {

            String status =
                    ApplicationManager.getRegistrationStatus(
                            currentUser.getMatrixNumber(),
                            currentEvent,
                            applicationType
                    );

            if (status.equals("OPEN")) {
                openRegistrationLink(registrationLink);
            } else {
                updateRegistrationDisplay(
                        applicationType,
                        registerButton,
                        submittedButton,
                        statusLabel
                );
            }
        });

        submittedButton.setOnAction(e -> {

            String status =
                    ApplicationManager.getRegistrationStatus(
                            currentUser.getMatrixNumber(),
                            currentEvent,
                            applicationType
                    );

            if (!status.equals("OPEN")) {

                updateRegistrationDisplay(
                        applicationType,
                        registerButton,
                        submittedButton,
                        statusLabel
                );

                return;
            }

            Alert confirmation = new Alert(
                    Alert.AlertType.CONFIRMATION
            );

            confirmation.setTitle("Confirm Submission");

            confirmation.setHeaderText(
                    "Confirm " + applicationType + " Submission"
            );

            confirmation.setContentText(
                    "Have you submitted the Google Form for "
                    + applicationType + "?"
            );

            ButtonType yesButton = new ButtonType(
                    "Yes, I've Submitted",
                    ButtonBar.ButtonData.YES
            );

            ButtonType cancelButton = new ButtonType(
                    "Not Yet",
                    ButtonBar.ButtonData.CANCEL_CLOSE
            );

            confirmation.getButtonTypes().setAll(
                    yesButton, cancelButton
            );

            confirmation.showAndWait().ifPresent(response -> {

                if (response == yesButton) {

                    try {

                        ApplicationManager.registerStudentWithException(
                                currentUser.getMatrixNumber(),
                                currentEvent,
                                applicationType
                        );

                        Alert success = new Alert(
                                Alert.AlertType.INFORMATION
                        );

                        success.setTitle("UMnify");

                        success.setHeaderText(
                                "Confirmation Recorded!"
                        );

                        success.setContentText(
                                "Your " + applicationType
                                + " application is now Pending. "
                                + "You can track it in My Activities."
                        );

                        success.showAndWait();

                    } catch (ApplicationRegistrationException ex) {

                        Alert error = new Alert(
                                Alert.AlertType.WARNING
                        );

                        error.setTitle("Registration Unsuccessful");

                        error.setHeaderText(
                                "Unable to Record Application"
                        );

                        error.setContentText(ex.getMessage());

                        error.showAndWait();
                    }

                    updateRegistrationDisplay(
                            applicationType,
                            registerButton,
                            submittedButton,
                            statusLabel
                    );
                }
            });
        });

        section.getChildren().addAll(
                registerButton,
                submittedButton,
                statusLabel
        );

        return section;
    }

    // =========================================
    // UPDATE REGISTRATION DISPLAY
    // =========================================

    private void updateRegistrationDisplay(
            String applicationType,
            Button registerButton,
            Button submittedButton,
            Label statusLabel) {

        String status =
                ApplicationManager.getRegistrationStatus(
                        currentUser.getMatrixNumber(),
                        currentEvent,
                        applicationType
                );

        registerButton.setDisable(!status.equals("OPEN"));
        submittedButton.setDisable(!status.equals("OPEN"));

        switch (status) {

            case "OPEN":
                statusLabel.setText("Registration is OPEN.");
                statusLabel.setStyle("-fx-text-fill: #15803D;");
                break;

            case "NOT_OPEN":
                statusLabel.setText(
                        "Registration has not opened yet."
                );
                statusLabel.setStyle("-fx-text-fill: #D97706;");
                break;

            case "CLOSED":
                statusLabel.setText(
                        "Registration period has CLOSED."
                );
                statusLabel.setStyle("-fx-text-fill: #DC2626;");
                break;

            case "FULL":
                statusLabel.setText(
                        "FULL - Capacity reached."
                );
                statusLabel.setStyle("-fx-text-fill: #DC2626;");
                break;

            case "ALREADY_APPLIED":
                registerButton.setDisable(true);
                submittedButton.setDisable(true);
                submittedButton.setText("Already Submitted");

                statusLabel.setText(
                        "Your application has already been recorded."
                );

                statusLabel.setStyle("-fx-text-fill: #15803D;");
                break;

            case "CANCELLED":
                statusLabel.setText("This event has been cancelled.");
                statusLabel.setStyle("-fx-text-fill: #DC2626;");
                break;

            default:
                statusLabel.setText(
                        "Registration information is unavailable."
                );

                statusLabel.setStyle("-fx-text-fill: #DC2626;");
                break;
        }
    }

    // =========================================
    // UI HELPERS
    // =========================================

    private Label createHeading(String text) {

        Label label = new Label(text);

        label.setStyle(
                "-fx-font-size: 17px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: " + PURPLE + ";"
        );

        return label;
    }

    private Label createText(String text) {

        Label label = new Label(
                text == null ? "" : text
        );

        label.setWrapText(true);

        label.setStyle(
                "-fx-font-size: 14px;"
                + "-fx-text-fill: #555555;"
        );

        return label;
    }

    private VBox createInfoBox(
            Label heading,
            Label value) {

        VBox box = new VBox(6, heading, value);

        box.setPadding(new Insets(14));

        box.setStyle(
                "-fx-background-color: #FAF9FD;"
                + "-fx-background-radius: 10;"
        );

        return box;
    }

    private Button createRegistrationButton(String text) {

        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);

        button.setStyle(
                "-fx-background-color: " + PURPLE + ";"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 10;"
                + "-fx-padding: 13;"
        );

        return button;
    }

    private void openRegistrationLink(String url) {

        try {
            java.awt.Desktop.getDesktop().browse(
                    new java.net.URI(url)
            );

        } catch (Exception e) {

            Alert alert = new Alert(
                    Alert.AlertType.ERROR
            );

            alert.setTitle("Unable to Open Link");

            alert.setContentText(
                    "Could not open the registration link."
            );

            alert.showAndWait();
        }
    }

    // =========================================
    // NAVIGATION
    // =========================================

    public Parent getView() {
        return root;
    }

    public void setOnBackToDiscover(Runnable action) {
        this.onBackToDiscover = action;
    }
}