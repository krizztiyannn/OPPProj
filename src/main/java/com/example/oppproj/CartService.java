package com.example.oppproj;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CartService {

    //  Add to Cart
    public static void addToCart(String username, String productId, String name, double price, int quantity, String sellerName) {
        MongoDatabase db = DatabaseConnection.getDatabase();
        MongoCollection<Document> carts = db.getCollection("carts");
        MongoCollection<Document> products = db.getCollection("products"); // products collection

        // Update stock in products collection
        Document product = products.find(new Document("_id", new org.bson.types.ObjectId(productId))).first();
        if (product != null) {
            int currentStock = product.getInteger("stock");
            if (currentStock < quantity) {
                throw new RuntimeException("Not enough stock for " + name);
            }

            products.updateOne(
                    new Document("_id", product.get("_id")),
                    new Document("$set", new Document("stock", currentStock - quantity))
            );
        }

        // Add item to cart
        Document cart = carts.find(new Document("user", username)).first();

        Document item = new Document();
        item.append("productId", productId)
                .append("name", name)
                .append("price", price)
                .append("quantity", quantity)
                .append("sellerName", sellerName);

        if (cart == null) {
            List<Document> items = new ArrayList<>();
            items.add(item);

            Document newCart = new Document();
            newCart.append("user", username)
                    .append("items", items)
                    .append("total", price * quantity)
                    .append("createdAt", LocalDateTime.now().toString());

            carts.insertOne(newCart);
        } else {
            List<Document> items = (List<Document>) cart.get("items");
            items.add(item);

            double total = ((Number) cart.get("total")).doubleValue() + (price * quantity);

            carts.updateOne(
                    new Document("_id", cart.get("_id")),
                    new Document("$set", new Document("items", items).append("total", total))
            );
        }
    }

    // Place Order
    public static void placeOrder(String username) {
        MongoDatabase db = DatabaseConnection.getDatabase();
        MongoCollection<Document> carts = db.getCollection("carts");
        MongoCollection<Document> products = db.getCollection("products");
        MongoCollection<Document> orders = db.getCollection("orders");

        Document cart = carts.find(new Document("user", username)).first();
        if (cart == null) return;

        List<Document> items = (List<Document>) cart.get("items");
        double total = ((Number) cart.get("total")).doubleValue();

        for (Document item : items) {
            String productId = item.getString("productId");
            int quantity = item.getInteger("quantity");

            Document product = products.find(new Document("_id", new org.bson.types.ObjectId(productId))).first();
            if (product != null) {
                int currentStock = product.getInteger("stock");
                if (currentStock < quantity) {
                    throw new RuntimeException("Not enough stock for " + product.getString("name"));
                }

                products.updateOne(
                        new Document("_id", product.get("_id")),
                        new Document("$set", new Document("stock", currentStock - quantity))
                );
            }
        }

        Document orderDoc = new Document();
        orderDoc.append("user", username)
                .append("items", items)
                .append("total", total)
                .append("status", "Pending")
                .append("paymentMethod", "Gcash")
                .append("createdAt", LocalDateTime.now().toString());

        orders.insertOne(orderDoc);

        carts.deleteOne(new Document("_id", cart.get("_id")));
    }

    // Remove from Cart / Restore Stock
    public static void removeFromCart(String username, String productId, int quantity) {
        MongoDatabase db = DatabaseConnection.getDatabase();
        MongoCollection<Document> carts = db.getCollection("carts");
        MongoCollection<Document> products = db.getCollection("products");

        Document cart = carts.find(new Document("user", username)).first();
        if (cart == null) return;

        List<Document> items = (List<Document>) cart.get("items");
        Document toRemove = null;

        for (Document item : items) {
            if (item.getString("productId").equals(productId)) {
                int currentQty = item.getInteger("quantity");

                // Decrease or remove from cart
                if (currentQty <= quantity) {
                    toRemove = item;
                } else {
                    item.put("quantity", currentQty - quantity);
                }

                // Restore stock in products collection
                Document product = products.find(new Document("_id", new org.bson.types.ObjectId(productId))).first();
                if (product != null) {
                    int currentStock = product.getInteger("stock");
                    products.updateOne(
                            new Document("_id", product.get("_id")),
                            new Document("$set", new Document("stock", currentStock + quantity))
                    );
                }
                break;
            }
        }

        if (toRemove != null) items.remove(toRemove);

        double total = items.stream()
                .mapToDouble(i -> i.getDouble("price") * i.getInteger("quantity"))
                .sum();

        carts.updateOne(new Document("_id", cart.get("_id")),
                new Document("$set", new Document("items", items).append("total", total)));
    }
}
