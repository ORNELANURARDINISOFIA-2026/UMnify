package com.umnify.controller;

import com.umnify.model.User;
import com.umnify.model.Event;
import com.umnify.service.OllamaService;
import com.umnify.service.EventManager;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Locale;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AIAssistantView {

    private BorderPane root;
    private VBox messagesBox;
    private TextField messageInput;
    private Button sendButton;
    private Runnable onBackToDashboard;

    public AIAssistantView(User user) {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F3FA;");

        // TOP BAR

        Image logoImage = new Image(
                getClass().getResourceAsStream(
                        "/images/umnify-logo.jpeg"
                )
        );

        ImageView logo = new ImageView(logoImage);
        logo.setFitWidth(45);
        logo.setFitHeight(45);
        logo.setPreserveRatio(true);

        Label title = new Label("UMnify AI Assistant");

        title.setStyle(
                "-fx-font-size: 22px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #29205C;"
        );

        Button backButton = new Button("← Back");

        backButton.setStyle(
                "-fx-background-color: #E9E4F5;" +
                "-fx-text-fill: #29205C;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 10 18;"
        );

        backButton.setOnAction(e -> {
            if (onBackToDashboard != null) {
                onBackToDashboard.run();
            }
        });

        HBox topBar = new HBox(
                15, backButton, logo, title
        );

        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(20));
        topBar.setStyle("-fx-background-color: white;");

        root.setTop(topBar);

        // CHAT AREA

        messagesBox = new VBox(15);
        messagesBox.setPadding(new Insets(20));

        ScrollPane scrollPane = new ScrollPane(messagesBox);
        scrollPane.setFitToWidth(true);

        scrollPane.setStyle(
                "-fx-background: #F5F3FA;" +
                "-fx-background-color: #F5F3FA;"
        );

        root.setCenter(scrollPane);

        addMessage(
                "Hello! I'm UMnify AI. 👋\n\n" +
                "I'm here to help you with university life, " +
                "campus activities and general questions. " +
                "What would you like to know?",
                false
        );

        // MESSAGE INPUT

        messageInput = new TextField();
        messageInput.setPromptText(
                "Ask UMnify AI something..."
        );

        messageInput.setStyle(
                "-fx-background-radius: 20;" +
                "-fx-padding: 12;" +
                "-fx-font-size: 14px;"
        );

        sendButton = new Button("Send");

        sendButton.setStyle(
                "-fx-background-color: #6650A4;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 20;" +
                "-fx-padding: 12 22;"
        );

        sendButton.setOnAction(e -> sendMessage());
        messageInput.setOnAction(e -> sendMessage());

        HBox inputBar = new HBox(
                10, messageInput, sendButton
        );

        inputBar.setAlignment(Pos.CENTER);
        inputBar.setPadding(new Insets(15));
        inputBar.setStyle("-fx-background-color: white;");

        HBox.setHgrow(messageInput, Priority.ALWAYS);

        root.setBottom(inputBar);
    }

    // =====================================
    // SEND MESSAGE
    // =====================================

    private void sendMessage() {

        String message = messageInput.getText().trim();

        if (message.isEmpty()) {
            return;
        }

        addMessage(message, true);

        messageInput.clear();
        sendButton.setDisable(true);
        messageInput.setDisable(true);

        Label loadingLabel =
                new Label("UMnify AI is thinking...");

        loadingLabel.setStyle(
                "-fx-text-fill: #6650A4;" +
                "-fx-font-style: italic;"
        );

        messagesBox.getChildren().add(loadingLabel);

        Task<String> aiTask = new Task<>() {

            @Override
            protected String call() throws Exception {

                // 1. Handle simple greetings

                String simpleReply = getSimpleReply(message);

                if (simpleReply != null) {
                    return simpleReply;
                }

                // 2. Search for a specific event

                String eventAnswer =
                        getSpecificEventAnswer(message);

                if (eventAnswer != null) {
                    return eventAnswer;
                }

                // 3. Detect category

                String category = detectCategory(message);

                // 4. Check whether the question is about
                // finding or discovering events

                if (isEventSearchQuestion(message)) {

                    Event[] relevantEvents =
                            getRelevantEvents(category);

                    return buildEventListAnswer(
                            relevantEvents,
                            category
                    );
                }

                // 5. General questions use Ollama

                return OllamaService.ask(message);
            }
        };

        // SUCCESS

        aiTask.setOnSucceeded(e -> {

            messagesBox.getChildren().remove(loadingLabel);

            String response = aiTask.getValue();

            addMessage(
                    response == null || response.isBlank()
                            ? "Sorry, I couldn't generate a response."
                            : response,
                    false
            );

            sendButton.setDisable(false);
            messageInput.setDisable(false);
            messageInput.requestFocus();
        });

        // ERROR HANDLING

        aiTask.setOnFailed(e -> {

            messagesBox.getChildren().remove(loadingLabel);

            Throwable error = aiTask.getException();

            if (error != null) {
                error.printStackTrace();
            }

            addMessage(
                    "Sorry! I couldn't connect to the AI service. " +
                    "Please make sure Ollama is running on your laptop.",
                    false
            );

            sendButton.setDisable(false);
            messageInput.setDisable(false);
            messageInput.requestFocus();
        });

        Thread aiThread = new Thread(aiTask);
        aiThread.setDaemon(true);
        aiThread.start();
    }

    // =====================================
    // SIMPLE REPLIES
    // =====================================

    private String getSimpleReply(String message) {

        String q = message.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z\\s]", "")
                .trim();

        if (q.equals("thank you") ||
                q.equals("thanks") ||
                q.equals("thankyou") ||
                q.equals("thank u") ||
                q.equals("tq") ||
                q.equals("terima kasih")) {

            return "You're welcome! Happy to help 😊";
        }

        if (q.equals("hello") ||
                q.equals("hi") ||
                q.equals("hey")) {

            return "Hello! How can I help you today? 😊";
        }

        if (q.equals("good morning")) {
            return "Good morning! How can I help you today? 😊";
        }

        if (q.equals("good afternoon")) {
            return "Good afternoon! How can I help you today? 😊";
        }

        if (q.equals("good evening")) {
            return "Good evening! How can I help you today? 😊";
        }

        return null;
    }

    // =====================================
    // DETECT EVENT CATEGORY
    // =====================================

    private String detectCategory(String message) {

        String q = message.toLowerCase(Locale.ROOT);

        // Volunteering & Community

        if (q.contains("volunteer") ||
                q.contains("community") ||
                q.contains("charity") ||
                q.contains("clean up") ||
                q.contains("clean-up") ||
                q.contains("cleanup") ||
                q.contains("social service")) {

            return "Volunteering & Community";
        }

        // Sports & Fitness

        if (q.contains("sport") ||
                q.contains("fitness") ||
                q.contains("exercise") ||
                q.contains("workout") ||
                q.contains("football") ||
                q.contains("badminton") ||
                q.contains("basketball")) {

            return "Sports & Fitness";
        }

        // Technology & Coding

        if (q.contains("technology") ||
                q.contains("tech") ||
                q.contains("coding") ||
                q.contains("programming") ||
                q.contains("computer") ||
                q.contains("data science") ||
                q.contains("artificial intelligence") ||
                q.contains("hackathon")) {

            return "Technology & Coding";
        }

        // Arts & Culture

        if (q.contains("art") ||
                q.contains("culture") ||
                q.contains("cultural") ||
                q.contains("music") ||
                q.contains("dance") ||
                q.contains("performance") ||
                q.contains("festival")) {

            return "Arts & Culture";
        }

        // Academic & Career

        if (q.contains("academic") ||
                q.contains("career") ||
                q.contains("internship") ||
                q.contains("job") ||
                q.contains("professional") ||
                q.contains("resume") ||
                q.contains("workshop")) {

            return "Academic & Career";
        }

        return null;
    }

    // =====================================
    // DETECT EVENT SEARCH INTENT
    // =====================================

    private boolean isEventSearchQuestion(String message) {

        String q = message.toLowerCase(Locale.ROOT);

        return q.contains("event")
                || q.contains("events")
                || q.contains("activity")
                || q.contains("activities")
                || q.contains("suggest")
                || q.contains("recommend")
                || q.contains("show me")
                || q.contains("find me")
                || q.contains("list")
                || q.contains("upcoming")
                || q.contains("available");
    }

    // =====================================
    // SPECIFIC EVENT SEARCH
    // =====================================

    private String getSpecificEventAnswer(String question) {

        String q = question.toLowerCase(Locale.ROOT);

        Event[] events = EventManager.getAllEventsArray();

        for (int i = 0; i < events.length; i++) {

            Event event = events[i];

            if (event == null || event.getEventName() == null) {
                continue;
            }

            String eventName =
                    event.getEventName().toLowerCase(Locale.ROOT);

            if (q.contains(eventName)) {

                if ("Cancelled".equalsIgnoreCase(event.getStatus())) {
                    return "This event has been cancelled.";
                }

                return "Here are the details for "
                        + event.getEventName() + ":\n\n"
                        + "Category: " + event.getCategory() + "\n"
                        + "Date: " + event.getDate() + "\n"
                        + "Time: " + event.getStartTime()
                        + " - " + event.getEndTime() + "\n"
                        + "Venue: " + event.getVenue() + "\n\n"
                        + "Visit Discover Events to view registration details.";
            }
        }

        return null;
    }

    // =====================================
    // FILTER ACTUAL UMNIFY EVENTS
    // =====================================

    private Event[] getRelevantEvents(String category) {

        Event[] allEvents = EventManager.getAllEventsArray();

        int count = 0;

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern(
                        "dd MMMM yyyy hh:mm a",
                        Locale.ENGLISH
                );

        // First pass: count matching events

        for (int i = 0; i < allEvents.length; i++) {

            Event event = allEvents[i];

            if (event == null) {
                continue;
            }

            if (!"Upcoming".equalsIgnoreCase(event.getStatus())) {
                continue;
            }

            try {

                LocalDateTime eventDateTime =
                        LocalDateTime.parse(
                                event.getDate() + " " + event.getStartTime(),
                                formatter
                        );

                if (!eventDateTime.isAfter(LocalDateTime.now())) {
                    continue;
                }

            } catch (Exception e) {

                System.out.println(
                        "Unable to read event date: "
                        + event.getEventName()
                );

                continue;
            }

            if (isCategoryMatch(event, category)) {
                count++;
            }
        }

        // Create exact-sized array

        Event[] filteredEvents = new Event[count];

        // Second pass: store matching events

        int index = 0;

        for (int i = 0; i < allEvents.length; i++) {

            Event event = allEvents[i];

            if (event == null ||
                    !"Upcoming".equalsIgnoreCase(event.getStatus())) {
                continue;
            }

            try {

                LocalDateTime eventDateTime =
                        LocalDateTime.parse(
                                event.getDate() + " " + event.getStartTime(),
                                formatter
                        );

                if (!eventDateTime.isAfter(LocalDateTime.now())) {
                    continue;
                }

            } catch (Exception e) {
                continue;
            }

            if (isCategoryMatch(event, category)) {
                filteredEvents[index] = event;
                index++;
            }
        }

        return filteredEvents;
    }

    // =====================================
    // CHECK CATEGORY MATCH
    // =====================================

    private boolean isCategoryMatch(
            Event event,
            String category) {

        // No category means return all upcoming events

        if (category == null) {
            return true;
        }

        String eventCategory =
                event.getCategory() == null
                        ? ""
                        : event.getCategory().toLowerCase(Locale.ROOT);

        if (category.equals("Volunteering & Community")) {

            return eventCategory.contains("volunteer")
                    || eventCategory.contains("community");
        }

        if (category.equals("Sports & Fitness")) {

            return eventCategory.contains("sport")
                    || eventCategory.contains("fitness");
        }

        if (category.equals("Technology & Coding")) {

            return eventCategory.contains("technology")
                    || eventCategory.contains("coding");
        }

        if (category.equals("Arts & Culture")) {

            return eventCategory.contains("art")
                    || eventCategory.contains("culture");
        }

        if (category.equals("Academic & Career")) {

            return eventCategory.contains("academic")
                    || eventCategory.contains("career");
        }

        return false;
    }

    // =====================================
    // BUILD VERIFIED EVENT RECOMMENDATIONS
    // =====================================

    private String buildEventListAnswer(
            Event[] events,
            String category) {

        String categoryName = category == null
                ? "campus"
                : category;

        if (events == null || events.length == 0) {

            return "There are currently no upcoming "
                    + categoryName + " events listed "
                    + "in the UMnify database. "
                    + "Please check Discover Events for updates.";
        }

        StringBuilder answer = new StringBuilder();

        answer.append("Here are the upcoming ");

        if (category != null) {
            answer.append(category).append(" ");
        }

        answer.append("events listed in UMnify:\n\n");

        for (int i = 0; i < events.length; i++) {

            Event event = events[i];

            answer.append(i + 1)
                    .append(". ")
                    .append(event.getEventName())
                    .append("\n")
                    .append("   Category: ")
                    .append(event.getCategory())
                    .append("\n")
                    .append("   Date: ")
                    .append(event.getDate())
                    .append("\n")
                    .append("   Time: ")
                    .append(event.getStartTime())
                    .append(" - ")
                    .append(event.getEndTime())
                    .append("\n")
                    .append("   Venue: ")
                    .append(event.getVenue())
                    .append("\n\n");
        }

        answer.append(
                "Visit Discover Events to view more details "
                + "and registration information."
        );

        return answer.toString();
    }

    // =====================================
    // DISPLAY MESSAGE
    // =====================================

    private void addMessage(
            String message,
            boolean isUser) {

        Label messageLabel = new Label(message);

        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(480);
        messageLabel.setPadding(new Insets(12));

        if (isUser) {

            messageLabel.setStyle(
                    "-fx-background-color: #6650A4;" +
                    "-fx-text-fill: white;" +
                    "-fx-background-radius: 15;" +
                    "-fx-font-size: 14px;"
            );

        } else {

            messageLabel.setStyle(
                    "-fx-background-color: white;" +
                    "-fx-text-fill: #29205C;" +
                    "-fx-background-radius: 15;" +
                    "-fx-font-size: 14px;"
            );
        }

        HBox messageRow = new HBox(messageLabel);

        messageRow.setAlignment(
                isUser
                        ? Pos.CENTER_RIGHT
                        : Pos.CENTER_LEFT
        );

        messagesBox.getChildren().add(messageRow);
    }

    // =====================================
    // GET VIEW
    // =====================================

    public Parent getView() {
        return root;
    }

    // =====================================
    // BACK TO DASHBOARD
    // =====================================

    public void setOnBackToDashboard(Runnable callback) {
        this.onBackToDashboard = callback;
    }
}