package com.umnify;

import com.umnify.controller.ForgotPasswordView;
import com.umnify.controller.LoginView;
import com.umnify.controller.RegisterView;
import com.umnify.controller.StudentDashboardView;
import com.umnify.controller.OrganiserDashboardView;
import com.umnify.controller.CreateEventView;
import com.umnify.controller.DiscoverEventsView;
import com.umnify.controller.AccountInformationView;
import com.umnify.controller.MyActivitiesView;
import com.umnify.controller.SmartMatchView;
import com.umnify.controller.ApplicationsManagementView;
import com.umnify.controller.MyEventsView;
import com.umnify.controller.AIAssistantView;
import com.umnify.model.User;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import javafx.scene.image.Image;

public class UMnify extends Application {

    private Stage stage;
    private Scene scene;

    @Override
    public void start(Stage stage) 
    {
        this.stage = stage;

        LoginView loginView = new LoginView();

        scene = new Scene(loginView.getView(), 900, 750);

        loginView.setOnCreateAccount(this::showRegister);
        loginView.setOnForgotPassword(this::showForgotPassword);
        loginView.setOnLoginSuccess(this::handleLoginSuccess);

        stage.setTitle("UMnify");

        Image appIcon = new Image(getClass().getResourceAsStream("/images/umnify-logo.jpeg"));

        stage.getIcons().add(appIcon);
        stage.setScene(scene);
        stage.setResizable(true);
        stage.show();
    }

    public void showLogin() 
    {
        LoginView loginView = new LoginView();

        loginView.setOnCreateAccount(this::showRegister);
        loginView.setOnForgotPassword(this::showForgotPassword);
        loginView.setOnLoginSuccess(this::handleLoginSuccess);

        scene.setRoot(loginView.getView());
    }

    public void showRegister()
    {
        RegisterView registerView = new RegisterView();

        registerView.setOnLogin(this::showLogin);

        scene.setRoot(registerView.getView());
    }

    public void showForgotPassword()
    {
        ForgotPasswordView forgotView = new ForgotPasswordView();

        forgotView.setOnBackToLogin(this::showLogin);

        scene.setRoot(forgotView.getView());
    }

    // LOGIN SUCCESS
    private void handleLoginSuccess(User user)
    {
        if (user.getAccountType().equalsIgnoreCase("Student"))
        {
            showStudentDashboard(user);

        } else if (user.getAccountType().equalsIgnoreCase("Organiser"))
        {
            showOrganiserDashboard(user);
        } else
        {
            showLoginMessage("Unknown account type.");
        }
    }

    // =====================================
    // STUDENT PORTAL
    // =====================================

    private void showStudentDashboard(User user) 
    {
        StudentDashboardView dashboard =new StudentDashboardView(user);

        dashboard.setOnLogout(this::showLogin);

        dashboard.setOnAccountInformation(() -> {showStudentAccountInformation(user);});

        dashboard.setOnNavigate(destination -> 
        {
            switch (destination) 
            {
                case "DASHBOARD":
                    showStudentDashboard(user);
                    break;

                case "DISCOVER":
                    DiscoverEventsView discoverView = new DiscoverEventsView(user);
                    discoverView.setOnBackToDashboard(() -> showStudentDashboard(user));
                    discoverView.setOnNavigate(view -> scene.setRoot(view));
                    scene.setRoot(discoverView.getView());
                    break;

                case "SMARTMATCH":
                    SmartMatchView smartMatchView = new SmartMatchView(user);
                    smartMatchView.setOnBackToDashboard(() -> showStudentDashboard(user));
                    scene.setRoot(smartMatchView.getView());
                    break;

                case "AI_ASSISTANT":
                    AIAssistantView aiAssistantView = new AIAssistantView(user);
                    aiAssistantView.setOnBackToDashboard(() -> showStudentDashboard(user));
                    scene.setRoot(aiAssistantView.getView());
                    break;

                case "MY_ACTIVITIES":
                    MyActivitiesView activitiesView = new MyActivitiesView(user);
                    activitiesView.setOnBackToDashboard(() -> showStudentDashboard(user));
                    scene.setRoot(activitiesView.getView());
                    break;

                case "ACCOUNT_INFORMATION":
                    showStudentAccountInformation(user);
                    break;
            }
        }
        );
        scene.setRoot(dashboard.getView());
    }

    private void showStudentAccountInformation(User user)
    {
        AccountInformationView account = new AccountInformationView(user);
        
        account.setOnBackToDashboard(() -> showStudentDashboard(user));
        
        scene.setRoot(account.getView());
    }

    // =====================================
    // ORGANISER PORTAL
    // =====================================

    private void showOrganiserDashboard(User user)
    {
        OrganiserDashboardView dashboard = new OrganiserDashboardView(user);
        
        dashboard.setOnLogout(this::showLogin);
        
        dashboard.setOnSwitchToStudent(() -> {showStudentDashboard(user);});
        dashboard.setOnAccountInformation(() -> {showOrganiserAccountInformation(user);});

        dashboard.setOnNavigate(destination -> 
        {
            switch (destination) 
            {
                case "DASHBOARD":
                    showOrganiserDashboard(user);
                    break;

                case "CREATE_EVENT":
                    showCreateEvent(user);
                    break;

                case "MANAGE_EVENTS":
                    MyEventsView myEventsView = new MyEventsView(user);
                    myEventsView.setOnBackToDashboard(() -> showOrganiserDashboard(user));
                    scene.setRoot(myEventsView.getView());
                    break;

                case "MANAGE_APPLICATIONS":
                    ApplicationsManagementView applicationsView = new ApplicationsManagementView(user);
                    applicationsView.setOnBackToDashboard(() -> showOrganiserDashboard(user));
                    scene.setRoot(applicationsView.getView());
                    break;
            }
        }
        );
        scene.setRoot(dashboard.getView());
    }

    private void showCreateEvent(User user)
    {
        CreateEventView createEventView = new CreateEventView(user);

        createEventView.setOnBackToDashboard(() -> showOrganiserDashboard(user));

        scene.setRoot(createEventView.getView());
    }

    private void showOrganiserAccountInformation(User user) 
    {
        AccountInformationView account = new AccountInformationView(user);

        account.setOnBackToDashboard(() -> showOrganiserDashboard(user));

        scene.setRoot(account.getView());
    }

    // =====================================
    // ALERTS
    // =====================================

    private void showComingSoon(String feature)
    {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("UMnify");
        alert.setHeaderText(feature);
        alert.setContentText("This feature is currently under development.");

        alert.showAndWait();
    }

    private void showLoginMessage(String message) 
    {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("UMnify");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    public static void main(String[] args)
    {
        launch(args);
    }
}