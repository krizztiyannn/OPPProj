package com.example.oppproj;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import org.bson.Document;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class SellerDashboard {

    private SellerProductsPage sellerProducts;
    private VBox mainContent;
    private VBox profitCard, salesCard, soldCard;

    public void show(Stage stage, String sellerName) {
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

        ToggleGroup navGroup = new ToggleGroup();
        ToggleButton browseBtn = createNavButton("Browse Products", navGroup, false);
        ToggleButton sellerDashBtn = createNavButton("Seller Dashboard", navGroup, true);

        HBox navButtons = new HBox(browseBtn, sellerDashBtn);
        navButtons.setSpacing(20);
        navButtons.setAlignment(Pos.CENTER);

        Label welcome = new Label("Welcome back,\n" + sellerName);
        welcome.setTextFill(Color.WHITE);
        welcome.setFont(Font.font("Segoe UI", 13));

        Button signOutBtn = new Button("Sign Out");
        signOutBtn.setStyle("-fx-background-color: white; -fx-text-fill: #0066FF; -fx-font-weight: bold; -fx-background-radius: 6;");
        signOutBtn.setOnAction(e -> new LoginPage().show(stage));

        VBox rightBox = new VBox(welcome, signOutBtn);
        rightBox.setAlignment(Pos.CENTER_RIGHT);
        rightBox.setSpacing(5);

        HBox.setHgrow(navButtons, Priority.ALWAYS);
        topNav.getChildren().addAll(brandBox, navButtons, rightBox);

        // Main Content
        mainContent = new VBox();
        mainContent.setAlignment(Pos.TOP_CENTER);
        mainContent.setPadding(new Insets(40));
        mainContent.setSpacing(20);

        Label title = new Label("Seller Dashboard");
        title.setFont(Font.font("Segoe UI Semibold", 24));

        Label subtitle = new Label("Manage your products and view sales statistics");
        subtitle.setFont(Font.font("Segoe UI", 14));
        subtitle.setTextFill(Color.GRAY);

        VBox header = new VBox(title, subtitle);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(5);

        //Stats Cards
        HBox statsCards = new HBox(25);
        statsCards.setAlignment(Pos.CENTER_LEFT);

        profitCard = createStatCard("₱0.00", "Total Profit", "#E8EEFF", "#0066FF");
        salesCard = createStatCard("0", "Total Sales", "#E9FFF3", "#00B874");
        soldCard = createStatCard("0", "Items Sold", "#F3E9FF", "#A155F9");

        statsCards.getChildren().addAll(profitCard, salesCard, soldCard);

        // Product Section
        HBox productHeader = new HBox();
        productHeader.setAlignment(Pos.CENTER_LEFT);
        productHeader.setSpacing(20);

        Label productLabel = new Label("Your Products");
        productLabel.setFont(Font.font("Segoe UI Semibold", 18));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addProductBtn = new Button("+ Add Product");
        addProductBtn.setStyle("-fx-background-color: #0066FF; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8;");

        productHeader.getChildren().addAll(productLabel, spacer, addProductBtn);

        TextField searchField = new TextField();
        searchField.setPromptText("Search products by name...");
        searchField.setPrefWidth(300);
        searchField.setStyle("-fx-background-radius: 8; -fx-border-color: #DDD; -fx-border-radius: 8;");

        HBox searchBox = new HBox(searchField);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setPadding(new Insets(10, 0, 0, 0));

        sellerProducts = new SellerProductsPage(sellerName);

        VBox productSection = new VBox(10, productHeader, searchBox, sellerProducts);
        productSection.setPadding(new Insets(20));
        productSection.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 10,0,0,3);");

        mainContent.getChildren().addAll(header, statsCards, productSection);

        BorderPane root = new BorderPane();
        root.setTop(topNav);
        root.setCenter(mainContent);
        root.setStyle("-fx-background-color: #F8F9FB;");

        Scene scene = new Scene(root, 1280, 768);
        stage.setScene(scene);
        stage.setTitle("EASYECE Components - Seller Dashboard");
        stage.show();

        // Navigation actions
        browseBtn.setOnAction(e -> new BrowseProducts().show(stage, sellerName));
        addProductBtn.setOnAction(e -> {
            new AddProductPage().show(stage, sellerName);
            sellerProducts.refresh();
        });
        searchField.textProperty().addListener((obs, oldVal, newVal) -> sellerProducts.search(newVal));

        // Update stats on load and every 5 seconds
        updateStats(sellerName);
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(5), e -> updateStats(sellerName)));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private VBox createStatCard(String value, String label, String bgColor, String iconColor) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefWidth(250);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #EEE; -fx-border-radius: 10;");

        Label icon = new Label("💰");
        icon.setStyle("-fx-font-size: 22px;");
        icon.setTextFill(Color.web(iconColor));

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Segoe UI Bold", FontWeight.BOLD, 22));

        Label nameLabel = new Label(label);
        nameLabel.setFont(Font.font("Segoe UI", 13));
        nameLabel.setTextFill(Color.GRAY);

        card.getChildren().addAll(icon, nameLabel, valueLabel);
        return card;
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

    // Stats Update
    private void updateStats(String sellerName) {
        try {
            MongoDatabase db = DatabaseConnection.getDatabase();
            MongoCollection<Document> orders = db.getCollection("orders");
            MongoCollection<Document> sellerStats = db.getCollection("sellerStats");

            List<Document> allOrders = orders.find().into(new ArrayList<>());

            double totalProfit = 0;
            int totalSales = 0;
            int totalItemsSold = 0;

            for (Document order : allOrders) {
                List<Document> items = (List<Document>) order.get("items");
                boolean orderHasSellerProduct = false;

                for (Document item : items) {
                    if (sellerName.equals(item.getString("sellerName"))) {
                        totalProfit += item.getDouble("price") * item.getInteger("quantity");
                        totalItemsSold += item.getInteger("quantity");
                        orderHasSellerProduct = true;
                    }
                }

                if (orderHasSellerProduct) {
                    totalSales++;
                }
            }

            // Update stats cards in UI
            ((Label) profitCard.getChildren().get(2)).setText("₱" + String.format("%.2f", totalProfit));
            ((Label) salesCard.getChildren().get(2)).setText(String.valueOf(totalSales));
            ((Label) soldCard.getChildren().get(2)).setText(String.valueOf(totalItemsSold));

            // Update or insert seller stats in DB
            Document existing = sellerStats.find(new Document("sellerName", sellerName)).first();
            Document newStats = new Document("totalProfit", totalProfit)
                    .append("totalSales", totalSales)
                    .append("itemsSold", totalItemsSold);

            if (existing != null) {
                sellerStats.updateOne(new Document("_id", existing.getObjectId("_id")),
                        new Document("$set", newStats));
            } else {
                newStats.append("sellerName", sellerName);
                sellerStats.insertOne(newStats);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

}
