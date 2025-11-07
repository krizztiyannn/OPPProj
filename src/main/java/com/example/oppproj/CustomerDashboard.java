package com.example.oppproj;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.bson.Document;

import java.io.File;

public class CustomerDashboard {

    private String customerName;
    private CartPage cartPage;
    private OrderHistoryPage orderPage;
    private VBox productsContainer; // make it a field for refreshing

    public void show(Stage stage, String customerName) {
        this.customerName = customerName;

        // Top Navigation Bar
        HBox topNav = new HBox();
        topNav.setStyle("-fx-background-color: #0066FF;");
        topNav.setPadding(new Insets(15, 30, 15, 30));
        topNav.setSpacing(20);
        topNav.setAlignment(Pos.CENTER_LEFT);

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
        ToggleButton cartBtn = createNavButton("Cart", navGroup, false);
        ToggleButton orderHistoryBtn = createNavButton("Order History", navGroup, false);
        HBox navButtons = new HBox(browseBtn, cartBtn, orderHistoryBtn);
        navButtons.setSpacing(20);
        navButtons.setAlignment(Pos.CENTER);

        Label welcome = new Label("Welcome back,\n" + customerName);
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

        // Browse Page
        VBox browsePage = new VBox();
        browsePage.setAlignment(Pos.TOP_CENTER);
        browsePage.setSpacing(30);
        browsePage.setPadding(new Insets(50, 50, 50, 50));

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

        productsContainer = new VBox(20); // initialize field
        productsContainer.setAlignment(Pos.TOP_CENTER);
        refreshProducts(); // initial load

        browsePage.getChildren().addAll(browseLabel, subText, searchBox, productsContainer);

        // Cart and Order History Pages
        cartPage = new CartPage(customerName);
        orderPage = new OrderHistoryPage();

        StackPane contentArea = new StackPane(browsePage, cartPage, orderPage);
        cartPage.setVisible(false);
        orderPage.setVisible(false);

        // Search Functionality
        searchBar.textProperty().addListener((obs, oldText, newText) -> filterProducts(newText.trim()));

        allButton.setOnAction(e -> {
            searchBar.clear(); // reset search
            refreshProducts(); // reload all products
        });

        //  Navigation Button Actions
        browseBtn.setOnAction(e -> {
            browsePage.setVisible(true);
            cartPage.setVisible(false);
            orderPage.setVisible(false);
            refreshProducts(); // refresh every time user switches
        });

        cartBtn.setOnAction(e -> {
            browsePage.setVisible(false);
            orderPage.setVisible(false);

            cartPage.refresh();
            cartPage.setVisible(true);
        });

        orderHistoryBtn.setOnAction(e -> {
            browsePage.setVisible(false);
            cartPage.setVisible(false);
            orderPage.refresh(customerName);
            orderPage.setVisible(true);
        });

        // Layout
        BorderPane root = new BorderPane();
        root.setTop(topNav);
        root.setCenter(contentArea);
        root.setStyle("-fx-background-color: #F8F9FB;");

        Scene scene = new Scene(root, 1280, 768);
        stage.setScene(scene);
        stage.setTitle("EASYECE Components - Customer Dashboard");
        stage.show();
    }

    // Refresh Products
    private void refreshProducts() {
        filterProducts(""); // show all products
    }

    // Filter Products
    private void filterProducts(String keyword) {
        productsContainer.getChildren().clear();
        try {
            MongoDatabase db = DatabaseConnection.getDatabase();
            MongoCollection<Document> collection = db.getCollection("products");

            for (Document doc : collection.find()) {
                String name = doc.getString("name").toLowerCase();
                String category = doc.getString("category") != null ? doc.getString("category").toLowerCase() : "";
                String description = doc.getString("description") != null ? doc.getString("description").toLowerCase() : "";

                if (keyword.isEmpty() || name.contains(keyword.toLowerCase()) || category.contains(keyword.toLowerCase()) || description.contains(keyword.toLowerCase())) {
                    HBox card = new HBox(15);
                    card.setPadding(new Insets(15));
                    card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #EEE; -fx-border-radius: 10;");
                    card.setAlignment(Pos.CENTER_LEFT);

                    ImageView imageView = new ImageView();
                    imageView.setFitWidth(80);
                    imageView.setFitHeight(80);
                    imageView.setPreserveRatio(true);

                    String imagePath = doc.getString("imagePath");
                    if (imagePath != null && new File(imagePath).exists()) {
                        imageView.setImage(new Image(new File(imagePath).toURI().toString()));
                    }

                    VBox infoBox = new VBox(5);
                    Label nameLabel = new Label(doc.getString("name"));
                    nameLabel.setFont(Font.font("Segoe UI Semibold", 16));

                    Label priceLabel = new Label("₱" + doc.getDouble("price"));
                    priceLabel.setFont(Font.font("Segoe UI", 14));
                    priceLabel.setTextFill(Color.DARKGREEN);

                    int stock = doc.getInteger("stock");
                    Label stockLabel = new Label("Stock: " + stock);
                    stockLabel.setFont(Font.font("Segoe UI", 12));
                    stockLabel.setTextFill(stock <= 5 ? Color.RED : Color.GRAY);

                    infoBox.getChildren().addAll(nameLabel, priceLabel, stockLabel);

                    Button orderBtn = new Button("Add to Cart");
                    orderBtn.setStyle("-fx-background-color: #0066FF; -fx-text-fill: white; -fx-background-radius: 6;");
                    orderBtn.setOnAction(e -> {
                        try {
                            CartService.addToCart(
                                    customerName,
                                    doc.getObjectId("_id").toHexString(),
                                    doc.getString("name"),
                                    doc.getDouble("price"),
                                    1,
                                    doc.getString("sellerName")
                            );

                            Alert alert = new Alert(Alert.AlertType.INFORMATION);
                            alert.setTitle("Added to Cart");
                            alert.setHeaderText(null);
                            alert.setContentText(doc.getString("name") + " has been added to your cart!");
                            alert.showAndWait();

                            refreshProducts(); // refresh stock immediately
                            cartPage.refresh(); // refresh cart
                        } catch (RuntimeException ex) {
                            Alert alert = new Alert(Alert.AlertType.ERROR);
                            alert.setTitle("Error");
                            alert.setHeaderText(null);
                            alert.setContentText(ex.getMessage());
                            alert.showAndWait();
                        }
                    });

                    Region spacer = new Region();
                    HBox.setHgrow(spacer, Priority.ALWAYS);

                    card.getChildren().addAll(imageView, infoBox, spacer, orderBtn);
                    productsContainer.getChildren().add(card);
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            Label errorLabel = new Label("⚠️ Failed to load products: " + ex.getMessage());
            productsContainer.getChildren().add(errorLabel);
        }
    }

    // Create Navigation Button
    private ToggleButton createNavButton(String text, ToggleGroup group, boolean selected) {
        ToggleButton btn = new ToggleButton(text);
        btn.setToggleGroup(group);
        btn.setSelected(selected);
        btn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: normal;"
        );

        btn.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
            if (isSelected) {
                btn.setStyle(
                        "-fx-background-color: white;" +
                                "-fx-text-fill: #0066FF;" +
                                "-fx-font-weight: bold;" +
                                "-fx-background-radius: 6;" +
                                "-fx-padding: 6 12 6 12;"
                );
            } else {
                btn.setStyle(
                        "-fx-background-color: transparent;" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 14px;" +
                                "-fx-font-weight: normal;"
                );
            }
        });

        return btn;
    }
}
