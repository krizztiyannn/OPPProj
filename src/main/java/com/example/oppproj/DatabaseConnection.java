package com.example.oppproj;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class DatabaseConnection {

    private static MongoClient mongoClient;
    private static MongoDatabase database;
    private static final String URI = "mongodb+srv://kctacan_db_user:MyNewPass123@cluster0.akmne5s.mongodb.net/?retryWrites=true&w=majority";
    private static final String DB_NAME = "easyECE"; // your database name

    // Connect to MongoDB if not already connected
    public static synchronized void connect() {
        if (mongoClient == null) {
            mongoClient = MongoClients.create(URI);
            database = mongoClient.getDatabase(DB_NAME);
            System.out.println("✅ Connected to MongoDB!");
        }
    }

    // Get database instance, reconnect if needed
    public static synchronized MongoDatabase getDatabase() {
        if (mongoClient == null || database == null) {
            connect();
        }
        return database;
    }

    // Close the MongoDB client safely
    public static synchronized void close() {
        if (mongoClient != null) {
            mongoClient.close();
            mongoClient = null;
            database = null;
            System.out.println("🔴 MongoDB connection closed.");
        }
    }
}
