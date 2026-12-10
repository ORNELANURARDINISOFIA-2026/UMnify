package com.umnify.controller;

import com.umnify.model.User;
import com.umnify.model.Event;
import com.umnify.service.EventManager;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Priority;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.function.Consumer;

public class OrganiserDashboardView {

    private VBox root;
    private User currentUser;

    private Consumer<String> onNavigate;
    private Runnable onLogout;
    private Runnable onAccountInformation;
    private Runnable onSwitchToStudent;

    public OrganiserDashboardView(User user) {
        this.currentUser = user;
        root = new VBox();
        buildDashboard();
    }

    private void buildDashboard() {

        HBox mainLayout = new HBox();
        mainLayout.setPrefSize(1100, 750);

        // SIDEBAR
        VBox sidebar = new VBox(25);
        sidebar.setPadding(new Insets(30, 20, 30, 20));
        sidebar.setPrefWidth(230);
        sidebar.setMinWidth(210);
        sidebar.setStyle("-fx-background-color: #6D28D9;");

        Image logoImage = new Image(
    getClass().getResourceAsStream("/images/umnify-logo.jpeg")
);

ImageView logo = new ImageView(logoImage);
logo.setFitWidth(65);
logo.setFitHeight(65);
logo.setPreserveRatio(true);

Label brandName = new Label("UMnify");
brandName.setFont(Font.font("Arial", 28));
brandName.setStyle(
    "-fx-text-fill: white;" +
    "-fx-font-weight: bold;"
);

        Label tagline = new Label("Connect. Discover. Unify.");
        tagline.setStyle("-fx-text-fill: #EDE9FE;");

        Button dashboardBtn = createMenuButton("Dashboard");
        Button manageBtn = createMenuButton("Manage Events");
        Button applicationsBtn = createMenuButton("Manage Applications");
        
        Button studentPortalBtn = createMenuButton("Switch to Student Portal");

studentPortalBtn.setOnAction(e -> {
    if (onSwitchToStudent != null) {
        onSwitchToStudent.run();
    }
});

        dashboardBtn.setStyle(
            "-fx-background-color: #8B5CF6;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12px;" +
            "-fx-background-radius: 8px;"
        );

        dashboardBtn.setOnAction(e -> {
            if (onNavigate != null) {
                onNavigate.accept("DASHBOARD");
            }
        });

        manageBtn.setOnAction(e -> {
            if (onNavigate != null) {
                onNavigate.accept("MANAGE_EVENTS");
            }
        });

        applicationsBtn.setOnAction(e -> {
            if (onNavigate != null) {
                onNavigate.accept("MANAGE_APPLICATIONS");
            }
        });
        
        // MAIN CONTENT
        VBox content = new VBox(25);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #F5F3FF;");

        HBox.setHgrow(content, Priority.ALWAYS);

        // TOP BAR
        HBox topBar = new HBox();
        topBar.setAlignment(Pos.CENTER_RIGHT);

        MenuButton accountMenu =
            new MenuButton(currentUser.getFullName());

        MenuItem accountItem =
            new MenuItem("Account Information");

        MenuItem logoutItem =
            new MenuItem("Logout");

        accountMenu.getItems().addAll(
            accountItem,
            logoutItem
        );

        accountItem.setOnAction(e -> {
            if (onAccountInformation != null) {
                onAccountInformation.run();
            }
        });

        logoutItem.setOnAction(e -> {

            Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
            );

            confirmation.setTitle("Logout");
            confirmation.setHeaderText("Are you sure?");
            confirmation.setContentText(
                "Do you want to log out of UMnify?"
            );

            confirmation.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK && onLogout != null) {
                    onLogout.run();
                }
            });
        });

        topBar.getChildren().add(accountMenu);

        // WELCOME
        Label welcome = new Label(
            currentUser.getDashboardWelcomeMessage()
        );

        welcome.setFont(Font.font("Arial", 26));
        welcome.setStyle(
            "-fx-text-fill: #4C1D95;" +
            "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
            "Manage your events and connect with students."
        );

        subtitle.setStyle("-fx-text-fill: #6B7280;");

        // LOAD ORGANISER EVENTS USING PLAIN ARRAYS

        Event[] allEvents = EventManager.getAllEventsArray();

        int totalCreated = 0;
        int upcoming = 0;

        VBox eventList = new VBox(12);

        for (int i = 0; i < allEvents.length; i++) {

            Event event = allEvents[i];

            if (event.getOrganiserMatrixNumber().equalsIgnoreCase(
                    currentUser.getMatrixNumber())) {

                totalCreated++;

                if (event.getStatus() != null
                        && event.getStatus().equalsIgnoreCase("Upcoming")) {
                    upcoming++;
                }

                Label eventName = new Label(event.getEventName());
                eventName.setStyle(
                    "-fx-font-size: 15px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: #4C1D95;"
                );

                Label eventInfo = new Label(
                    event.getDate() + "  |  " +
                    event.getStatus()
                );

                eventInfo.setStyle("-fx-text-fill: #6B7280;");

                VBox eventCard = new VBox(8);
                eventCard.setPadding(new Insets(15));
                eventCard.setStyle(
                    "-fx-background-color: white;" +
                    "-fx-background-radius: 12px;" +
                    "-fx-border-color: #DDD6FE;" +
                    "-fx-border-radius: 12px;"
                );

                eventCard.getChildren().addAll(
                    eventName,
                    eventInfo
                );

                eventList.getChildren().add(eventCard);
            }
        }

        if (eventList.getChildren().isEmpty()) {

            Label emptyMessage = new Label(
                "You haven't created any events yet."
            );

            emptyMessage.setStyle(
                "-fx-text-fill: #6B7280;" +
                "-fx-font-size: 14px;"
            );

            eventList.getChildren().add(emptyMessage);
        }

        // STATISTICS
        Label overviewTitle = new Label("Your Overview");
        overviewTitle.setFont(Font.font("Arial", 20));
        overviewTitle.setStyle(
            "-fx-text-fill: #4C1D95;" +
            "-fx-font-weight: bold;"
        );

        HBox statistics = new HBox(20);

        VBox totalCard = createStatCard(
            String.valueOf(totalCreated),
            "Total Created"
        );

        VBox upcomingCard = createStatCard(
            String.valueOf(upcoming),
            "Upcoming"
        );

        HBox.setHgrow(totalCard, Priority.ALWAYS);
        HBox.setHgrow(upcomingCard, Priority.ALWAYS);

        statistics.getChildren().addAll(
            totalCard,
            upcomingCard
        );

        // MY EVENTS
        Label eventsTitle = new Label("My Events");
        eventsTitle.setFont(Font.font("Arial", 20));
        eventsTitle.setStyle(
            "-fx-text-fill: #4C1D95;" +
            "-fx-font-weight: bold;"
        );

        // CREATE EVENT BUTTON
        Button createEventBtn =
            new Button("+ Create New Event");

        createEventBtn.setStyle(
            "-fx-background-color: #6D28D9;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12px 20px;" +
            "-fx-background-radius: 8px;"
        );

        createEventBtn.setOnAction(e -> {
            if (onNavigate != null) {
                onNavigate.accept("CREATE_EVENT");
            }
        });

        HBox eventsHeader = new HBox();
        eventsHeader.setAlignment(Pos.CENTER_LEFT);
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        eventsHeader.getChildren().addAll(
            eventsTitle,
            headerSpacer,
            createEventBtn
        );

        content.getChildren().addAll(
            topBar,
            welcome,
            subtitle,
            overviewTitle,
            statistics,
            eventsHeader,
            eventList
        );

        sidebar.getChildren().addAll(
        logo,
        brandName,
        tagline,
        new Separator(),
        dashboardBtn,
        manageBtn,
        applicationsBtn,
        studentPortalBtn
        );
        
        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background: #F8F7FC; -fx-background-color: #F8F7FC;");

        HBox.setHgrow(scrollPane, Priority.ALWAYS);

        mainLayout.getChildren().addAll(sidebar, scrollPane);

            root.getChildren().add(mainLayout);
    }

    private Button createMenuButton(String text) {

        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);

        button.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-padding: 12px;" +
            "-fx-background-radius: 8px;"
        );

        return button;
    }

    private VBox createStatCard(String number, String title) {

        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12px;" +
            "-fx-border-color: #DDD6FE;" +
            "-fx-border-radius: 12px;"
        );

        Label numberLabel = new Label(number);
        numberLabel.setFont(Font.font("Arial", 28));
        numberLabel.setStyle(
            "-fx-text-fill: #6D28D9;" +
            "-fx-font-weight: bold;"
        );

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: #6B7280;");

        card.getChildren().addAll(
            numberLabel,
            titleLabel
        );

        return card;
    }

    public void setOnNavigate(Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;
    }

    public void setOnLogout(Runnable onLogout) {
        this.onLogout = onLogout;
    }

    public void setOnAccountInformation(
            Runnable onAccountInformation) {
        this.onAccountInformation = onAccountInformation;
    }

    public Parent getView() {
        return root;
    }
    
    public void setOnSwitchToStudent(Runnable action) {
    this.onSwitchToStudent = action;
}
}
