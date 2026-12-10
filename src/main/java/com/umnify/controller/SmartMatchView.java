package com.umnify.controller;

import com.umnify.model.User;
import com.umnify.service.SmartMatchService;
import com.umnify.service.SmartMatchService.Recommendation;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;


public class SmartMatchView {

    private VBox root;
    private User currentUser;
    private Runnable onBackToDashboard;

    private ComboBox<String> interestBox;
    private ComboBox<String> activityBox;
    private ComboBox<String> participationBox;
    private ComboBox<String> frequencyBox;
    private ComboBox<String> goalBox;

    private VBox resultsBox;
    private Button matchButton;
    private Label statusLabel;

    private final String PURPLE = "#6D28D9";
    private final String DARK_PURPLE = "#4C1D95";
    private final String LIGHT_PURPLE = "#F5F3FF";

    public SmartMatchView(User user) {
        currentUser = user;
        buildView();
        loadSavedAnswers();
    }

    private void buildView() {

        root = new VBox();
        root.setStyle("-fx-background-color: " + LIGHT_PURPLE + ";");

        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: " + LIGHT_PURPLE + ";");

        Button backButton = new Button("← Back to Dashboard");

        backButton.setStyle(
            "-fx-background-color: " + PURPLE + ";"
            + "-fx-text-fill: white;"
            + "-fx-padding: 10 18;"
            + "-fx-background-radius: 8;"
        );

        backButton.setOnAction(e -> {
            if (onBackToDashboard != null) {
                onBackToDashboard.run();
            }
        });

        Label title = new Label("SmartMatch");
        title.setFont(Font.font("Arial", 28));

        title.setStyle(
            "-fx-text-fill: " + DARK_PURPLE + ";"
            + "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
            "Discover campus events that match your interests and goals."
        );

        subtitle.setWrapText(true);
        subtitle.setStyle("-fx-text-fill: #6B7280;");

        VBox questionnaire = new VBox(18);
        questionnaire.setPadding(new Insets(22));

        questionnaire.setStyle(
            "-fx-background-color: white;"
            + "-fx-background-radius: 14;"
            + "-fx-border-color: #DDD6FE;"
            + "-fx-border-radius: 14;"
        );

        Label formTitle = new Label("Your Preferences");
        formTitle.setFont(Font.font("Arial", 20));

        formTitle.setStyle(
            "-fx-text-fill: " + DARK_PURPLE + ";"
            + "-fx-font-weight: bold;"
        );

        interestBox = createComboBox(
            "Select your main interest",
            "Technology & Coding",
            "Sports & Fitness",
            "Volunteering & Community",
            "Arts & Culture",
            "Academic & Career"
        );

        activityBox = createComboBox(
            "Select preferred activity",
            "Workshops & Learning",
            "Competitions",
            "Social & Networking",
            "Community Service",
            "Creative Activities"
        );

        participationBox = createComboBox(
            "Select participation style",
            "Individually",
            "Small groups",
            "Large groups",
            "As a committee / AJK",
            "No preference"
        );

        frequencyBox = createComboBox(
            "Select activity frequency",
            "Once a week",
            "Twice a month",
            "Once a month",
            "Occasionally",
            "Whenever I'm available"
        );

        goalBox = createComboBox(
            "Select your personal goal",
            "New Skills",
            "New Friends & Connections",
            "Career Opportunities",
            "Personal Development",
            "Fun & Experiences"
        );

        questionnaire.getChildren().addAll(
            formTitle,
            createQuestion(
                "1. What are your main interests?", interestBox
            ),
            createQuestion(
                "2. What type of activities do you prefer?", activityBox
            ),
            createQuestion(
                "3. How do you prefer to participate?", participationBox
            ),
            createQuestion(
                "4. How often would you like to join campus activities?", frequencyBox
            ),
            createQuestion(
                "5. What do you hope to gain?", goalBox
            )
        );

        statusLabel = new Label();
        statusLabel.setWrapText(true);

        statusLabel.setStyle(
            "-fx-text-fill: " + DARK_PURPLE + ";"
            + "-fx-font-weight: bold;"
            + "-fx-font-size: 14px;"
        );

        matchButton = new Button("Find My Matches");
        matchButton.setMaxWidth(Double.MAX_VALUE);

        matchButton.setStyle(
            "-fx-background-color: " + PURPLE + ";"
            + "-fx-text-fill: white;"
            + "-fx-font-weight: bold;"
            + "-fx-font-size: 14px;"
            + "-fx-padding: 13;"
            + "-fx-background-radius: 9;"
            + "-fx-cursor: hand;"
        );

        matchButton.setOnAction(e -> findMatches());

        resultsBox = new VBox(15);

        content.getChildren().addAll(
            backButton,
            title,
            subtitle,
            questionnaire,
            statusLabel,
            matchButton,
            resultsBox
        );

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

    private ComboBox<String> createComboBox(
        String prompt, String... options
    ) {

        ComboBox<String> comboBox = new ComboBox<>();

        comboBox.getItems().addAll(options);
        comboBox.setPromptText(prompt);
        comboBox.setMaxWidth(Double.MAX_VALUE);
        comboBox.setPrefHeight(40);

        return comboBox;
    }

    private VBox createQuestion(
        String question, ComboBox<String> comboBox
    ) {

        Label label = new Label(question);
        label.setWrapText(true);
        label.setFont(Font.font("Arial", 14));

        label.setStyle(
            "-fx-text-fill: " + DARK_PURPLE + ";"
            + "-fx-font-weight: bold;"
        );

        return new VBox(8, label, comboBox);
    }

    private void loadSavedAnswers() {

        String matrixNumber = currentUser.getMatrixNumber();

        if (SmartMatchService.hasAnswered(matrixNumber)) {

            String[] saved =
                SmartMatchService.loadPreferences(matrixNumber);

            if (saved != null) {

                interestBox.setValue(saved[1]);
                activityBox.setValue(saved[2]);
                participationBox.setValue(saved[3]);
                frequencyBox.setValue(saved[4]);
                goalBox.setValue(saved[5]);

                interestBox.setDisable(true);
                activityBox.setDisable(true);
                participationBox.setDisable(true);
                frequencyBox.setDisable(true);
                goalBox.setDisable(true);

                matchButton.setDisable(true);
                matchButton.setText("Already Submitted");

                statusLabel.setText(
                    "You have already completed SmartMatch. "
                    + "Your answers are saved permanently."
                );

                Recommendation[] recommendations =
                    SmartMatchService.getRecommendations(
                        saved[1],
                        saved[2],
                        saved[3],
                        saved[4],
                        saved[5]
                    );

                displayResults(recommendations);

            } else {

                statusLabel.setText(
                    "Your SmartMatch submission exists, "
                    + "but your saved answers could not be loaded."
                );

                matchButton.setDisable(true);
            }

        } else {

            statusLabel.setText(
                "You can complete SmartMatch only once per account."
            );
        }
    }

    private void findMatches() {

        if (interestBox.getValue() == null
            || activityBox.getValue() == null
            || participationBox.getValue() == null
            || frequencyBox.getValue() == null
            || goalBox.getValue() == null) {

            showAlert(
                Alert.AlertType.WARNING,
                "Incomplete Questionnaire",
                "Please answer all five questions before finding your matches."
            );

            return;
        }

        boolean saved = SmartMatchService.savePreferences(
            currentUser.getMatrixNumber(),
            interestBox.getValue(),
            activityBox.getValue(),
            participationBox.getValue(),
            frequencyBox.getValue(),
            goalBox.getValue()
        );

        if (!saved) {

            showAlert(
                Alert.AlertType.WARNING,
                "Submission Unsuccessful",
                "You may have already submitted SmartMatch, "
                + "or your answers could not be saved."
            );

            loadSavedAnswers();
            return;
        }

        interestBox.setDisable(true);
        activityBox.setDisable(true);
        participationBox.setDisable(true);
        frequencyBox.setDisable(true);
        goalBox.setDisable(true);

        matchButton.setDisable(true);
        matchButton.setText("Already Submitted");

        statusLabel.setText(
            "Your SmartMatch answers have been saved successfully!"
        );

        Recommendation[] recommendations =
            SmartMatchService.getRecommendations(
                interestBox.getValue(),
                activityBox.getValue(),
                participationBox.getValue(),
                frequencyBox.getValue(),
                goalBox.getValue()
            );

        displayResults(recommendations);
    }

    private void displayResults(
        Recommendation[] recommendations) {

    resultsBox.getChildren().clear();

    Label heading = new Label("Your Top 3 Matches");
    heading.setFont(Font.font("Arial", 22));

    heading.setStyle(
        "-fx-text-fill: " + DARK_PURPLE + ";"
        + "-fx-font-weight: bold;"
    );

    Label explanation = new Label(
        "Based on your five preferences, "
        + "here are your recommended events."
    );

    explanation.setWrapText(true);
    explanation.setStyle("-fx-text-fill: #6B7280;");

    resultsBox.getChildren().addAll(heading, explanation);

    if (recommendations.length == 0) {

        Label noResults = new Label(
            "There are currently no matching events. "
            + "Please check again when more events are published."
        );

        noResults.setWrapText(true);
        resultsBox.getChildren().add(noResults);

        return;
    }

    int rank = 1;

    for (int i = 0; i < recommendations.length; i++) {

        Recommendation recommendation = recommendations[i];

        VBox card = new VBox(10);
        card.setPadding(new Insets(20));

        card.setStyle(
            "-fx-background-color: white;"
            + "-fx-background-radius: 12;"
            + "-fx-border-color: #DDD6FE;"
            + "-fx-border-radius: 12;"
        );

        Label rankLabel = new Label("MATCH #" + rank);

        rankLabel.setStyle(
            "-fx-text-fill: " + PURPLE + ";"
            + "-fx-font-weight: bold;"
        );

        Label eventName = new Label(recommendation.getName());
        eventName.setWrapText(true);
        eventName.setFont(Font.font("Arial", 18));

        eventName.setStyle(
            "-fx-text-fill: " + DARK_PURPLE + ";"
            + "-fx-font-weight: bold;"
        );

        Label percentage = new Label(
            recommendation.getMatchPercentage() + "% Match"
        );

        percentage.setStyle(
            "-fx-text-fill: #15803D;"
            + "-fx-font-weight: bold;"
            + "-fx-font-size: 15px;"
        );

        Label category = new Label(
            "Category: " + recommendation.getCategory()
        );

        Label date = new Label(
            "Date: " + recommendation.getDate()
        );

        Label venue = new Label(
            "Venue: " + recommendation.getVenue()
        );

        Label reason = new Label(recommendation.getReason());
        reason.setWrapText(true);
        reason.setStyle("-fx-text-fill: #6B7280;");

        card.getChildren().addAll(
            rankLabel,
            eventName,
            percentage,
            category,
            date,
            venue,
            reason
        );

        resultsBox.getChildren().add(card);
        rank++;
    }
}

    private void showAlert(
        Alert.AlertType type,
        String title,
        String message
    ) {

        Alert alert = new Alert(type);
        alert.setTitle("UMnify SmartMatch");
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public Parent getView() {
        return root;
    }

    public void setOnBackToDashboard(Runnable action) {
        onBackToDashboard = action;
    }
}