package com.example.oppproj;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import org.bson.Document;

import java.util.List;

public class OrderHistoryPage extends VBox {

    private String username;
    private VBox ordersContainer;

    public OrderHistoryPage() {
        setAlignment(Pos.TOP_CENTER);
        setPadding(new Insets(40));
        setSpacing(20);

        Label title = new Label("📜 Your Order History");
        title.setFont(Font.font("Segoe UI Semibold", 24));
        title.setTextFill(Color.BLACK); // dark text on white background

        ordersContainer = new VBox(15);
        ordersContainer.setAlignment(Pos.TOP_CENTER);

        ScrollPane scrollPane = new ScrollPane(ordersContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(600);
        scrollPane.setStyle("-fx-background: white; -fx-background-color: white;"); // white scroll pane background

        setStyle("-fx-background-color: white;"); // main white background

        getChildren().addAll(title, scrollPane);
    }

    // Refresh Method
    public void refresh(String username) {
        this.username = username;
        ordersContainer.getChildren().clear(); // clear old orders
        loadOrders();
    }

    // Load Orders from DB
    private void loadOrders() {
        MongoDatabase db = DatabaseConnection.getDatabase();
        MongoCollection<Document> orders = db.getCollection("orders");

        List<Document> userOrders = orders.find(new Document("user", username)).into(new java.util.ArrayList<>());

        if (userOrders.isEmpty()) {
            Label emptyLabel = new Label("You haven't placed any orders yet.");
            emptyLabel.setFont(Font.font("Segoe UI", 14));
            emptyLabel.setTextFill(Color.GRAY);
            ordersContainer.getChildren().add(emptyLabel);
            return;
        }

        for (Document order : userOrders) {
            VBox orderCard = new VBox(10);
            orderCard.setPadding(new Insets(15));
            orderCard.setStyle("-fx-background-color: #F0F0F0; -fx-background-radius: 10; -fx-border-color: #DDD; -fx-border-radius: 10;");
            orderCard.setMaxWidth(800);

            // Order Info
            Label dateLabel = new Label("📅 Date: " + order.getString("createdAt"));
            dateLabel.setFont(Font.font("Segoe UI", 14));
            dateLabel.setTextFill(Color.BLACK);

            Label paymentLabel = new Label("💳 Payment: " + order.getString("paymentMethod"));
            paymentLabel.setFont(Font.font("Segoe UI", 14));
            paymentLabel.setTextFill(Color.BLACK);

            Label statusLabel = new Label("📦 Status: " + order.getString("status"));
            statusLabel.setFont(Font.font("Segoe UI", 14));
            statusLabel.setTextFill(Color.BLACK);

            Label totalLabel = new Label("💰 Total: ₱" + order.getDouble("total"));
            totalLabel.setFont(Font.font("Segoe UI Semibold", 16));
            totalLabel.setTextFill(Color.DARKGREEN);

            VBox itemsBox = new VBox(5);
            itemsBox.setPadding(new Insets(5, 0, 0, 10));

            List<Document> items = (List<Document>) order.get("items");
            for (Document item : items) {
                String seller = item.getString("sellerName"); // new field
                Label itemLabel = new Label("- " + item.getString("name")
                        + " x" + item.getInteger("quantity")
                        + " @ ₱" + item.getDouble("price")
                        + " (Seller: " + seller + ")"); // show seller
                itemLabel.setFont(Font.font("Segoe UI", 13));
                itemLabel.setTextFill(Color.DARKGRAY);
                itemsBox.getChildren().add(itemLabel);
            }

            orderCard.getChildren().addAll(dateLabel, paymentLabel, statusLabel, itemsBox, totalLabel);
            ordersContainer.getChildren().add(orderCard);
        }
    }
}
