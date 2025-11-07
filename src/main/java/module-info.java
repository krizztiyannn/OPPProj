module com.example.oppproj {
    // JavaFX modules
    requires javafx.controls;
    requires javafx.fxml;

    // MongoDB driver modules
    requires org.mongodb.driver.sync.client;
    requires org.mongodb.bson;
    requires org.mongodb.driver.core;


    opens com.example.oppproj to javafx.fxml;

    // Open your DAO and model packages if needed for reflection or data binding
    opens com.example.oppproj.dao to javafx.base;
    opens com.example.oppproj.models to javafx.base;

    // Export main packages so other parts of your app can use them
    exports com.example.oppproj;
    exports com.example.oppproj.dao;
    exports com.example.oppproj.models;
}
