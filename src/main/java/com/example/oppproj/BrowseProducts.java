package com.example.oppproj;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class BrowseProducts {

    public void show(Stage stage, String sellerName) {
        //Top Navigation Bar
        HBox topNav = new HBox();
        topNav.setStyle("-fx-background-color: #0066FF;");
        topNav.setPadding(new Insets(15, 30, 15, 30));
        topNav.setSpacing(20);
        topNav.setAlignment(Pos.CENTER_LEFT);

        // Brand section
        Label brand = new Label("EASYECE COMPONENTS");
        brand.setFont(Font.font("Segoe UI Semibold", 18));
        brand.setTextFill(Color.WHITE);

        Label tagline = new Label("AN EASY ELECTRONICS SHOP");
        tagline.setFont(Font.font("Segoe UI", 12));
        tagline.setTextFill(Color.WHITE);

        VBox brandBox = new VBox(brand, tagline);
        brandBox.setAlignment(Pos.CENTER_LEFT);
        brandBox.setSpacing(2);

        // Navigation Buttons
        ToggleGroup navGroup = new ToggleGroup();
        ToggleButton browseBtn = createNavButton("Browse Products", navGroup, true);
        ToggleButton sellerDashBtn = createNavButton("Seller Dashboard", navGroup, false);

        HBox navButtons = new HBox(browseBtn, sellerDashBtn);
        navButtons.setSpacing(20);
        navButtons.setAlignment(Pos.CENTER);

        // Right side - welcome + sign out
        Label welcome = new Label("Welcome back,\n" + sellerName);
        welcome.setTextFill(Color.WHITE);
        welcome.setFont(Font.font("Segoe UI", 13));
        welcome.setAlignment(Pos.CENTER_RIGHT);

        Button signOutBtn = new Button("Sign Out");
        signOutBtn.setStyle("-fx-background-color: white; -fx-text-fill: #0066FF; -fx-font-weight: bold; -fx-background-radius: 6;");
        signOutBtn.setOnAction(e -> new LoginPage().show(stage));

        VBox rightBox = new VBox(welcome, signOutBtn);
        rightBox.setAlignment(Pos.CENTER_RIGHT);
        rightBox.setSpacing(5);

        HBox.setHgrow(navButtons, Priority.ALWAYS);
        topNav.getChildren().addAll(brandBox, navButtons, rightBox);

        // ----- Main Content -----
        VBox mainContent = new VBox();
        mainContent.setAlignment(Pos.TOP_CENTER);
        mainContent.setSpacing(30);
        mainContent.setPadding(new Insets(50, 50, 50, 50));

        Label browseLabel = new Label("Browse Components");
        browseLabel.setFont(Font.font("Segoe UI Semibold", 24));

        Label subText = new Label("Find the electronic components you need");
        subText.setFont(Font.font("Segoe UI", 14));
        subText.setTextFill(Color.GRAY);

        TextField searchBar = new TextField();
        searchBar.setPromptText("Search components by name, category, or description...");
        searchBar.setPrefWidth(600);
        searchBar.setPrefHeight(40);
        searchBar.setStyle("-fx-background-radius: 8; -fx-border-color: #DDD; -fx-border-radius: 8;");

        Button allButton = new Button("All");
        allButton.setStyle("-fx-background-color: #0066FF; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8;");
        allButton.setPrefWidth(60);

        HBox searchBox = new HBox(searchBar, allButton);
        searchBox.setSpacing(10);
        searchBox.setAlignment(Pos.CENTER);

        VBox emptyBox = new VBox();
        emptyBox.setAlignment(Pos.CENTER);
        emptyBox.setSpacing(10);

        ImageView emptyIcon = new ImageView(getClass().getResource("/images/box_icon.png").toExternalForm());
        emptyIcon.setFitWidth(80);
        emptyIcon.setFitHeight(80);

        Label emptyText = new Label("No components available yet");
        emptyText.setFont(Font.font("Segoe UI", 14));
        emptyText.setTextFill(Color.GRAY);

        emptyBox.getChildren().addAll(emptyIcon, emptyText);

        mainContent.getChildren().addAll(browseLabel, subText, searchBox, emptyBox);

        // ----- Layout -----
        BorderPane root = new BorderPane();
        root.setTop(topNav);
        root.setCenter(mainContent);
        root.setStyle("-fx-background-color: #F8F9FB;");

        Scene scene = new Scene(root, 1280, 768);
        stage.setScene(scene);
        stage.setTitle("EASYECE Components - Browse Products");
        stage.show();

        // ----- Navigation Events -----
        sellerDashBtn.setOnAction(e -> new SellerDashboard().show(stage, sellerName));
    }

    private ToggleButton createNavButton(String text, ToggleGroup group, boolean selected) {
        ToggleButton btn = new ToggleButton(text);
        btn.setToggleGroup(group);
        btn.setSelected(selected);
        btn.setStyle("""
            -fx-background-color: transparent;
            -fx-text-fill: white;
            -fx-font-size: 14px;
            -fx-font-weight: normal;
        """);

        btn.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
            if (isSelected) {
                btn.setStyle("""
                    -fx-background-color: white;
                    -fx-text-fill: #0066FF;
                    -fx-font-weight: bold;
                    -fx-background-radius: 6;
                    -fx-padding: 6 12 6 12;
                """);
            } else {
                btn.setStyle("""
                    -fx-background-color: transparent;
                    -fx-text-fill: white;
                    -fx-font-size: 14px;
                    -fx-font-weight: normal;
                """);
            }
        });
        return btn;
    }
}
