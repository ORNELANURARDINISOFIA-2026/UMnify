package com.umnify.controller;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.Node;

import com.umnify.model.User;
import com.umnify.service.UserManager;

import java.io.IOException;

public class RegisterView {

    private final String ORGANIZER_CODE = "UMNIFY-ORG-2026";

    private VBox root;
    private Runnable onLogin;

    private final UserManager userManager = new UserManager();

    public RegisterView() {

        // Main layout
        root = new VBox(15);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: #F5F3FF;");

        // Branding
        Label logo = new Label("UMnify");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        logo.setTextFill(Color.web("#49358F"));

        Label heading = new Label("Create Your Account");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 23));

        Label subtitle = new Label("Join your campus community today!");

        // Registration fields
        TextField nameField = new TextField();
        nameField.setPromptText("Enter your full name");

        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email address");

        TextField matrixField = new TextField();
        matrixField.setPromptText("Enter your matrix number");

        ComboBox<String> facultyField = new ComboBox<>();
        facultyField.setPromptText("Select your faculty");
        facultyField.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> courseField = new ComboBox<>();
        courseField.setPromptText("Select your course");
        courseField.setMaxWidth(Double.MAX_VALUE);
        courseField.setDisable(true);

        // Faculty options
        facultyField.getItems().addAll(
            "Academy of Islamic Studies",
            "Academy of Malay Studies",
            "Faculty of Arts and Social Sciences",
            "Faculty of Built Environment",
            "Faculty of Business and Economics",
            "Faculty of Computer Science & Information Technology",
            "Faculty of Creative Arts",
            "Faculty of Dentistry",
            "Faculty of Education",
            "Faculty of Engineering",
            "Faculty of Languages and Linguistics",
            "Faculty of Law",
            "Faculty of Medicine",
            "Faculty of Pharmacy",
            "Faculty of Science",
            "Faculty of Sports and Exercise Science"
        );

        // Course options based on faculty
        facultyField.setOnAction(e -> {

            String faculty = facultyField.getValue();

            courseField.getItems().clear();
            courseField.setDisable(false);
            courseField.setValue(null);

            switch (faculty) {

                case "Academy of Islamic Studies":
                    courseField.getItems().addAll(
                        "Bachelor of Muamalat Management",
                        "Bachelor of Shariah",
                        "Bachelor of Usuluddin",
                        "Bachelor of Al-Quran and Al-Hadith",
                        "Bachelor of Shariah and Law",
                        "Bachelor of Islamic Education"
                    );
                    break;

                case "Academy of Malay Studies":
                    courseField.getItems().addAll(
                        "Bachelor of Malay Studies",
                        "Bachelor of Professional Malay Language",
                        "Bachelor of Malay Linguistics",
                        "Bachelor of Malay Literature"
                    );
                    break;

                case "Faculty of Arts and Social Sciences":
                    courseField.getItems().addAll(
                        "Bachelor of Arts Anthropology and Sociology",
                        "Bachelor of Geography",
                        "Bachelor of Arts English",
                        "Bachelor of Environmental Studies",
                        "Bachelor of Arts International & Strategic Studies",
                        "Bachelor of Arts Southeast Asian Studies",
                        "Bachelor of East Asian Studies",
                        "Bachelor of Arts Indian Studies",
                        "Bachelor of Arts Chinese Studies",
                        "Bachelor of Social Administration",
                        "Bachelor of Arts History",
                        "Bachelor of Media Studies"
                    );
                    break;

                case "Faculty of Built Environment":
                    courseField.getItems().addAll(
                        "Bachelor of Science in Architecture",
                        "Bachelor of Building Surveying",
                        "Bachelor of Quantity Surveying",
                        "Bachelor of Real Estate",
                        "Bachelor of Urban and Regional Planning"
                    );
                    break;

                case "Faculty of Business and Economics":
                    courseField.getItems().addAll(
                        "Bachelor of Economics",
                        "Bachelor in Accounting",
                        "Bachelor of Business Administration",
                        "Bachelor of Finance"
                    );
                    break;

                case "Faculty of Computer Science & Information Technology":
                    courseField.getItems().addAll(
                        "Bachelor of Computer Science (Computer System and Network)",
                        "Bachelor of Computer Science (Artificial Intelligence)",
                        "Bachelor of Computer Science (Information Systems)",
                        "Bachelor of Computer Science (Software Engineering)",
                        "Bachelor of Computer Science (Multimedia Computing)",
                        "Bachelor of Computer Science (Data Science)"
                    );
                    break;

                case "Faculty of Creative Arts":
                    courseField.getItems().addAll(
                        "Bachelor of Music",
                        "Bachelor of Dance",
                        "Bachelor of Drama",
                        "Bachelor of Performing Arts"
                    );
                    break;

                case "Faculty of Dentistry":
                    courseField.getItems().addAll(
                        "Bachelor of Dental Surgery"
                    );
                    break;

                case "Faculty of Education":
                    courseField.getItems().addAll(
                        "Bachelor of Counselling",
                        "Bachelor of Education Teaching English as a Second Language",
                        "Bachelor of Early Childhood Education"
                    );
                    break;

                case "Faculty of Engineering":
                    courseField.getItems().addAll(
                        "Bachelor of Civil Engineering",
                        "Bachelor of Biomedical Engineering",
                        "Bachelor of Electrical Engineering",
                        "Bachelor of Mechanical Engineering",
                        "Bachelor of Chemical Engineering"
                    );
                    break;

                case "Faculty of Languages and Linguistics":
                    courseField.getItems().addAll(
                        "Bachelor of Arabic Language and Linguistics",
                        "Bachelor of Chinese Language and Linguistics",
                        "Bachelor of English Language and Linguistics",
                        "Bachelor of French Language and Linguistics",
                        "Bachelor of German Language and Linguistics",
                        "Bachelor of Italian Language and Linguistics",
                        "Bachelor of Japanese Language and Linguistics",
                        "Bachelor of Spanish Language and Linguistics",
                        "Bachelor of Tamil Language and Linguistics"
                    );
                    break;

                case "Faculty of Law":
                    courseField.getItems().addAll(
                        "Bachelor of Laws"
                    );
                    break;

                case "Faculty of Medicine":
                    courseField.getItems().addAll(
                        "Bachelor of Medicine & Bachelor of Surgery",
                        "Bachelor of Biomedical Science",
                        "Bachelor of Nursing Science"
                    );
                    break;

                case "Faculty of Pharmacy":
                    courseField.getItems().addAll(
                        "Bachelor of Pharmacy with Honours"
                    );
                    break;

                case "Faculty of Science":
                    courseField.getItems().addAll(
                        "Bachelor of Actuarial Science",
                        "Bachelor of Science in Applied Geology",
                        "Bachelor of Science in Biochemistry",
                        "Bachelor of Science in Biotechnology",
                        "Bachelor of Science in Chemistry",
                        "Bachelor of Science in Ecology and Biodiversity",
                        "Bachelor of Science in Environmental Management",
                        "Bachelor of Science in Mathematics",
                        "Bachelor of Science in Physics",
                        "Bachelor of Science in Statistics",
                        "Bachelor of Science in Microbiology and Molecular Genetics",
                        "Bachelor of Science with Education"
                    );
                    break;

                case "Faculty of Sports and Exercise Science":
                    courseField.getItems().addAll(
                        "Bachelor of Sports Management",
                        "Bachelor of Exercise Science"
                    );
                    break;
            }
        });

        // Account type
        ComboBox<String> accountType = new ComboBox<>();
        accountType.getItems().addAll("Student", "Organiser");
        accountType.setPromptText("Select account type");
        accountType.setMaxWidth(Double.MAX_VALUE);

        // Organiser access code
        TextField organiserCode = new TextField();
        organiserCode.setPromptText("Enter organiser access code");

        VBox organiserBox = new VBox(5);
        organiserBox.getChildren().addAll(
            new Label("Organiser Access Code"),
            organiserCode
        );

        organiserBox.setVisible(false);
        organiserBox.setManaged(false);

        accountType.setOnAction(e -> {

            boolean isOrganiser =
                "Organiser".equals(accountType.getValue());

            organiserBox.setVisible(isOrganiser);
            organiserBox.setManaged(isOrganiser);
        });

        // Password fields
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Create a password");

        PasswordField confirmPassword = new PasswordField();
        confirmPassword.setPromptText("Confirm your password");

        // Password visibility
        TextField visiblePassword = new TextField();
        visiblePassword.setPromptText("Create a password");
        visiblePassword.setManaged(false);
        visiblePassword.setVisible(false);

        visiblePassword.textProperty().bindBidirectional(
            passwordField.textProperty()
        );

        Button togglePassword = new Button("Show");

        togglePassword.setOnAction(e -> {

            boolean show = !visiblePassword.isVisible();

            visiblePassword.setVisible(show);
            visiblePassword.setManaged(show);

            passwordField.setVisible(!show);
            passwordField.setManaged(!show);

            togglePassword.setText(show ? "Hide" : "Show");
        });

        HBox passwordRow = new HBox(
            5, passwordField, visiblePassword, togglePassword
        );

        passwordField.setMaxWidth(Double.MAX_VALUE);
        visiblePassword.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(passwordField, Priority.ALWAYS);
        HBox.setHgrow(visiblePassword, Priority.ALWAYS);

        // Confirm password visibility
        TextField visibleConfirmPassword = new TextField();
        visibleConfirmPassword.setPromptText("Confirm your password");
        visibleConfirmPassword.setManaged(false);
        visibleConfirmPassword.setVisible(false);

        visibleConfirmPassword.textProperty().bindBidirectional(
            confirmPassword.textProperty()
        );

        Button toggleConfirmPassword = new Button("Show");

        toggleConfirmPassword.setOnAction(e -> {

            boolean show = !visibleConfirmPassword.isVisible();

            visibleConfirmPassword.setVisible(show);
            visibleConfirmPassword.setManaged(show);

            confirmPassword.setVisible(!show);
            confirmPassword.setManaged(!show);

            toggleConfirmPassword.setText(show ? "Hide" : "Show");
        });

        HBox confirmPasswordRow = new HBox(
            5, confirmPassword, visibleConfirmPassword,
            toggleConfirmPassword
        );

        confirmPassword.setMaxWidth(Double.MAX_VALUE);
        visibleConfirmPassword.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(confirmPassword, Priority.ALWAYS);
        HBox.setHgrow(visibleConfirmPassword, Priority.ALWAYS);

        // Security question
        ComboBox<String> securityQuestion = new ComboBox<>();

        securityQuestion.getItems().addAll(
            "What is your favourite colour?",
            "What is your favourite food?",
            "What is the name of your first school?"
        );

        securityQuestion.setPromptText("Select a security question");
        securityQuestion.setMaxWidth(Double.MAX_VALUE);

        TextField securityAnswer = new TextField();
        securityAnswer.setPromptText("Enter your answer");

        // Registration button
        Button registerButton = new Button("Create Account");
        registerButton.setMaxWidth(Double.MAX_VALUE);

        registerButton.setStyle(
            "-fx-background-color: #5945A5;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12px;" +
            "-fx-background-radius: 10px;"
        );

        // Local registration using UserManager
        registerButton.setOnAction(e -> {

            String fullName = nameField.getText().trim();
            String email = emailField.getText().trim();
            String matrixNumber = matrixField.getText().trim();
            String password = passwordField.getText();
            String confirm = confirmPassword.getText();
            String answer = securityAnswer.getText().trim();

            if (fullName.isEmpty()
                || email.isEmpty()
                || matrixNumber.isEmpty()
                || facultyField.getValue() == null
                || courseField.getValue() == null
                || accountType.getValue() == null
                || password.isEmpty()
                || confirm.isEmpty()
                || securityQuestion.getValue() == null
                || answer.isEmpty()) {

                showMessage("Please complete all required fields.");
                return;
            }

            if (!password.equals(confirm)) {
                showMessage("Passwords do not match.");
                return;
            }

            if ("Organiser".equals(accountType.getValue())
                && !organiserCode.getText().equals(ORGANIZER_CODE)) {

                showMessage("Invalid organiser access code.");
                return;
            }

            try {

                User newUser = new User(
                    fullName,
                    email,
                    matrixNumber,
                    facultyField.getValue(),
                    courseField.getValue(),
                    accountType.getValue(),
                    password,
                    securityQuestion.getValue(),
                    answer
                );

                boolean registered = userManager.registerUser(newUser);
                
                if (registered)
                {
                    showMessage("Account created successfully ! You can log in.");
                }
                else
                {
                    showMessage("This Matrix Number is already registered.");
                }

            } catch (IOException ex) {

                showMessage(
                    "Registration failed: " + ex.getMessage()
                );

                ex.printStackTrace();
            }
        });

        // Form card
        VBox card = new VBox(12);
        card.setPadding(new Insets(25));
        card.setMaxWidth(450);

        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 18px;"
        );

        addField(card, "Full Name", nameField);
        addField(card, "Email Address", emailField);
        addField(card, "Matrix Number", matrixField);
        addField(card, "Faculty", facultyField);
        addField(card, "Course", courseField);
        addField(card, "Account Type", accountType);

        card.getChildren().add(organiserBox);

        addField(card, "Password", passwordRow);
        addField(card, "Confirm Password", confirmPasswordRow);
        addField(card, "Security Question", securityQuestion);
        addField(card, "Security Answer", securityAnswer);

        // Login link
        Hyperlink loginLink = new Hyperlink(
            "Already have an account? Login"
        );

        loginLink.setStyle("-fx-text-fill: #5945A5;");

        loginLink.setOnAction(e -> {

            if (onLogin != null) {
                onLogin.run();
            }
        });

        card.getChildren().addAll(registerButton, loginLink);

        // Scroll pane
        ScrollPane scroll = new ScrollPane(card);
        scroll.setFitToWidth(true);
        scroll.setMaxWidth(500);
        scroll.setStyle("-fx-background: #F5F3FF;");

        root.getChildren().addAll(
            logo, heading, subtitle, scroll
        );
    }

    public VBox getView() {
        return root;
    }

    public void setOnLogin(Runnable action) {
        this.onLogin = action;
    }

    private void addField(
        VBox container,
        String label,
        Node field
    ) {

        Label title = new Label(label);
        container.getChildren().addAll(title, field);
    }

    private void showMessage(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("UMnify Registration");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}