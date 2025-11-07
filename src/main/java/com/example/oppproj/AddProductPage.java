package com.example.oppproj;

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
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import com.mongodb.client.MongoCollection;
import org.bson.Document;

import java.io.File;

public class AddProductPage {

    private File selectedImageFile;

    public void show(Stage stage, String sellerName) {
        // Top Bar
        HBox topNav = new HBox();
        topNav.setStyle("-fx-background-color: #0066FF;");
        topNav.setPadding(new Insets(15, 30, 15, 30));
        topNav.setAlignment(Pos.CENTER_LEFT);
        topNav.setSpacing(20);

        Label brand = new Label("EASYECE COMPONENTS");
        brand.setFont(Font.font("Segoe UI Semibold", 18));
        brand.setTextFill(Color.WHITE);

        Label subtitle = new Label("ADD PRODUCT");
        subtitle.setFont(Font.font("Segoe UI", 12));
        subtitle.setTextFill(Color.WHITE);

        VBox brandBox = new VBox(brand, subtitle);
        brandBox.setSpacing(2);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button backBtn = new Button("← Back");
        backBtn.setStyle("-fx-background-color: white; -fx-text-fill: #0066FF; -fx-font-weight: bold; -fx-background-radius: 6;");
        backBtn.setOnAction(e -> new SellerDashboard().show(stage, sellerName));

        topNav.getChildren().addAll(brandBox, spacer, backBtn);

        // Form Layout
        Label title = new Label("Add New Product");
        title.setFont(Font.font("Segoe UI Semibold", 24));

        GridPane form = new GridPane();
        form.setAlignment(Pos.CENTER);
        form.setVgap(15);
        form.setHgap(20);
        form.setPadding(new Insets(40));

        Label nameLabel = new Label("Product Name:");
        TextField nameField = new TextField();
        nameField.setPromptText("Enter product name");

        Label priceLabel = new Label("Price (₱):");
        TextField priceField = new TextField();
        priceField.setPromptText("Enter product price");

        Label stockLabel = new Label("Stock Quantity:");
        TextField stockField = new TextField();
        stockField.setPromptText("Enter available stock");

        Label categoryLabel = new Label("Category:");
        ComboBox<String> categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll(
                "Resistor", "Capacitor", "IC", "Transistor",
                "Diode", "Arduino", "Sensor", "Module", "Other"
        );
        categoryBox.setPromptText("Select category");

        Label descLabel = new Label("Description:");
        TextArea descArea = new TextArea();
        descArea.setPromptText("Enter product description...");
        descArea.setPrefRowCount(3);

        // Image Upload Section
        Label imageLabel = new Label("Product Image:");
        Button uploadBtn = new Button("📁 Choose Image");
        uploadBtn.setStyle("-fx-background-color: #E8EEFF; -fx-text-fill: #0066FF; -fx-background-radius: 6;");

        ImageView preview = new ImageView();
        preview.setFitWidth(120);
        preview.setFitHeight(120);
        preview.setPreserveRatio(true);
        preview.setStyle("-fx-border-color: #DDD; -fx-border-radius: 6;");

        uploadBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Product Image");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
            );
            File file = fileChooser.showOpenDialog(stage);
            if (file != null) {
                selectedImageFile = file;
                preview.setImage(new Image(file.toURI().toString()));
            }
        });

        // Submit Button
        Button addBtn = new Button("➕ Add Product");
        addBtn.setStyle("-fx-background-color: #0066FF; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8;");
        addBtn.setPrefWidth(200);
        addBtn.setPrefHeight(40);

        addBtn.setOnAction(e -> {
            String name = nameField.getText();
            String price = priceField.getText();
            String stock = stockField.getText();
            String category = categoryBox.getValue();
            String desc = descArea.getText();

            if (name.isEmpty() || price.isEmpty() || stock.isEmpty() || category == null || desc.isEmpty() || selectedImageFile == null) {
                showAlert("Error", "Please fill all fields and upload an image.", Alert.AlertType.ERROR);
                return;
            }

            try {
                MongoDatabase db = DatabaseConnection.getDatabase();
                MongoCollection<Document> products = db.getCollection("products");

                Document product = new Document()
                        .append("name", name)
                        .append("description", desc)
                        .append("price", Double.parseDouble(price))
                        .append("stock", Integer.parseInt(stock))
                        .append("category", category)
                        .append("sellerName", sellerName) // store seller username here
                        .append("imagePath", selectedImageFile.getAbsolutePath())
                        .append("createdAt", java.time.LocalDateTime.now().toString());

                products.insertOne(product);

                showAlert("Success", "✅ Product added successfully!", Alert.AlertType.INFORMATION);
                new SellerDashboard().show(stage, sellerName);

            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert("Error", "Failed to add product: " + ex.getMessage(), Alert.AlertType.ERROR);
            }
        });



        // Form arrangement
        form.addRow(0, nameLabel, nameField);
        form.addRow(1, priceLabel, priceField);
        form.addRow(2, stockLabel, stockField);
        form.addRow(3, categoryLabel, categoryBox);
        form.addRow(4, descLabel, descArea);
        form.addRow(5, imageLabel, uploadBtn);
        form.add(preview, 1, 6);

        VBox content = new VBox(20, title, form, addBtn);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(30));

        BorderPane root = new BorderPane();
        root.setTop(topNav);
        root.setCenter(content);
        root.setStyle("-fx-background-color: #F8F9FB;");

        Scene scene = new Scene(root, 1280, 768);
        stage.setScene(scene);
        stage.setTitle("EASYECE Components - Add Product");
        stage.show();
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
