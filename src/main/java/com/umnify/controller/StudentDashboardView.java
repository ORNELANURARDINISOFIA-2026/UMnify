package com.umnify.controller;

import com.umnify.model.User;
import com.umnify.service.SmartMatchService;
import com.umnify.service.ApplicationManager;
import com.umnify.model.Application;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.function.Consumer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class StudentDashboardView {

    private VBox root;
    private User currentUser;
    private Consumer<String> onNavigate;
    private Runnable onLogout;
    private Runnable onAccountInformation;

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern(
                    "dd MMMM yyyy",
                    Locale.ENGLISH
            );

    public StudentDashboardView(User user) {
        this.currentUser = user;
        root = new VBox();
        buildDashboard();
    }

    // =====================================
    // BUILD DASHBOARD
    // =====================================

    private void buildDashboard() {

        HBox mainLayout = new HBox();
        mainLayout.setPrefSize(1100, 750);

        // =================================
        // SIDEBAR
        // =================================

        VBox sidebar = new VBox(25);

        sidebar.setPadding(new Insets(30, 20, 30, 20));
        sidebar.setPrefWidth(230);
        sidebar.setMinWidth(210);

        sidebar.setStyle(
                "-fx-background-color: #6D28D9;"
        );

        Image logoImage = new Image(
                getClass().getResourceAsStream(
                        "/images/umnify-logo.jpeg"
                )
        );

        ImageView logo = new ImageView(logoImage);
        logo.setFitWidth(65);
        logo.setFitHeight(65);
        logo.setPreserveRatio(true);

        Label brandName = new Label("UMnify");
        brandName.setFont(Font.font("Arial", 28));
        brandName.setStyle(
                "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
        );

        Label tagline = new Label(
                "Connect. Discover. Unify."
        );

        tagline.setStyle("-fx-text-fill: #EDE9FE;");

        // SIDEBAR BUTTONS

        Button dashboardBtn =
                createMenuButton("Dashboard");

        Button discoverBtn =
                createMenuButton("Discover Events");

        Button smartMatchBtn =
                createMenuButton("SmartMatch");

        Button assistantBtn =
                createMenuButton("AI Assistant");

        Button activitiesBtn =
                createMenuButton("My Activities");

        Button organiserPortalBtn =
                createMenuButton("Switch to Organiser Portal");

        // NAVIGATION ACTIONS

        dashboardBtn.setOnAction(
                e -> navigate("DASHBOARD")
        );

        discoverBtn.setOnAction(
                e -> navigate("DISCOVER")
        );

        // NEW SMARTMATCH NAVIGATION

        smartMatchBtn.setOnAction(
                e -> navigate("SMARTMATCH")
        );

        assistantBtn.setOnAction(
                e -> navigate("AI_ASSISTANT")
        );

        activitiesBtn.setOnAction(
                e -> navigate("MY_ACTIVITIES")
        );

        // DASHBOARD BUTTON STYLE

        dashboardBtn.setStyle(
                "-fx-background-color: #8B5CF6;"
                + "-fx-text-fill: white;"
                + "-fx-font-size: 14px;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 12px;"
                + "-fx-background-radius: 8px;"
        );

        Region sidebarSpacer = new Region();

        VBox.setVgrow(sidebarSpacer, Priority.ALWAYS);

        Label studentLabel = new Label("Student Portal");

        studentLabel.setStyle(
                "-fx-text-fill: #DDD6FE;"
        );

        // ADD BUTTONS TO SIDEBAR

        sidebar.getChildren().addAll(
                logo,
                brandName,
                tagline,
                new Separator(),
                dashboardBtn,
                discoverBtn,
                smartMatchBtn,
                assistantBtn,
                activitiesBtn,
                sidebarSpacer,
                studentLabel
        );

        // =================================
        // MAIN CONTENT
        // =================================

        VBox content = new VBox(25);

        content.setPadding(new Insets(30));

        content.setStyle(
                "-fx-background-color: #F5F3FF;"
        );

        // =================================
        // TOP BAR
        // =================================

        HBox topBar = new HBox();

        topBar.setAlignment(Pos.CENTER_RIGHT);

        MenuButton accountMenu = new MenuButton(
                currentUser.getFullName()
        );

        MenuItem logoutItem = new MenuItem("Logout");

        MenuItem accountItem =
                new MenuItem("Account Information");

        accountMenu.getItems().addAll(
                accountItem,
                logoutItem
        );

        accountItem.setOnAction(e -> {
            if (onAccountInformation != null) {
                onAccountInformation.run();
            } else {
                showAccountInformation();
            }
        });

        logoutItem.setOnAction(
                e -> confirmLogout()
        );

        topBar.getChildren().add(accountMenu);

        // =================================
        // WELCOME SECTION
        // =================================

        Label welcome = new Label(
        currentUser.getDashboardWelcomeMessage()
);
        
        welcome.setFont(Font.font("Arial", 26));

        welcome.setStyle(
                "-fx-text-fill: #4C1D95;"
                + "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Discover what's happening around your campus."
        );

        subtitle.setStyle(
                "-fx-text-fill: #6B7280;"
        );

        // =================================
        // STATISTICS
        // =================================

        Label statisticsTitle =
                new Label("Your Overview");

        statisticsTitle.setFont(Font.font("Arial", 20));

        statisticsTitle.setStyle(
                "-fx-text-fill: #4C1D95;"
                + "-fx-font-weight: bold;"
        );

        HBox statistics = new HBox(15);

        statistics.setAlignment(Pos.CENTER);

        int joinedCount = 0;
        int upcomingCount = 0;
        int pendingCount = 0;
        int attendedCount = 0;

        Application[] studentApplications =
        ApplicationManager.getApplicationsByStudentArray(
                currentUser.getMatrixNumber()
        );

for (int i = 0; i < studentApplications.length; i++) {

    var application = studentApplications[i];

            String status = application.getStatus();

            if (status == null) {
                continue;
            }

            if (status.equalsIgnoreCase("Selected")) {

                joinedCount++;

                try {

                    LocalDate eventDate = LocalDate.parse(
                            application.getEventDate(),
                            dateFormatter
                    );

                    if (!eventDate.isBefore(LocalDate.now())) {
                        upcomingCount++;
                    }

                } catch (Exception ex) {

                    System.out.println(
                            "Invalid event date: "
                            + application.getEventDate()
                    );
                }

            } else if (status.equalsIgnoreCase("Pending")) {

                pendingCount++;

            } else if (status.equalsIgnoreCase("Completed")) {

                attendedCount++;
            }
        }

        // STATISTICS CARDS

        VBox joinedCard = createStatCard(
                String.format("%02d", joinedCount),
                "Joined"
        );

        VBox upcomingCard = createStatCard(
                String.format("%02d", upcomingCount),
                "Upcoming"
        );

        VBox pendingCard = createStatCard(
                String.format("%02d", pendingCount),
                "Pending"
        );

        VBox attendedCard = createStatCard(
                String.format("%02d", attendedCount),
                "Attended"
        );

        HBox.setHgrow(joinedCard, Priority.ALWAYS);
        HBox.setHgrow(upcomingCard, Priority.ALWAYS);
        HBox.setHgrow(pendingCard, Priority.ALWAYS);
        HBox.setHgrow(attendedCard, Priority.ALWAYS);

        statistics.getChildren().addAll(
                joinedCard,
                upcomingCard,
                pendingCard,
                attendedCard
        );

        // =================================
        // SMARTMATCH RECOMMENDATIONS
        // =================================

        Label recommendationTitle =
                new Label("Recommended for You");

        recommendationTitle.setFont(Font.font("Arial", 20));

        recommendationTitle.setStyle(
                "-fx-text-fill: #4C1D95;"
                + "-fx-font-weight: bold;"
        );

        Label recommendationSubtitle = new Label(
                "Based on your latest SmartMatch preferences."
        );

        recommendationSubtitle.setStyle(
                "-fx-text-fill: #6B7280;"
        );

        VBox recommendationList = new VBox(15);

        String[] preferences =
                SmartMatchService.loadPreferences(
                        currentUser.getMatrixNumber()
                );

        if (preferences != null && preferences.length == 6) {

            SmartMatchService.Recommendation[] recommendations =
        SmartMatchService.getRecommendations(
                preferences[1],
                preferences[2],
                preferences[3],
                preferences[4],
                preferences[5]
        );

for (int i = 0; i < Math.min(2, recommendations.length); i++) {

    SmartMatchService.Recommendation recommendation =
            recommendations[i];

    recommendationList.getChildren().add(
            createEventCard(
                    recommendation.getName(),
                    recommendation.getCategory(),
                    recommendation.getMatchPercentage()
                            + "% Match"
            )
    );
}

        } else {

            Label noPreferences = new Label(
                    "You haven't completed SmartMatch yet."
            );

            noPreferences.setStyle(
                    "-fx-text-fill: #6B7280;"
                    + "-fx-font-size: 13px;"
            );

            Button completeSmartMatch =
                    new Button("Find My Matches");

            styleActionButton(completeSmartMatch);

            completeSmartMatch.setOnAction(
                    e -> navigate("SMARTMATCH")
            );

            recommendationList.getChildren().addAll(
                    noPreferences,
                    completeSmartMatch
            );
        }

        // =================================
        // QUICK ACTIONS
        // =================================

        Label quickActionTitle =
                new Label("Quick Actions");

        quickActionTitle.setFont(Font.font("Arial", 20));

        quickActionTitle.setStyle(
                "-fx-text-fill: #4C1D95;"
                + "-fx-font-weight: bold;"
        );

        HBox quickActions = new HBox(15);

        Button exploreButton =
                new Button("Explore Events");

        Button aiButton =
                new Button("Ask Campus AI");

        styleActionButton(exploreButton);
        styleActionButton(aiButton);

        exploreButton.setOnAction(
                e -> navigate("DISCOVER")
        );

        aiButton.setOnAction(
                e -> navigate("AI_ASSISTANT")
        );

        quickActions.getChildren().addAll(
                exploreButton,
                aiButton
        );

        // =================================
        // ADD CONTENT
        // =================================

        content.getChildren().addAll(
                topBar,
                welcome,
                subtitle,
                statisticsTitle,
                statistics,
                recommendationTitle,
                recommendationSubtitle,
                recommendationList,
                quickActionTitle,
                quickActions
        );

        // =================================
        // SCROLL PANE
        // =================================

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
                "-fx-background: #F5F3FF;"
                + "-fx-background-color: #F5F3FF;"
        );

        HBox.setHgrow(scrollPane, Priority.ALWAYS);

        mainLayout.getChildren().addAll(
                sidebar,
                scrollPane
        );

        root.getChildren().setAll(mainLayout);
    }

    // =====================================
    // NAVIGATION
    // =====================================

    private void navigate(String destination) {

        if (onNavigate != null) {
            onNavigate.accept(destination);
        }
    }

    // =====================================
    // LOGOUT
    // =====================================

    private void confirmLogout() {

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Logout");

        confirmation.setHeaderText("Are you sure?");

        confirmation.setContentText(
                "Do you want to log out of UMnify?"
        );

        confirmation.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                if (onLogout != null) {
                    onLogout.run();
                }
            }
        });
    }

    // =====================================
    // MENU BUTTON DESIGN
    // =====================================

    private Button createMenuButton(String text) {

        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);

        button.setAlignment(Pos.CENTER_LEFT);

        button.setStyle(
                "-fx-background-color: transparent;"
                + "-fx-text-fill: white;"
                + "-fx-font-size: 14px;"
                + "-fx-padding: 12px;"
                + "-fx-background-radius: 8px;"
        );

        return button;
    }

    // =====================================
    // STATISTICS CARD
    // =====================================

    private VBox createStatCard(
            String number,
            String description) {

        VBox card = new VBox(10);

        card.setPadding(new Insets(18));

        card.setMinHeight(100);

        card.setAlignment(Pos.CENTER_LEFT);

        card.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 12px;"
                + "-fx-border-color: #DDD6FE;"
                + "-fx-border-radius: 12px;"
        );

        Label value = new Label(number);

        value.setFont(Font.font("Arial", 28));

        value.setStyle(
                "-fx-text-fill: #6D28D9;"
                + "-fx-font-weight: bold;"
        );

        Label label = new Label(description);

        label.setStyle(
                "-fx-text-fill: #6B7280;"
                + "-fx-font-size: 13px;"
        );

        card.getChildren().addAll(value, label);

        return card;
    }

    // =====================================
    // RECOMMENDED EVENT CARD
    // =====================================

    private VBox createEventCard(
            String eventName,
            String category,
            String match) {

        VBox card = new VBox(8);

        card.setPadding(new Insets(18));

        card.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 12px;"
                + "-fx-border-color: #DDD6FE;"
                + "-fx-border-radius: 12px;"
        );

        Label name = new Label(eventName);

        name.setFont(Font.font("Arial", 16));

        name.setStyle(
                "-fx-text-fill: #4C1D95;"
                + "-fx-font-weight: bold;"
        );

        name.setWrapText(true);

        Label categoryLabel = new Label(category);

        categoryLabel.setStyle(
                "-fx-text-fill: #6B7280;"
        );

        Label matchLabel = new Label(match);

        matchLabel.setStyle(
                "-fx-text-fill: #6D28D9;"
                + "-fx-font-weight: bold;"
        );

        card.getChildren().addAll(
                name,
                categoryLabel,
                matchLabel
        );

        return card;
    }

    // =====================================
    // ACTION BUTTON DESIGN
    // =====================================

    private void styleActionButton(Button button) {

        button.setStyle(
                "-fx-background-color: #6D28D9;"
                + "-fx-text-fill: white;"
                + "-fx-font-size: 13px;"
                + "-fx-padding: 12px 20px;"
                + "-fx-background-radius: 8px;"
        );
    }

    // =====================================
    // ACCOUNT INFORMATION
    // =====================================

    private void showAccountInformation() {

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.setTitle("Account Information");

        alert.setHeaderText("My UMnify Account");

        alert.setContentText(
                "Full Name: " + currentUser.getFullName()
                + "\nMatrix Number: " + currentUser.getMatrixNumber()
                + "\nFaculty: " + currentUser.getFaculty()
                + "\nCourse: " + currentUser.getCourse()
                + "\nAccount Type: " + currentUser.getAccountType()
        );

        alert.showAndWait();
    }

    // =====================================
    // CALLBACK METHODS
    // =====================================

    public void setOnNavigate(Consumer<String> action) {
        this.onNavigate = action;
    }

    public void setOnLogout(Runnable action) {
        this.onLogout = action;
    }

    public void setOnAccountInformation(Runnable action) {
        this.onAccountInformation = action;
    }

    public Parent getView() {
        return root;
    }
}