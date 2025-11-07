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
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.bson.Document;

import java.io.File;

public class EditProductPage {

    private Document product;
    private File selectedImageFile;

    // Pass the product document when opening the edit page
    public Stage show(Document product) {
        this.product = product;

        Stage stage = new Stage();
        stage.setTitle("Edit Product - " + product.getString("name"));

        VBox root = new VBox(15);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.TOP_CENTER);

        Label title = new Label("Edit Product");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Name
        TextField nameField = new TextField(product.getString("name"));
        nameField.setPromptText("Product Name");

        // Description
        TextArea descField = new TextArea(product.getString("description") != null ? product.getString("description") : "");
        descField.setPromptText("Description");
        descField.setPrefRowCount(3);

        // Price
        TextField priceField = new TextField(String.valueOf(product.getDouble("price")));
        priceField.setPromptText("Price");

        // Stock/Quantity
        TextField stockField = new TextField(String.valueOf(product.getInteger("stock")));
        stockField.setPromptText("Stock");

        // Image
        HBox imageBox = new HBox(10);
        imageBox.setAlignment(Pos.CENTER_LEFT);

        ImageView imageView = new ImageView();
        imageView.setFitWidth(100);
        imageView.setFitHeight(100);
        imageView.setPreserveRatio(true);

        String currentImagePath = product.getString("imagePath");
        if (currentImagePath != null && new File(currentImagePath).exists()) {
            imageView.setImage(new Image(new File(currentImagePath).toURI().toString()));
        }

        Button changeImageBtn = new Button("Change Image");
        changeImageBtn.setStyle("-fx-background-color: #0066FF; -fx-text-fill: white; -fx-background-radius: 6;");
        changeImageBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
            );
            File file = fileChooser.showOpenDialog(stage);
            if (file != null) {
                selectedImageFile = file;
                imageView.setImage(new Image(file.toURI().toString()));
            }
        });

        imageBox.getChildren().addAll(imageView, changeImageBtn);

        // Save Button
        Button saveBtn = new Button("Save Changes");
        saveBtn.setStyle("-fx-background-color: #00B874; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 6 12;");
        saveBtn.setOnAction(e -> {
            try {
                MongoDatabase db = DatabaseConnection.getDatabase();
                MongoCollection<Document> products = db.getCollection("products");

                // Update image path if new image selected, otherwise keep old
                String imagePathToSave = selectedImageFile != null ? selectedImageFile.getAbsolutePath() : currentImagePath;

                Document updated = new Document("name", nameField.getText())
                        .append("description", descField.getText())
                        .append("price", Double.parseDouble(priceField.getText()))
                        .append("stock", Integer.parseInt(stockField.getText()))
                        .append("sellerName", product.getString("sellerName"))
                        .append("imagePath", imagePathToSave);

                products.replaceOne(new Document("_id", product.get("_id")), updated);

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Product updated successfully!", ButtonType.OK);
                alert.showAndWait();

                stage.close(); // Close the edit window
            } catch (Exception ex) {
                ex.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to update product. Check your inputs.", ButtonType.OK);
                alert.showAndWait();
            }
        });

        root.getChildren().addAll(title, nameField, descField, priceField, stockField, imageBox, saveBtn);

        Scene scene = new Scene(root, 450, 450);
        stage.setScene(scene);
        stage.show();

        return stage;
    }
}
