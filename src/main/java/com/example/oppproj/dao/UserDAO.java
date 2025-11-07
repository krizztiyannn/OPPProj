package com.example.oppproj.dao;

import com.example.oppproj.DatabaseConnection;
import com.example.oppproj.models.User;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class UserDAO {
    private final MongoCollection<Document> usersCollection;

    public UserDAO() {
        MongoDatabase database = DatabaseConnection.getDatabase();
        usersCollection = database.getCollection("users");
    }

    public void addUser(User user) {
        Document doc = new Document("name", user.getName()) // 🔹 match User.java
                .append("email", user.getEmail())
                .append("password", user.getPassword())
                .append("accountType", user.getAccountType()); // 🔹 match User.java
        usersCollection.insertOne(doc);
        System.out.println("✅ User added to MongoDB!");
    }

    public User getUserByEmail(String email) {
        Document query = new Document("email", email);
        Document result = usersCollection.find(query).first();
        if (result != null) {
            return new User(
                    result.getString("name"),          // 🔹 same as your class
                    result.getString("email"),
                    result.getString("password"),
                    result.getString("accountType")    // 🔹 same as your class
            );
        }
        return null;
    }
}
