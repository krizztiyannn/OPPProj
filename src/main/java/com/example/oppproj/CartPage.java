package com.example.oppproj;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.bson.Document;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CartPage extends VBox {

    private String username;
    private VBox cartItemsBox;
    private Map<String, CartItemUI> cartItemUIs = new HashMap<>(); // key: productId

    public CartPage(String username) {
        this.username = username;

        setAlignment(Pos.TOP_CENTER);
        setPadding(new Insets(40));
        setSpacing(30);

        Label title = new Label("🛒 Your Cart");
        title.setFont(Font.font("Segoe UI Semibold", 24));

        cartItemsBox = new VBox(15);
        cartItemsBox.setAlignment(Pos.CENTER);

        buildCartUI(); // initial load

        Button checkoutBtn = new Button("Proceed to Checkout");
        checkoutBtn.setStyle("-fx-background-color: #0066FF; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8;");
        checkoutBtn.setPrefWidth(200);
        checkoutBtn.setOnAction(e -> openCheckoutDialog());

        getChildren().addAll(title, cartItemsBox, checkoutBtn);
    }

    private void buildCartUI() {
        cartItemsBox.getChildren().clear();
        cartItemUIs.clear();

        MongoDatabase db = DatabaseConnection.getDatabase();
        MongoCollection<Document> carts = db.getCollection("carts");
        Document cart = carts.find(new Document("user", username)).first();

        if (cart == null || ((List<Document>) cart.get("items")).isEmpty()) {
            VBox emptyBox = new VBox();
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setSpacing(10);

            ImageView emptyIcon = new ImageView(getClass().getResource("/images/box_icon.png").toExternalForm());
            emptyIcon.setFitWidth(100);
            emptyIcon.setFitHeight(100);

            Label emptyText = new Label("Your cart is empty.");
            emptyText.setFont(Font.font("Segoe UI", 14));

            emptyBox.getChildren().addAll(emptyIcon, emptyText);
            cartItemsBox.getChildren().add(emptyBox);
            return;
        }

        List<Document> items = (List<Document>) cart.get("items");

        // Merge duplicates before rendering
        Map<String, Document> merged = new HashMap<>();
        for (Document item : items) {
            String id = item.getString("productId");
            if (merged.containsKey(id)) {
                Document existing = merged.get(id);
                existing.put("quantity", existing.getInteger("quantity") + item.getInteger("quantity"));
            } else {
                merged.put(id, new Document(item));
            }
        }

        for (Document item : merged.values()) {
            CartItemUI itemUI = new CartItemUI(item);
            cartItemUIs.put(item.getString("productId"), itemUI);
            cartItemsBox.getChildren().add(itemUI.getContainer());
        }

        // Save merged cart to DB
        saveCartToDB();
    }

    // Cart Item UI
    private class CartItemUI {
        private Document itemDoc;
        private HBox container;
        private CheckBox selectBox;
        private Label nameLabel;
        private Spinner<Integer> qtySpinner;
        private Label priceLabel;
        private Button removeBtn;

        public CartItemUI(Document itemDoc) {
            this.itemDoc = itemDoc;
            buildUI();
        }

        private void buildUI() {
            container = new HBox(15);
            container.setAlignment(Pos.CENTER_LEFT);
            container.setPadding(new Insets(10));
            container.setStyle("-fx-background-color: #F8F9FB; -fx-border-color: #DDD; -fx-border-radius: 6; -fx-background-radius: 6;");

            selectBox = new CheckBox();
            selectBox.setSelected(true);

            nameLabel = new Label(itemDoc.getString("name"));
            nameLabel.setFont(Font.font("Segoe UI", 14));

            qtySpinner = new Spinner<>(1, 999, itemDoc.getInteger("quantity"));
            qtySpinner.setPrefWidth(60);
            qtySpinner.valueProperty().addListener((obs, oldVal, newVal) -> {
                // Update stock in DB based on quantity change
                int diff = newVal - oldVal;
                updateProductStock(itemDoc.getString("productId"), -diff);
                itemDoc.put("quantity", newVal);
                saveCartToDB();
            });

            priceLabel = new Label("₱" + itemDoc.getDouble("price"));
            priceLabel.setFont(Font.font("Segoe UI", 14));

            removeBtn = new Button("Remove");
            removeBtn.setStyle("-fx-background-color: #FF4D4F; -fx-text-fill: white; -fx-background-radius: 6;");
            removeBtn.setOnAction(e -> removeItem());

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            container.getChildren().addAll(selectBox, nameLabel, spacer, qtySpinner, priceLabel, removeBtn);
        }

        private void removeItem() {
            MongoDatabase db = DatabaseConnection.getDatabase();
            MongoCollection<Document> carts = db.getCollection("carts");
            MongoCollection<Document> products = db.getCollection("products");

            Document cart = carts.find(new Document("user", username)).first();
            if (cart != null) {
                List<Document> items = (List<Document>) cart.get("items");
                Document toRemove = null;
                for (Document d : items) {
                    if (d.getString("productId").equals(itemDoc.getString("productId"))) {
                        toRemove = d;

                        // Restore stock
                        updateProductStock(d.getString("productId"), d.getInteger("quantity"));
                        break;
                    }
                }

                if (toRemove != null) items.remove(toRemove);
                carts.updateOne(new Document("user", username), new Document("$set", new Document("items", items)));
            }

            cartItemsBox.getChildren().remove(container);
            cartItemUIs.remove(itemDoc.getString("productId"));
        }

        public HBox getContainer() {
            return container;
        }
    }

    //  Checkout
    private void openCheckoutDialog() {
        List<Document> selectedItems = new ArrayList<>();
        for (CartItemUI itemUI : cartItemUIs.values()) {
            if (itemUI.selectBox.isSelected()) selectedItems.add(itemUI.itemDoc);
        }

        if (selectedItems.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Please select at least one item to checkout.");
            alert.showAndWait();
            return;
        }

        Stage dialog = new Stage();
        dialog.setTitle("Checkout");

        VBox dialogBox = new VBox(15);
        dialogBox.setPadding(new Insets(20));
        dialogBox.setAlignment(Pos.CENTER);

        Label title = new Label("Choose Payment Method");
        title.setFont(Font.font("Segoe UI Semibold", 18));

        ToggleGroup paymentGroup = new ToggleGroup();
        RadioButton gcashOption = new RadioButton("Gcash");
        gcashOption.setToggleGroup(paymentGroup);
        gcashOption.setSelected(true);

        RadioButton codOption = new RadioButton("Cash on Delivery (COD)");
        codOption.setToggleGroup(paymentGroup);

        RadioButton paypalOption = new RadioButton("PayPal");
        paypalOption.setToggleGroup(paymentGroup);

        VBox paymentOptions = new VBox(10, gcashOption, codOption, paypalOption);
        paymentOptions.setAlignment(Pos.CENTER_LEFT);

        Button confirmBtn = new Button("Confirm Payment");
        confirmBtn.setStyle("-fx-background-color: #0066FF; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8;");
        confirmBtn.setOnAction(ev -> {
            RadioButton selected = (RadioButton) paymentGroup.getSelectedToggle();
            String paymentMethod = selected.getText();
            processOrder(selectedItems, paymentMethod);
            dialog.close();
        });

        dialogBox.getChildren().addAll(title, paymentOptions, confirmBtn);
        Scene scene = new Scene(dialogBox, 300, 250);
        dialog.setScene(scene);
        dialog.show();
    }

    public void refresh() {
        buildCartUI(); // Rebuilds the UI from the latest DB state
    }

    private void processOrder(List<Document> selectedItems, String paymentMethod) {
        MongoDatabase db = DatabaseConnection.getDatabase();
        MongoCollection<Document> carts = db.getCollection("carts");
        MongoCollection<Document> orders = db.getCollection("orders");

        MongoCollection<Document> products = db.getCollection("products");
        double total = 0;

        for (Document item : selectedItems) {
            total += item.getDouble("price") * item.getInteger("quantity");

            // Fetch sellerName if missing
            if (!item.containsKey("sellerName")) {
                Document productDoc = products.find(new Document("_id", item.get("_id"))).first();
                if (productDoc != null && productDoc.containsKey("sellerName")) {
                    item.put("sellerName", productDoc.getString("sellerName"));
                }
            }

            // Stock already decreased when added to cart, no need to subtract again
        }

        Document order = new Document()
                .append("user", username)
                .append("items", selectedItems)
                .append("total", total)
                .append("paymentMethod", paymentMethod)
                .append("status", "Pending")
                .append("createdAt", java.time.LocalDateTime.now().toString());

        orders.insertOne(order);

        // Remove purchased items from cart
        Document cart = carts.find(new Document("user", username)).first();
        if (cart != null) {
            List<Document> items = (List<Document>) cart.get("items");
            items.removeAll(selectedItems);
            carts.updateOne(new Document("user", username), new Document("$set", new Document("items", items)));
        }

        buildCartUI();
        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Order placed successfully!\nPayment Method: " + paymentMethod);
        alert.showAndWait();
    }

    // Save Cart
    private void saveCartToDB() {
        MongoDatabase db = DatabaseConnection.getDatabase();
        MongoCollection<Document> carts = db.getCollection("carts");

        List<Document> items = new ArrayList<>();
        for (CartItemUI itemUI : cartItemUIs.values()) items.add(itemUI.itemDoc);

        double total = items.stream().mapToDouble(i -> i.getDouble("price") * i.getInteger("quantity")).sum();

        carts.updateOne(new Document("user", username), new Document("$set", new Document("items", items).append("total", total)));
    }

    // Update Product Stock
    private void updateProductStock(String productId, int diff) {
        MongoDatabase db = DatabaseConnection.getDatabase();
        MongoCollection<Document> products = db.getCollection("products");
        Document product = products.find(new Document("_id", new org.bson.types.ObjectId(productId))).first();
        if (product != null) {
            int currentStock = product.getInteger("stock");
            products.updateOne(
                    new Document("_id", product.get("_id")),
                    new Document("$set", new Document("stock", currentStock + diff))
            );
        }
    }
}
