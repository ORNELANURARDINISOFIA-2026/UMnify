package com.umnify.controller;

import com.umnify.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.control.ScrollPane;

public class AccountInformationView {

private BorderPane root;
private User currentUser;
private Runnable onBackToDashboard;

private final String PURPLE = "#6C3FC5";
private final String LIGHT_PURPLE = "#F3EEFF";

public AccountInformationView(User user) {
    this.currentUser = user;
    createView();
}

private void createView() {

    root = new BorderPane();
    root.setStyle("-fx-background-color: #F8F7FC;");

    // Header
    Label title = new Label("Account Information");
    title.setStyle(
        "-fx-font-size: 26px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: " + PURPLE + ";"
    );

    Label subtitle = new Label(
        "View your personal and university account details."
    );
    subtitle.setStyle(
        "-fx-font-size: 13px;" +
        "-fx-text-fill: #777777;"
    );

    Button backButton = new Button("← Back to Dashboard");
    backButton.setStyle(
        "-fx-background-color: " + LIGHT_PURPLE + ";" +
        "-fx-text-fill: " + PURPLE + ";" +
        "-fx-font-weight: bold;" +
        "-fx-background-radius: 10;" +
        "-fx-padding: 10 16;"
    );

    backButton.setOnAction(e -> {
        if (onBackToDashboard != null) {
            onBackToDashboard.run();
        }
    });

    HBox header = new HBox(backButton);
    header.setAlignment(Pos.CENTER_LEFT);
    header.setPadding(new Insets(20, 30, 10, 30));

    VBox heading = new VBox(8, title, subtitle);
    heading.setPadding(new Insets(20, 30, 20, 30));

    VBox topSection = new VBox(header, heading);
    root.setTop(topSection);

    // Account card
    VBox accountCard = new VBox(22);
    accountCard.setAlignment(Pos.TOP_CENTER);
    accountCard.setMaxWidth(650);
    accountCard.setPadding(new Insets(35));

    accountCard.setStyle(
        "-fx-background-color: white;" +
        "-fx-background-radius: 18;" +
        "-fx-border-color: #E8E2F5;" +
        "-fx-border-radius: 18;"
    );

    // Avatar
    Circle avatar = new Circle(38);
    avatar.setFill(Color.web(LIGHT_PURPLE));

    Label initial = new Label(
        currentUser.getFullName().substring(0, 1).toUpperCase()
    );
    initial.setStyle(
        "-fx-font-size: 28px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: " + PURPLE + ";"
    );

    VBox avatarBox = new VBox(avatar, initial);
    avatarBox.setAlignment(Pos.CENTER);
    avatarBox.setSpacing(-38);

    Label name = new Label(currentUser.getFullName());
    name.setStyle(
        "-fx-font-size: 21px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #292333;"
    );

    Label role = new Label(currentUser.getAccountType());
    role.setStyle(
        "-fx-background-color: " + LIGHT_PURPLE + ";" +
        "-fx-text-fill: " + PURPLE + ";" +
        "-fx-background-radius: 20;" +
        "-fx-padding: 6 16;" +
        "-fx-font-weight: bold;"
    );

    VBox profileHeader = new VBox(12, avatarBox, name, role);
    profileHeader.setAlignment(Pos.CENTER);

    // Information fields
    VBox details = new VBox(18);

    details.getChildren().addAll(
        createInfoRow("Full Name", currentUser.getFullName()),
        createInfoRow("Matrix Number", currentUser.getMatrixNumber()),
        createInfoRow("Faculty", currentUser.getFaculty()),
        createInfoRow("Course", currentUser.getCourse()),
        createInfoRow("Account Type", currentUser.getAccountType())
    );

    accountCard.getChildren().addAll(profileHeader, details);

    VBox centerContainer = new VBox(accountCard);
    centerContainer.setAlignment(Pos.TOP_CENTER);
    centerContainer.setPadding(new Insets(20, 30, 40, 30));

    ScrollPane scrollPane = new ScrollPane(centerContainer);
    scrollPane.setFitToWidth(true);
    scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

    scrollPane.setStyle(
        "-fx-background-color: transparent;" +
        "-fx-background: #F8F7FC;"
    );

    root.setCenter(scrollPane);
}
private HBox createInfoRow(String labelText, String valueText) {

    VBox textBox = new VBox(6);

    Label label = new Label(labelText);
    label.setStyle(
        "-fx-font-size: 12px;" +
        "-fx-text-fill: #888888;"
    );

    Label value = new Label(valueText);
    value.setStyle(
        "-fx-font-size: 15px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #292333;"
    );

    textBox.getChildren().addAll(label, value);

    HBox row = new HBox(textBox);
    row.setAlignment(Pos.CENTER_LEFT);
    row.setPadding(new Insets(12, 15, 12, 15));
    row.setStyle(
        "-fx-background-color: #FAF9FD;" +
        "-fx-background-radius: 10;"
    );

    return row;
}

public Parent getView() {
    return root;
}

public void setOnBackToDashboard(Runnable action) {
    this.onBackToDashboard = action;
}
}