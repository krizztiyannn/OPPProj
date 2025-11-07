package com.example.oppproj;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;


public class HomePage {
    public BorderPane getView() {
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

        Button loginBtn = new Button("Login");
        Button signupBtn = new Button("Sign Up");
        signupBtn.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #0d6efd; -fx-font-weight: bold;");
        loginBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: white;");

        topBar.getChildren().addAll(logo, spacer, loginBtn, signupBtn);

        // CENTER CONTENT
        VBox centerBox = new VBox();
        centerBox.setSpacing(15);
        centerBox.setAlignment(Pos.CENTER);

        Text title = new Text("Welcome to EasyECE Components");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        Label subtitle = new Label(
                "Find electronic components with ease. Search, scan, and shop for resistors, capacitors, microcontrollers, and more.\n"
                        + "Whether you're a student or a professional, we make finding the right components simple."
        );
        subtitle.setWrapText(true);
        subtitle.setTextFill(Color.GRAY);
        subtitle.setAlignment(Pos.CENTER);
        subtitle.setMaxWidth(600);

        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        Button getStartedBtn = new Button("Get Started");
        Button signInBtn = new Button("Sign In");
        getStartedBtn.setStyle("-fx-background-color: #0d6efd; -fx-text-fill: white; -fx-font-weight: bold;");
        signInBtn.setStyle("-fx-border-color: #0d6efd; -fx-text-fill: #0d6efd;");

        buttonBox.getChildren().addAll(getStartedBtn, signInBtn);
        centerBox.getChildren().addAll(title, subtitle, buttonBox);

        root.setTop(topBar);
        root.setCenter(centerBox);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #f8f9fa;");

        loginBtn.setOnAction(e -> {
            LoginPage loginPage = new LoginPage();
            Stage stage = (Stage) loginBtn.getScene().getWindow();
            loginPage.show(stage);
        });

        signInBtn.setOnAction(e -> {
            LoginPage loginPage = new LoginPage();
            Stage stage = (Stage) signInBtn.getScene().getWindow();
            loginPage.show(stage);
        });
        signupBtn.setOnAction(e -> {
            SignupPage signUpPage = new SignupPage();
            Stage stage = (Stage) signupBtn.getScene().getWindow();
            signUpPage.show(stage);
        });
        getStartedBtn.setOnAction(e -> {
            SignupPage signUpPage = new SignupPage();
            Stage stage = (Stage) getStartedBtn.getScene().getWindow();
            signUpPage.show(stage);
        });


        return root;
    }
}
