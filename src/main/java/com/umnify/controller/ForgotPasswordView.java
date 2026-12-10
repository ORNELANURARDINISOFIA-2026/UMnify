package com.umnify.controller;

import com.umnify.service.UserManager;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;

import java.io.IOException;

public class ForgotPasswordView {

    private final UserManager userManager = new UserManager();

    private VBox root;
    private VBox card;

    private TextField matrixField;
    private Label questionLabel;
    private TextField answerField;

    private PasswordField newPasswordField;
    private PasswordField confirmPasswordField;

    private TextField visibleNewPassword;
    private TextField visibleConfirmPassword;

    private Label newPasswordLabel;
    private Label confirmPasswordLabel;

    private HBox newPasswordRow;
    private HBox confirmPasswordRow;

    private Button resetButton;

    private Runnable onBackToLogin;

    public ForgotPasswordView() {

        // Heading
        Label heading = new Label("Reset Your Password");
        heading.setFont(Font.font("Arial", 24));
        heading.setStyle(
            "-fx-font-weight: bold; -fx-text-fill: #5945A5;"
        );

        Label subtitle = new Label(
            "Verify your account to create a new password."
        );

        // Matrix Number
        matrixField = new TextField();
        matrixField.setPromptText("Enter your Matrix Number");

        Button verifyButton = new Button("Verify Matrix Number");
        verifyButton.setMaxWidth(Double.MAX_VALUE);

        // Security Question
        questionLabel = new Label(
            "Your security question will appear here."
        );
        questionLabel.setWrapText(true);

        answerField = new TextField();
        answerField.setPromptText("Enter your security answer");

        // New Password
        newPasswordField = new PasswordField();
        newPasswordField.setPromptText("Enter new password");

        visibleNewPassword = new TextField();
        visibleNewPassword.setPromptText("Enter new password");

        visibleNewPassword.textProperty().bindBidirectional(
            newPasswordField.textProperty()
        );

        visibleNewPassword.setVisible(false);
        visibleNewPassword.setManaged(false);

        Button toggleNewPassword = new Button("Show");

        toggleNewPassword.setOnAction(e -> {

            boolean show = !visibleNewPassword.isVisible();

            visibleNewPassword.setVisible(show);
            visibleNewPassword.setManaged(show);

            newPasswordField.setVisible(!show);
            newPasswordField.setManaged(!show);

            toggleNewPassword.setText(show ? "Hide" : "Show");
        });

        newPasswordRow = new HBox(
            5,
            newPasswordField,
            visibleNewPassword,
            toggleNewPassword
        );

        newPasswordField.setMaxWidth(Double.MAX_VALUE);
        visibleNewPassword.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(newPasswordField, Priority.ALWAYS);
        HBox.setHgrow(visibleNewPassword, Priority.ALWAYS);

        // Confirm Password
        confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm new password");

        visibleConfirmPassword = new TextField();
        visibleConfirmPassword.setPromptText("Confirm new password");

        visibleConfirmPassword.textProperty().bindBidirectional(
            confirmPasswordField.textProperty()
        );

        visibleConfirmPassword.setVisible(false);
        visibleConfirmPassword.setManaged(false);

        Button toggleConfirmPassword = new Button("Show");

        toggleConfirmPassword.setOnAction(e -> {

            boolean show = !visibleConfirmPassword.isVisible();

            visibleConfirmPassword.setVisible(show);
            visibleConfirmPassword.setManaged(show);

            confirmPasswordField.setVisible(!show);
            confirmPasswordField.setManaged(!show);

            toggleConfirmPassword.setText(show ? "Hide" : "Show");
        });

        confirmPasswordRow = new HBox(
            5,
            confirmPasswordField,
            visibleConfirmPassword,
            toggleConfirmPassword
        );

        confirmPasswordField.setMaxWidth(Double.MAX_VALUE);
        visibleConfirmPassword.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(confirmPasswordField, Priority.ALWAYS);
        HBox.setHgrow(visibleConfirmPassword, Priority.ALWAYS);

        // Password labels
        newPasswordLabel = new Label("New Password");
        confirmPasswordLabel = new Label("Confirm Password");

        // Reset Button
        resetButton = new Button("Reset Password");
        resetButton.setMaxWidth(Double.MAX_VALUE);

        // Back Button
        Button backButton = new Button("Back to Login");

        // Initially hide recovery fields
        setRecoveryFieldsVisible(false);

        // Button actions
        verifyButton.setOnAction(e -> verifyAccount());

        resetButton.setOnAction(e -> resetPassword());

        backButton.setOnAction(e -> {

            if (onBackToLogin != null) {
                onBackToLogin.run();
            }
        });

        // Card layout
        card = new VBox(15);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30));
        card.setMaxWidth(420);

        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 15;" +
            "-fx-effect: dropshadow(gaussian, #cccccc, 15, 0, 0, 4);"
        );

        card.getChildren().addAll(
            heading,
            subtitle,
            new Label("Matrix Number"),
            matrixField,
            verifyButton,
            questionLabel,
            answerField,
            newPasswordLabel,
            newPasswordRow,
            confirmPasswordLabel,
            confirmPasswordRow,
            resetButton,
            backButton
        );

        // Main layout
        root = new VBox(card);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #F5F3FC;");
    }

    // Control recovery field visibility
    private void setRecoveryFieldsVisible(boolean visible) {

        questionLabel.setVisible(visible);
        questionLabel.setManaged(visible);

        answerField.setVisible(visible);
        answerField.setManaged(visible);

        newPasswordLabel.setVisible(visible);
        newPasswordLabel.setManaged(visible);

        newPasswordRow.setVisible(visible);
        newPasswordRow.setManaged(visible);

        confirmPasswordLabel.setVisible(visible);
        confirmPasswordLabel.setManaged(visible);

        confirmPasswordRow.setVisible(visible);
        confirmPasswordRow.setManaged(visible);

        resetButton.setVisible(visible);
        resetButton.setManaged(visible);
    }

    // Return the screen to the main application
    public VBox getView() {
        return root;
    }

    // Callback to return to Login
    public void setOnBackToLogin(Runnable action) {
        this.onBackToLogin = action;
    }

    // Verify Matrix Number
    private void verifyAccount() {

        String matrixNumber = matrixField.getText().trim();

        if (matrixNumber.isEmpty()) {
            showAlert("Please enter your Matrix Number.");
            return;
        }

        try {

            String question =
                userManager.getSecurityQuestion(matrixNumber);

            if (question == null) {

                setRecoveryFieldsVisible(false);
                showAlert("Matrix Number not found.");
                return;
            }

            questionLabel.setText(
                "Security Question: " + question
            );

            setRecoveryFieldsVisible(true);

        } catch (IOException ex) {

            showAlert("Unable to access user records.");
            ex.printStackTrace();
        }
    }

    // Reset Password
    private void resetPassword() {

        String matrixNumber = matrixField.getText().trim();
        String answer = answerField.getText().trim();

        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (answer.isEmpty()
            || newPassword.isEmpty()
            || confirmPassword.isEmpty()) {

            showAlert("Please complete all fields.");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {

            showAlert("Passwords do not match.");
            return;
        }

        if (newPassword.length() < 6) {

            showAlert(
                "Password must contain at least 6 characters."
            );
            return;
        }

        try {

            boolean success = userManager.resetPassword(
                matrixNumber,
                answer,
                newPassword
            );

            if (success) {

                showAlert(
                    "Password successfully reset! You can now log in."
                );

                if (onBackToLogin != null) {
                    onBackToLogin.run();
                }

            } else {

                showAlert(
                    "Incorrect security answer. Please try again."
                );
            }

        } catch (IOException ex) {

            showAlert("Unable to update password.");
            ex.printStackTrace();
        }
    }

    // Alert message
    private void showAlert(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("UMnify");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}