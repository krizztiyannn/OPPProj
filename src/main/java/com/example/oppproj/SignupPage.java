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

public class SignupPage {

    public void show(Stage stage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f8f9fa;");

        // TOP BAR
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(15));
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
        formBox.setPadding(new Insets(30));
        formBox.setAlignment(Pos.CENTER);

        Label title = new Label("Create Account");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        // Full Name
        Label nameLabel = new Label("Full Name");
        TextField nameField = new TextField();
        nameField.setPromptText("John Doe");
        nameField.setMaxWidth(300);

        // Email
        Label emailLabel = new Label("Email Address");
        TextField emailField = new TextField();
        emailField.setPromptText("you@example.com");
        emailField.setMaxWidth(300);

        // Password
        Label passwordLabel = new Label("Password");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        passwordField.setMaxWidth(300);

        Label passwordHint = new Label("Must be at least 6 characters");
        passwordHint.setTextFill(Color.GRAY);
        passwordHint.setStyle("-fx-font-size: 11;");

        // Account Type
        Label accountTypeLabel = new Label("Account Type");
        accountTypeLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13));

        ToggleGroup accountTypeGroup = new ToggleGroup();

        ToggleButton customerBtn = new ToggleButton("Customer\nBuy components");
        ToggleButton sellerBtn = new ToggleButton("Seller\nSell components");

        customerBtn.setToggleGroup(accountTypeGroup);
        sellerBtn.setToggleGroup(accountTypeGroup);

        String defaultStyle = "-fx-background-color: white; -fx-border-color: lightgray; -fx-border-radius: 8; "
                + "-fx-font-size: 13; -fx-padding: 10; -fx-text-alignment: center;";
        String selectedStyle = "-fx-background-color: #e7f0ff; -fx-border-color: #0d6efd; -fx-border-radius: 8; "
                + "-fx-text-fill: #0d6efd; -fx-font-weight: bold; -fx-padding: 10; -fx-text-alignment: center;";

        customerBtn.setStyle(defaultStyle);
        sellerBtn.setStyle(defaultStyle);

        accountTypeGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == customerBtn) {
                customerBtn.setStyle(selectedStyle);
                sellerBtn.setStyle(defaultStyle);
            } else if (newToggle == sellerBtn) {
                sellerBtn.setStyle(selectedStyle);
                customerBtn.setStyle(defaultStyle);
            } else {
                customerBtn.setStyle(defaultStyle);
                sellerBtn.setStyle(defaultStyle);
            }
        });

        HBox typeBox = new HBox(15, customerBtn, sellerBtn);
        typeBox.setAlignment(Pos.CENTER);

        // Sign Up Button
        Button signupBtn = new Button("Sign Up");
        signupBtn.setStyle("-fx-background-color: #0d6efd; -fx-text-fill: white; -fx-font-weight: bold; "
                + "-fx-pref-width: 300; -fx-padding: 10; -fx-background-radius: 8;");

        //  Login Link
        Hyperlink loginLink = new Hyperlink("Already have an account? Login here");
        loginLink.setBorder(Border.EMPTY);
        loginLink.setTextFill(Color.GRAY);

        // Assemble Form
        formBox.getChildren().addAll(
                title,
                nameLabel, nameField,
                emailLabel, emailField,
                passwordLabel, passwordField,
                passwordHint,
                accountTypeLabel, typeBox,
                signupBtn,
                loginLink
        );

        root.setTop(topBar);
        root.setCenter(formBox);

        Scene scene = new Scene(root, 900, 600);
        stage.setScene(scene);
        stage.setTitle("Sign Up | EasyECE Components");
        stage.show();

        //  ACTIONS
        backBtn.setOnAction(e -> {
            HomePage homePage = new HomePage();
            Scene homeScene = new Scene(homePage.getView(), 900, 600);
            stage.setScene(homeScene);
        });

        loginLink.setOnAction(e -> {
            LoginPage loginPage = new LoginPage();
            loginPage.show(stage);
        });

        signupBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText();
            Toggle selected = accountTypeGroup.getSelectedToggle();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || selected == null) {
                showAlert("⚠️ Please fill in all fields and select an account type.");
                return;
            }
            if (password.length() < 6) {
                showAlert("⚠️ Password must be at least 6 characters long.");
                return;
            }

            String accountType = ((ToggleButton) selected).getText().contains("Customer") ? "customer" : "seller";

            try {
                DatabaseConnection.connect();
                UserDAO userDAO = new UserDAO();
                User newUser = new User(name, email, password, accountType);

                // Save user to MongoDB
                userDAO.addUser(newUser);

                showAlert("✅ Account created successfully!\n\nWelcome, " + name + " (" + accountType + ")");
                LoginPage loginPage = new LoginPage();
                loginPage.show(stage);

            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert("❌ Failed to create account. Please try again later.");
            } finally {
                DatabaseConnection.close();
            }
        });
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Sign Up");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
