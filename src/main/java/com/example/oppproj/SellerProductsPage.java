package com.example.oppproj;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.bson.Document;

import java.io.File;
import java.util.List;

public class SellerProductsPage extends VBox {

    private String sellerName;
    private VBox productsContainer;

    public SellerProductsPage(String sellerName) {
        this.sellerName = sellerName;
        setAlignment(Pos.TOP_CENTER);
        setPadding(new Insets(20));
        setSpacing(20);

        Label title = new Label("📦 Your Products");
        title.setFont(Font.font("Segoe UI Semibold", 20));
        title.setTextFill(Color.BLACK);

        productsContainer = new VBox(15);
        productsContainer.setAlignment(Pos.TOP_CENTER);

        ScrollPane scrollPane = new ScrollPane(productsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(600);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: white;");

        getChildren().addAll(title, scrollPane);

        refresh(); // initial load
    }

    // Refresh all products for this seller
    public void refresh() {
        productsContainer.getChildren().clear();

        MongoDatabase db = DatabaseConnection.getDatabase();
        MongoCollection<Document> products = db.getCollection("products");

        List<Document> sellerProducts = products.find(new Document("sellerName", sellerName)).into(new java.util.ArrayList<>());

        if (sellerProducts.isEmpty()) {
            showEmptyMessage("You haven't added any products yet.");
            return;
        }

        for (Document doc : sellerProducts) {
            productsContainer.getChildren().add(createProductCard(doc));
        }
    }

    // Real-time search by product name
    public void search(String keyword) {
        keyword = keyword.toLowerCase().trim();

        productsContainer.getChildren().clear();

        MongoDatabase db = DatabaseConnection.getDatabase();
        MongoCollection<Document> products = db.getCollection("products");

        // Correct field name: "sellerName"
        List<Document> sellerProducts = products.find(new Document("sellerName", sellerName)).into(new java.util.ArrayList<>());

        if (sellerProducts.isEmpty()) {
            showEmptyMessage("You haven't added any products yet.");
            return;
        }

        boolean anyMatch = false;

        for (Document doc : sellerProducts) {
            String name = doc.getString("name").toLowerCase();
            if (name.contains(keyword)) {
                anyMatch = true;
                productsContainer.getChildren().add(createProductCard(doc));
            }
        }

        if (!anyMatch) {
            showEmptyMessage("No products found.");
        }
    }


    // Helper method to show empty message
    private void showEmptyMessage(String message) {
        VBox emptyBox = new VBox();
        emptyBox.setAlignment(Pos.CENTER);
        emptyBox.setSpacing(10);
        emptyBox.setPadding(new Insets(50));

        ImageView emptyIcon = new ImageView(getClass().getResource("/images/box_icon.png").toExternalForm());
        emptyIcon.setFitWidth(80);
        emptyIcon.setFitHeight(80);

        Label emptyText = new Label(message);
        emptyText.setFont(Font.font("Segoe UI", 14));
        emptyText.setTextFill(Color.GRAY);

        emptyBox.getChildren().addAll(emptyIcon, emptyText);
        productsContainer.getChildren().add(emptyBox);
    }

    // Create a product card with edit/delete buttons
    private HBox createProductCard(Document doc) {
        HBox productCard = new HBox(15);
        productCard.setPadding(new Insets(15));
        productCard.setStyle("-fx-background-color: #F0F0F0; -fx-background-radius: 10; -fx-border-color: #DDD; -fx-border-radius: 10;");
        productCard.setAlignment(Pos.CENTER_LEFT);

        // Product image
        ImageView imageView = new ImageView();
        imageView.setFitWidth(80);
        imageView.setFitHeight(80);
        imageView.setPreserveRatio(true);
        String imagePath = doc.getString("imagePath");
        if (imagePath != null && new File(imagePath).exists()) {
            imageView.setImage(new Image(new File(imagePath).toURI().toString()));
        }

        // Product info
        VBox infoBox = new VBox(5);
        Label nameLabel = new Label(doc.getString("name"));
        nameLabel.setFont(Font.font("Segoe UI Semibold", 14));

        Label descLabel = new Label(doc.getString("description") != null ? doc.getString("description") : "");
        descLabel.setFont(Font.font("Segoe UI", 12));
        descLabel.setTextFill(Color.GRAY);

        Label priceLabel = new Label("₱" + doc.getDouble("price"));
        priceLabel.setFont(Font.font("Segoe UI", 12));
        priceLabel.setTextFill(Color.DARKGREEN);

        Label stockLabel = new Label("Stock: " + doc.getInteger("stock"));
        stockLabel.setFont(Font.font("Segoe UI", 12));
        stockLabel.setTextFill(Color.GRAY);

        infoBox.getChildren().addAll(nameLabel, descLabel, priceLabel, stockLabel);

        // Buttons
        HBox buttonsBox = new HBox(10);
        buttonsBox.setAlignment(Pos.CENTER_RIGHT);

        Button editBtn = new Button("Edit");
        editBtn.setStyle("-fx-background-color: #FFA500; -fx-text-fill: white; -fx-background-radius: 6;");
        editBtn.setOnAction(e -> {
            EditProductPage editPage = new EditProductPage();
            Stage editStage = editPage.show(doc); // returns stage
            editStage.setOnHiding(ev -> refresh());
        });

        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle("-fx-background-color: #FF4D4F; -fx-text-fill: white; -fx-background-radius: 6;");
        deleteBtn.setOnAction(e -> {
            MongoDatabase db = DatabaseConnection.getDatabase();
            MongoCollection<Document> products = db.getCollection("products");
            products.deleteOne(new Document("_id", doc.get("_id")));
            refresh();
        });

        buttonsBox.getChildren().addAll(editBtn, deleteBtn);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        productCard.getChildren().addAll(imageView, infoBox, spacer, buttonsBox);

        return productCard;
    }
}
