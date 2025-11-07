package com.example.oppproj;

import com.example.oppproj.dao.UserDAO;
import com.example.oppproj.models.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class LoginPage {
    public void show(Stage stage) {
        BorderPane root = new BorderPane();

        // TOP NAVBAR
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(15));
        topBar.setSpacing(15);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #0d6efd;");

        Label logo = new Label("📦 EASYECE COMPONENTS");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        logo.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button backBtn = new Button("Back");
        backBtn.setStyle("-fx-background-color: white; -fx-text-fill: #0d6efd; -fx-font-weight: bold;");

        topBar.getChildren().addAll(logo, spacer, backBtn);

        // CENTER FORM
        VBox formBox = new VBox(15);
        formBox.setAlignment(Pos.CENTER);
        formBox.setPadding(new Insets(30));

        Label title = new Label("Sign In to Your Account");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));

        Label emailLabel = new Label("Email:");
        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.setMaxWidth(300);

        Label passwordLabel = new Label("Password:");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setMaxWidth(300);

        Button loginBtn = new Button("Login");
        loginBtn.setStyle("-fx-background-color: #0d6efd; -fx-text-fill: white; -fx-font-weight: bold;");
        loginBtn.setPrefWidth(300);

        Hyperlink signupLink = new Hyperlink("Don't have an account? Sign Up");
        signupLink.setBorder(Border.EMPTY);
        signupLink.setTextFill(Color.GRAY);

        formBox.getChildren().addAll(title, emailLabel, emailField, passwordLabel, passwordField, loginBtn, signupLink);

        root.setTop(topBar);
        root.setCenter(formBox);
        root.setStyle("-fx-background-color: #f8f9fa;");

        Scene scene = new Scene(root, 900, 600);
        stage.setScene(scene);
        stage.setTitle("Login | EasyECE Components");
        stage.show();

        // Button Actions
        backBtn.setOnAction(e -> {
            HomePage homePage = new HomePage();
            Scene homeScene = new Scene(homePage.getView(), 900, 600);
            stage.setScene(homeScene);
        });

        signupLink.setOnAction(e -> {
            SignupPage signUpPage = new SignupPage();
            signUpPage.show(stage);
        });

        // Login Action
        loginBtn.setOnAction(e -> {
            String email = emailField.getText().trim();
            String password = passwordField.getText().trim();

            if (email.isEmpty() || password.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "⚠️ Please fill in both email and password.");
                return;
            }

            try {
                DatabaseConnection.connect();
                UserDAO userDAO = new UserDAO();

                User user = userDAO.getUserByEmail(email);

                if (user == null) {
                    showAlert(Alert.AlertType.ERROR, "❌ No account found with that email.");
                } else if (!user.getPassword().equals(password)) {
                    showAlert(Alert.AlertType.ERROR, "❌ Incorrect password. Please try again.");
                } else {
                    showAlert(Alert.AlertType.INFORMATION, "✅ Welcome back, " + user.getName() + "!");

                    // Redirect to dashboard depending on role
                    if (user.getAccountType().equalsIgnoreCase("seller")) {
                        SellerDashboard sellerDashboard = new SellerDashboard();
                        sellerDashboard.show(stage,user.getName());
                    } else {
                        CustomerDashboard customerDashboard = new CustomerDashboard();
                        customerDashboard.show(stage, user.getAccountType());
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "❌ Login failed. Please check your connection.");
            } finally {
                DatabaseConnection.close();
            }
        });
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setTitle("Login");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
