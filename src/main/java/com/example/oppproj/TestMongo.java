package com.example.oppproj;

import com.example.oppproj.dao.UserDAO;
import com.example.oppproj.models.User;

public class TestMongo {
    public static void main(String[] args) {
        DatabaseConnection.connect();
        UserDAO dao = new UserDAO();

        User newUser = new User("Juan Dela Cruz", "juan@example.com", "password123", "customer");
        dao.addUser(newUser);

        User found = dao.getUserByEmail("juan@example.com");
        if (found != null) {
            System.out.println("👤 Found user: " + found.getName() + " (" + found.getAccountType() + ")");
        } else {
            System.out.println("❌ User not found.");
        }

        DatabaseConnection.close();
    }
}
