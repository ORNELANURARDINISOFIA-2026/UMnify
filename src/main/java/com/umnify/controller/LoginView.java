package com.umnify.controller;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import com.umnify.model.User;
import com.umnify.service.UserManager;

import java.io.IOException;
import java.util.function.Consumer;

public class LoginView {

    private VBox root;
    private Runnable onCreateAccount;
    private Runnable onForgotPassword;
    private Consumer<User> onLoginSuccess;

    private final UserManager userManager = new UserManager();

    public void setOnLoginSuccess(Consumer<User> action) {
        this.onLoginSuccess = action;
    }

    public LoginView() {

        root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #F5F3FF;");

        Image logoImage = new Image(
            getClass().getResource(
                "/images/umnify-logo.jpeg"
            ).toExternalForm()
        );

        ImageView logo = new ImageView(logoImage);
        logo.setFitWidth(120);
        logo.setFitHeight(120);
        logo.setPreserveRatio(true);

        Label brandName = new Label("UMnify");
        brandName.setFont(
            Font.font("Arial", FontWeight.BOLD, 34)
        );
        brandName.setTextFill(Color.web("#49358F"));

        Label tagline = new Label("Connect. Discover. Unify.");
        tagline.setFont(Font.font("Arial", 14));
        tagline.setTextFill(Color.web("#666666"));

        VBox card = new VBox(15);
        card.setPadding(new Insets(30));
        card.setMaxWidth(400);
        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 18px;"
        );

        Label heading = new Label("Welcome Back!");
        heading.setFont(
            Font.font("Arial", FontWeight.BOLD, 25)
        );

        Label subtitle = new Label(
            "Sign in to explore your campus community"
        );

        TextField matrixField = new TextField();
        matrixField.setPromptText("Enter your Matrix Number");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");

        TextField visiblePassword = new TextField();
        visiblePassword.setPromptText("Enter your password");
        visiblePassword.setManaged(false);
        visiblePassword.setVisible(false);

        visiblePassword.textProperty().bindBidirectional(
            passwordField.textProperty()
        );

        Button togglePassword = new Button("👁");

        togglePassword.setOnAction(e -> {

            boolean show = !visiblePassword.isVisible();

            visiblePassword.setVisible(show);
            visiblePassword.setManaged(show);

            passwordField.setVisible(!show);
            passwordField.setManaged(!show);
        });

        HBox passwordRow = new HBox(
            5,
            passwordField,
            visiblePassword,
            togglePassword
        );

        passwordField.setMaxWidth(Double.MAX_VALUE);
        visiblePassword.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(passwordField, Priority.ALWAYS);
        HBox.setHgrow(visiblePassword, Priority.ALWAYS);

        Button loginButton = new Button("Login");
        loginButton.setMaxWidth(Double.MAX_VALUE);

        loginButton.setStyle(
            "-fx-background-color: #5945A5;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12px;"
        );

        loginButton.setOnAction(e -> {

            String matrixNumber = matrixField.getText().trim();

            String password = visiblePassword.isVisible()
                    ? visiblePassword.getText()
                    : passwordField.getText();

            if (matrixNumber.isEmpty() || password.isEmpty()) {
                showLoginMessage(
                    "Please enter your Matrix Number and password."
                );
                return;
            }

            loginButton.setDisable(true);
            loginButton.setText("Logging in...");

            try {

                User user = userManager.authenticateUser(
                    matrixNumber,
                    password
                );

                if (user == null) {

                    showLoginMessage(
                        "Incorrect Matrix Number or password."
                    );

                    return;
                }

                if (onLoginSuccess != null) {
                    onLoginSuccess.accept(user);
                }

            } catch (IOException ex) {

                showLoginMessage(
                    "Unable to access user data: " + ex.getMessage()
                );

                ex.printStackTrace();

            } finally {

                loginButton.setDisable(false);
                loginButton.setText("Login");
            }
        });

        Hyperlink forgotPasswordLink =
            new Hyperlink("Forgot Password?");

        forgotPasswordLink.setOnAction(e -> {
            if (onForgotPassword != null) {
                onForgotPassword.run();
            }
        });

        Hyperlink createAccountLink =
            new Hyperlink("Create Account");

        createAccountLink.setOnAction(e -> {
            if (onCreateAccount != null) {
                onCreateAccount.run();
            }
        });

        HBox linkRow = new HBox(20);
        linkRow.setAlignment(Pos.CENTER);

        linkRow.getChildren().addAll(
            forgotPasswordLink,
            createAccountLink
        );

        card.getChildren().addAll(
            heading,
            subtitle,
            new Label("Matrix Number"),
            matrixField,
            new Label("Password"),
            passwordRow,
            loginButton,
            linkRow
        );

        root.getChildren().addAll(
            logo,
            brandName,
            tagline,
            card
        );
    }

    public VBox getView() {
        return root;
    }

    public void setOnCreateAccount(Runnable action) {
        this.onCreateAccount = action;
    }

    public void setOnForgotPassword(Runnable action) {
        this.onForgotPassword = action;
    }

    private void showLoginMessage(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("UMnify Login");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}